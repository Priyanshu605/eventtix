package com.eventtix.eventtix.repository;

import com.eventtix.eventtix.model.Seat;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SeatRepository extends MongoRepository<Seat, String> {
    List<Seat> findByEventId(String eventId);
    long countByEventIdAndStatus(String eventId, Seat.SeatStatus status);
}