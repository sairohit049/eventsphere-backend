package com.eventsphere.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eventsphere.entity.Booking;

public interface BookingRepository
        extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

    // Plain "FOR UPDATE" works on both MySQL and TiDB
    @Query(value = "SELECT * FROM bookings WHERE id = :id FOR UPDATE",
           nativeQuery = true)
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);
}
