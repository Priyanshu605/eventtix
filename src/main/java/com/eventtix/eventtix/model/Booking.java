package com.eventtix.eventtix.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "bookings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    private String id;

    @Indexed
    private String userEmail;

    private String eventId;
    private List<String> seatIds;
    private BookingStatus status;
    private double totalAmount;
    private LocalDateTime createdAt;

    public enum BookingStatus {
        CONFIRMED, CANCELLED
    }
}