
package com.eventsphere.service;

import java.math.BigDecimal;
//import com.eventsphere.exception.ResourceNotFoundException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eventsphere.dto.BookingRequest;
import com.eventsphere.dto.BookingResponse;
import com.eventsphere.entity.Booking;
import com.eventsphere.entity.BookingStatus;
import com.eventsphere.entity.Event;
import com.eventsphere.entity.User;
import com.eventsphere.exception.ResourceNotFoundException;
import com.eventsphere.repository.BookingRepository;
import com.eventsphere.repository.EventRepository;
import com.eventsphere.repository.UserRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public BookingService(
            BookingRepository bookingRepository,
            EventRepository eventRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

   // ResourceNotFoundException
    // CREATE BOOKING
    @Transactional
    public BookingResponse createBooking(
            BookingRequest request, Long userId) {

        if (userId == null ||
            request.getEventId() == null ||
            request.getQuantity() == null) {

            throw new IllegalArgumentException(
                    "Event ID and quantity are required");
        }

        if (request.getQuantity() <= 0) {
            throw new IllegalArgumentException(
                    "Ticket quantity must be greater than zero");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        Event event = eventRepository
                .findByIdForUpdate(request.getEventId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        if (event.getEventDate() == null ||
            !event.getEventDate().isAfter(LocalDateTime.now())) {

            throw new IllegalArgumentException(
                    "This event is no longer available for booking");
        }

        if (event.getAvailableSeats() == null ||
            event.getAvailableSeats() < request.getQuantity()) {

            throw new IllegalArgumentException(
                    "Not enough tickets available");
        }

        if (event.getPrice() == null ||
            event.getPrice().signum() < 0) {

            throw new IllegalArgumentException(
                    "Invalid event ticket price");
        }

        BigDecimal totalAmount = event.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        event.setAvailableSeats(
                event.getAvailableSeats() - request.getQuantity());

        eventRepository.save(event);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setEvent(event);
        booking.setQuantity(request.getQuantity());
        booking.setTotalAmount(totalAmount);
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setBookingDate(LocalDateTime.now());

        Booking savedBooking = bookingRepository.save(booking);

        return convertToResponse(savedBooking);
    }

    // GET LOGGED-IN USER BOOKINGS
    @Transactional(readOnly = true)
    public List<BookingResponse> getUserBookings(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }

        return bookingRepository.findByUserId(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET ALL BOOKINGS - ADMIN
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {

        return bookingRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET BOOKING STATISTICS - ADMIN
    @Transactional(readOnly = true)
    public Map<String, Object> getBookingStatistics() {

        List<Booking> bookings = bookingRepository.findAll();

        long totalBookings = bookings.size();

        long confirmedBookings = bookings.stream()
                .filter(booking ->
                        booking.getStatus() == BookingStatus.CONFIRMED)
                .count();

        long cancelledBookings = bookings.stream()
                .filter(booking ->
                        booking.getStatus() == BookingStatus.CANCELLED)
                .count();

        BigDecimal totalRevenue = bookings.stream()
                .filter(booking ->
                        booking.getStatus() == BookingStatus.CONFIRMED)
                .map(Booking::getTotalAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of(
                "totalBookings", totalBookings,
                "confirmedBookings", confirmedBookings,
                "cancelledBookings", cancelledBookings,
                "totalRevenue", totalRevenue
        );
    }

    // CANCEL BOOKING
    @Transactional
    public BookingResponse cancelBooking(
            Long bookingId, Long userId) {

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found"));

        if (!booking.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException(
                    "You cannot cancel another user's booking");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Booking is already cancelled");
        }

        Event event = eventRepository
                .findByIdForUpdate(booking.getEvent().getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Event not found"));

        event.setAvailableSeats(
                event.getAvailableSeats() + booking.getQuantity());

        eventRepository.save(event);

        booking.setStatus(BookingStatus.CANCELLED);

        Booking updatedBooking = bookingRepository.save(booking);

        return convertToResponse(updatedBooking);
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private BookingResponse convertToResponse(Booking booking) {

        return new BookingResponse(
                booking.getId(),
                booking.getUser().getId(),
                booking.getUser().getName(),
                booking.getEvent().getId(),
                booking.getEvent().getTitle(),
                booking.getQuantity(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getBookingDate()
        );
    }
}
