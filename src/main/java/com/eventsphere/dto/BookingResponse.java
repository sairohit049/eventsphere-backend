
package com.eventsphere.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.eventsphere.entity.BookingStatus;

public class BookingResponse {

    private Long bookingId;
    private Long userId;
    private String userName;
    private Long eventId;
    private String eventTitle;
    private Integer quantity;
    private BigDecimal totalAmount;
    private BookingStatus status;
    private LocalDateTime bookingDate;

    public BookingResponse() {
    }

    public BookingResponse(
            Long bookingId,
            Long userId,
            String userName,
            Long eventId,
            String eventTitle,
            Integer quantity,
            BigDecimal totalAmount,
            BookingStatus status,
            LocalDateTime bookingDate) {

        this.bookingId = bookingId;
        this.userId = userId;
        this.userName = userName;
        this.eventId = eventId;
        this.eventTitle = eventTitle;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.status = status;
        this.bookingDate = bookingDate;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public Long getEventId() {
        return eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getBookingDate() {
        return bookingDate;
    }
}
