package com.eventtix.eventtix.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "seats")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Seat {

    @Id
    private String id;

    @Indexed
    private String eventId;

    private String seatNumber;

    private SeatStatus status;

    public enum SeatStatus {
        AVAILABLE, LOCKED, BOOKED
    }
}