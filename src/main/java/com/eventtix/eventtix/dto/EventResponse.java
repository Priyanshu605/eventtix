package com.eventtix.eventtix.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class EventResponse {
    private String id;
    private String name;
    private String venue;
    private LocalDateTime dateTime;
    private int totalSeats;
    private double price;
    private long availableSeats;
}