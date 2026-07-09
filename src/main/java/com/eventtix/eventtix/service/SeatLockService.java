package com.eventtix.eventtix.service;

import com.eventtix.eventtix.model.Seat;
import com.eventtix.eventtix.repository.SeatRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class SeatLockService {

    private final RedisTemplate<String, String> redisTemplate;
    private final SeatRepository seatRepository;

    private static final long LOCK_TIMEOUT_SECONDS = 300; // 5 minutes

    public SeatLockService(RedisTemplate<String, String> redisTemplate, SeatRepository seatRepository) {
        this.redisTemplate = redisTemplate;
        this.seatRepository = seatRepository;
    }

    private String lockKey(String seatId) {
        return "lock:seat:" + seatId;
    }

    /**
     * Attempts to lock a seat for a given user.
     * Returns true if lock acquired, false if seat is already locked by someone else.
     */
    public boolean lockSeat(String seatId, String userEmail) {
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new IllegalArgumentException("Seat not found"));

        if (seat.getStatus() != Seat.SeatStatus.AVAILABLE) {
            return false; // already booked or locked in DB
        }

        // The atomic operation: only succeeds if the key does NOT already exist
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(lockKey(seatId), userEmail, Duration.ofSeconds(LOCK_TIMEOUT_SECONDS));

        if (Boolean.TRUE.equals(acquired)) {
            seat.setStatus(Seat.SeatStatus.LOCKED);
            seatRepository.save(seat);
            return true;
        }

        return false; // someone else holds the lock
    }

    /**
     * Checks if the given user is the one currently holding the lock on this seat.
     */
    public boolean isLockOwnedBy(String seatId, String userEmail) {
        String currentOwner = redisTemplate.opsForValue().get(lockKey(seatId));
        return userEmail.equals(currentOwner);
    }

    /**
     * Releases a lock - called on booking confirmation or cancellation.
     */
    public void releaseLock(String seatId) {
        redisTemplate.delete(lockKey(seatId));
    }

    public boolean isCurrentlyLocked(String seatId) {
    return redisTemplate.hasKey(lockKey(seatId));
}
}