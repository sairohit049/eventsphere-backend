
package com.eventsphere.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.eventsphere.entity.Event;
import com.eventsphere.service.EventService;

@RestController
@RequestMapping("/api/events")
//@CrossOrigin(origins = "http://localhost:5173")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping
    public List<Event> getAllEvents() {
        return service.getAllEvents();
    }

    @GetMapping("/{id}")
    public Event getEventById(@PathVariable Long id) {
        return service.getEventById(id);
    }

    @PostMapping
    public Event createEvent(@RequestBody Event event) {
        return service.createEvent(event);
    }

    @PutMapping("/{id}")
    public Event updateEvent(
            @PathVariable Long id,
            @RequestBody Event event) {

        return service.updateEvent(id, event);
    }

    @DeleteMapping("/{id}")
    public String deleteEvent(@PathVariable Long id) {

        service.deleteEvent(id);

        return "Event deleted successfully";
    }
}
