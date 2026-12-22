package com.eventsphere.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eventsphere.entity.Event;

public interface EventRepository
        extends JpaRepository<Event, Long> {

    // Plain "FOR UPDATE" works on both MySQL and TiDB
    @Query(value = "SELECT * FROM events WHERE id = :id FOR UPDATE",
           nativeQuery = true)
    Optional<Event> findByIdForUpdate(@Param("id") Long id);

}
