
package com.eventsphere.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.eventsphere.dto.BookingRequest;
import com.eventsphere.dto.BookingResponse;
import com.eventsphere.entity.User;
import com.eventsphere.entity.UserRole;
import com.eventsphere.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
//@CrossOrigin(origins = "http://localhost:5173")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Book tickets using authenticated user
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(
            @RequestBody BookingRequest request,
            @AuthenticationPrincipal User user) {

        BookingResponse response =
                bookingService.createBooking(request, user.getId());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get bookings of currently logged-in user
    @GetMapping("/my")
    public ResponseEntity<List<BookingResponse>> getMyBookings(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(
                bookingService.getUserBookings(user.getId())
        );
    }

    // Get all bookings - ADMIN ONLY
    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllBookings(
            @AuthenticationPrincipal User user) {

        if (user == null || user.getRole() != UserRole.ADMIN) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Access denied. Admin only.");
        }

        return ResponseEntity.ok(
                bookingService.getAllBookings()
        );
    }

    // Get booking statistics - ADMIN ONLY
    @GetMapping("/admin/statistics")
    public ResponseEntity<?> getBookingStatistics(
            @AuthenticationPrincipal User user) {

        if (user == null || user.getRole() != UserRole.ADMIN) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body("Access denied. Admin only.");
        }

        Map<String, Object> statistics =
                bookingService.getBookingStatistics();

        return ResponseEntity.ok(statistics);
    }

    // Cancel booking belonging to authenticated user
    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal User user) {

        BookingResponse response =
                bookingService.cancelBooking(bookingId, user.getId());

        return ResponseEntity.ok(response);
    }
}
