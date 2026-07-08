package com.eventtix.eventtix.controller;

import com.eventtix.eventtix.dto.LockResponse;
import com.eventtix.eventtix.service.SeatLockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/events/{eventId}/seats/{seatId}")
public class SeatLockController {

    private final SeatLockService seatLockService;

    public SeatLockController(SeatLockService seatLockService) {
        this.seatLockService = seatLockService;
    }

    @PostMapping("/lock")
    public ResponseEntity<LockResponse> lockSeat(
            @PathVariable String eventId,
            @PathVariable String seatId,
            Authentication authentication
    ) {
        String userEmail = authentication.getName();

        try {
            boolean locked = seatLockService.lockSeat(seatId, userEmail);

            if (locked) {
                return ResponseEntity.ok(new LockResponse(true, "Seat locked for 5 minutes"));
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new LockResponse(false, "Seat is already locked or booked"));
            }
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new LockResponse(false, e.getMessage()));
        }
    }
}