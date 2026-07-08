package com.eventtix.eventtix.controller;

import com.eventtix.eventtix.dto.CreateEventRequest;
import com.eventtix.eventtix.dto.EventResponse;
import com.eventtix.eventtix.model.Seat;
import com.eventtix.eventtix.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // Admin creates an event (protected by /admin/** rule in SecurityConfig)
    @PostMapping("/admin/events")
    public ResponseEntity<?> createEvent(@Valid @RequestBody CreateEventRequest request) {
        EventResponse response = eventService.createEvent(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Public - browse all events
    @GetMapping("/events")
    public ResponseEntity<List<EventResponse>> getAllEvents() {
        return ResponseEntity.ok(eventService.getAllEvents());
    }

    // Public - view a single event
    @GetMapping("/events/{id}")
    public ResponseEntity<?> getEvent(@PathVariable String id) {
        try {
            return ResponseEntity.ok(eventService.getEventById(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Public - view seat map for an event
    @GetMapping("/events/{id}/seats")
    public ResponseEntity<List<Seat>> getSeats(@PathVariable String id) {
        return ResponseEntity.ok(eventService.getSeatsForEvent(id));
    }
}