
package com.eventsphere.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eventsphere.entity.Category;
import com.eventsphere.entity.Event;
import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.repository.CategoryRepository;
import com.eventsphere.repository.EventRepository;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final CategoryRepository categoryRepository;

    public EventService(EventRepository eventRepository,
                        CategoryRepository categoryRepository) {

        this.eventRepository = eventRepository;
        this.categoryRepository = categoryRepository;
    }
    
    
    //ResourceNotFoundException

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public Event getEventById(Long id) {

        return eventRepository.findById(id)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Event not found with ID: " + id));
    }

    public Event createEvent(Event event) {

        if (event.getTotalSeats() == null ||
            event.getTotalSeats() <= 0) {

            throw new IllegalArgumentException(
                "Total seats must be greater than zero");
        }

        if (event.getPrice() == null ||
            event.getPrice().signum() < 0) {

            throw new IllegalArgumentException(
                "Price cannot be negative");
        }

        if (event.getCategory() == null ||
            event.getCategory().getId() == null) {

            throw new IllegalArgumentException(
                "Category ID is required");
        }

        Long categoryId = event.getCategory().getId();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                    new ResourceNotFoundException("Category not found"));

        event.setCategory(category);
        event.setAvailableSeats(event.getTotalSeats());

        return eventRepository.save(event);
    }

    @Transactional
    public Event updateEvent(Long id, Event updated) {
        Event existing = eventRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));

        int sold = existing.getTotalSeats() - existing.getAvailableSeats();
        Integer total = updated.getTotalSeats();
        if (total == null || total <= 0 || total < sold) {
            throw new IllegalArgumentException(
                    "Total seats must be positive and at least " + sold);
        }
        if (updated.getPrice() == null || updated.getPrice().signum() < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }

        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setLocation(updated.getLocation());
        existing.setEventDate(updated.getEventDate());
        existing.setPrice(updated.getPrice());
        existing.setImageUrl(updated.getImageUrl());
        existing.setTotalSeats(total);
        existing.setAvailableSeats(total - sold);

        if (updated.getCategory() != null) {
            Category category = categoryRepository.findById(updated.getCategory().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            existing.setCategory(category);
        }
        return eventRepository.save(existing);
    }

    public void deleteEvent(Long id) {

        Event event = getEventById(id);

        eventRepository.delete(event);
    }
}
