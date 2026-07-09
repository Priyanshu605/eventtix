package com.eventtix.eventtix.service;

import com.eventtix.eventtix.dto.CreateEventRequest;
import com.eventtix.eventtix.dto.EventResponse;
import com.eventtix.eventtix.model.Event;
import com.eventtix.eventtix.model.Seat;
import com.eventtix.eventtix.repository.EventRepository;
import com.eventtix.eventtix.repository.SeatRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;
    private final SeatLockService seatLockService;

    public EventService(EventRepository eventRepository, SeatRepository seatRepository, SeatLockService seatLockService) {
        this.eventRepository = eventRepository;
        this.seatRepository = seatRepository;
        this.seatLockService = seatLockService;
    }

    public EventResponse createEvent(CreateEventRequest request) {
        Event event = new Event();
        event.setName(request.getName());
        event.setVenue(request.getVenue());
        event.setDateTime(request.getDateTime());
        event.setTotalSeats(request.getTotalSeats());
        event.setPrice(request.getPrice());

        Event savedEvent = eventRepository.save(event);

        generateSeatsForEvent(savedEvent);

        return toResponse(savedEvent);
    }

    private void generateSeatsForEvent(Event event) {
        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= event.getTotalSeats(); i++) {
            Seat seat = new Seat();
            seat.setEventId(event.getId());
            seat.setSeatNumber("S" + i);
            seat.setStatus(Seat.SeatStatus.AVAILABLE);
            seats.add(seat);
        }
        seatRepository.saveAll(seats);
    }

    public List<EventResponse> getAllEvents() {
        return eventRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public EventResponse getEventById(String eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));
        return toResponse(event);
    }

    public List<Seat> getSeatsForEvent(String eventId) {
    List<Seat> seats = seatRepository.findByEventId(eventId);

    for (Seat seat : seats) {
        if (seat.getStatus() == Seat.SeatStatus.LOCKED
                && !seatLockService.isCurrentlyLocked(seat.getId())) {
            // Redis lock expired but MongoDB was never updated - self-heal
            seat.setStatus(Seat.SeatStatus.AVAILABLE);
            seatRepository.save(seat);
        }
    }

    return seats;
}

    private EventResponse toResponse(Event event) {
        long available = seatRepository.countByEventIdAndStatus(event.getId(), Seat.SeatStatus.AVAILABLE);
        return new EventResponse(
                event.getId(),
                event.getName(),
                event.getVenue(),
                event.getDateTime(),
                event.getTotalSeats(),
                event.getPrice(),
                available
        );
    }
}