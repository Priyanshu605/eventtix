package com.eventtix.eventtix.service;

import com.eventtix.eventtix.dto.VerifyPaymentRequest;
import com.eventtix.eventtix.model.Booking;
import com.eventtix.eventtix.model.Event;
import com.eventtix.eventtix.model.Seat;
import com.eventtix.eventtix.repository.BookingRepository;
import com.eventtix.eventtix.repository.EventRepository;
import com.eventtix.eventtix.repository.SeatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;
    private final SeatLockService seatLockService;

    public BookingService(
            BookingRepository bookingRepository,
            SeatRepository seatRepository,
            EventRepository eventRepository,
            SeatLockService seatLockService) {
        this.bookingRepository = bookingRepository;
        this.seatRepository = seatRepository;
        this.eventRepository = eventRepository;
        this.seatLockService = seatLockService;
    }

    public Booking confirmBooking(String userEmail, VerifyPaymentRequest request, PaymentService paymentService)
            throws Exception {
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        // Step 1: verify the payment signature - never trust the client's word alone
        boolean validPayment = paymentService.verifySignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature());

        if (!validPayment) {
            throw new IllegalStateException("Payment verification failed");
        }

        // Step 2: verify this user actually holds the lock on EVERY requested seat
        for (String seatId : request.getSeatIds()) {
            if (!seatLockService.isLockOwnedBy(seatId, userEmail)) {
                throw new IllegalStateException(
                        "Seat " + seatId + " is not locked by you (lock may have expired)");
            }
        }

        // Step 3: mark all seats as BOOKED
        List<Seat> seats = seatRepository.findAllById(request.getSeatIds());
        for (Seat seat : seats) {
            seat.setStatus(Seat.SeatStatus.BOOKED);
        }
        seatRepository.saveAll(seats);

        // Step 4: release the Redis locks - booking is now permanent in MongoDB
        for (String seatId : request.getSeatIds()) {
            seatLockService.releaseLock(seatId);
        }

        // Step 5: create the booking record
        double totalAmount = event.getPrice() * request.getSeatIds().size();

        Booking booking = new Booking();
        booking.setUserEmail(userEmail);
        booking.setEventId(request.getEventId());
        booking.setSeatIds(request.getSeatIds());
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        booking.setTotalAmount(totalAmount);
        booking.setCreatedAt(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    public Booking cancelBooking(String userEmail, String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

        if (!booking.getUserEmail().equals(userEmail)) {
            throw new IllegalStateException("You can only cancel your own bookings");
        }

        if (booking.getStatus() == Booking.BookingStatus.CANCELLED) {
            throw new IllegalStateException("Booking is already cancelled");
        }

        // Release seats back to AVAILABLE
        List<Seat> seats = seatRepository.findAllById(booking.getSeatIds());
        for (Seat seat : seats) {
            seat.setStatus(Seat.SeatStatus.AVAILABLE);
        }
        seatRepository.saveAll(seats);

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(String userEmail) {
        return bookingRepository.findByUserEmail(userEmail);
    }
}