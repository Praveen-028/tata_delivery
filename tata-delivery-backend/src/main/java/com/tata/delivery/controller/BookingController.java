package com.tata.delivery.controller;

import com.tata.delivery.entity.Booking;
import com.tata.delivery.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Booking controller for parcel booking operations
 */
@RestController
@RequestMapping("/booking")
@CrossOrigin(origins = "http://localhost:4200")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    /**
     * Create a new booking
     */
    @PostMapping("/create")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Map<String, Object>> createBooking(@Valid @RequestBody Booking booking) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userId = authentication.getName();

            Booking createdBooking = bookingService.createBooking(booking, userId);

            Map<String, Object> response = Map.of(
                    "message", "Booking created successfully",
                    "booking", createdBooking
            );

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get booking by booking ID
     */
    @GetMapping("/{bookingId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Booking> getBookingById(@PathVariable String bookingId) {
        Optional<Booking> bookingOpt = bookingService.findByBookingId(bookingId);
        return bookingOpt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get booking by tracking ID (public endpoint for tracking)
     */
    @GetMapping("/track/{trackingId}")
    public ResponseEntity<Map<String, Object>> trackBooking(@PathVariable String trackingId) {
        Optional<Booking> bookingOpt = bookingService.findByTrackingId(trackingId);
        if (bookingOpt.isPresent()) {
            Booking booking = bookingOpt.get();
            
            Map<String, Object> response = Map.of(
                    "trackingId", booking.getTrackingId(),
                    "bookingId", booking.getBookingId(),
                    "status", booking.getStatus(),
                    "receiverName", booking.getReceiverName(),
                    "receiverCity", booking.getReceiverCity(),
                    "receiverState", booking.getReceiverState(),
                    "bookingDate", booking.getBookingDate(),
                    "pickupTime", booking.getPickupTime(),
                    "dropTime", booking.getDropTime()
            );

            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * Get current user's bookings
     */
    @GetMapping("/my-bookings")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<Booking>> getMyBookings() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();

        List<Booking> bookings = bookingService.getUserBookings(userId);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Get all bookings (admin only)
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Booking>> getAllBookings() {
        List<Booking> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(bookings);
    }

    /**
     * Update booking status (admin only)
     */
    @PutMapping("/{bookingId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateBookingStatus(
            @PathVariable String bookingId,
            @RequestBody Map<String, Booking.BookingStatus> request) {

        try {
            Booking.BookingStatus status = request.get("status");
            Booking booking = bookingService.updateBookingStatus(bookingId, status);

            Map<String, Object> response = Map.of(
                    "message", "Booking status updated successfully",
                    "booking", booking
            );

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Update pickup and drop times (admin only)
     */
    @PutMapping("/{bookingId}/schedule")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateSchedule(
            @PathVariable String bookingId,
            @RequestBody Map<String, String> request) {

        try {
            LocalDateTime pickupTime = LocalDateTime.parse(request.get("pickupTime"));
            LocalDateTime dropTime = LocalDateTime.parse(request.get("dropTime"));

            Booking booking = bookingService.updatePickupDropTimes(bookingId, pickupTime, dropTime);

            Map<String, Object> response = Map.of(
                    "message", "Schedule updated successfully",
                    "booking", booking
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Cancel booking
     */
    @PutMapping("/{bookingId}/cancel")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Map<String, Object>> cancelBooking(@PathVariable String bookingId) {
        try {
            Booking booking = bookingService.cancelBooking(bookingId);

            Map<String, Object> response = Map.of(
                    "message", "Booking cancelled successfully",
                    "booking", booking
            );

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get bookings by status (admin only)
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Booking>> getBookingsByStatus(@PathVariable Booking.BookingStatus status) {
        List<Booking> bookings = bookingService.getBookingsByStatus(status);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Get bookings by delivery type (admin only)
     */
    @GetMapping("/delivery-type/{deliveryType}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Booking>> getBookingsByDeliveryType(@PathVariable Booking.DeliveryType deliveryType) {
        List<Booking> bookings = bookingService.getBookingsByDeliveryType(deliveryType);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Get today's bookings (admin only)
     */
    @GetMapping("/today")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Booking>> getTodayBookings() {
        List<Booking> bookings = bookingService.getTodayBookings();
        return ResponseEntity.ok(bookings);
    }

    /**
     * Get bookings by date range (admin only)
     */
    @GetMapping("/date-range")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Booking>> getBookingsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        List<Booking> bookings = bookingService.getBookingsByDateRange(startDate, endDate);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Search bookings by receiver details (admin only)
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Booking>> searchBookings(@RequestParam String query) {
        List<Booking> bookings = bookingService.searchBookingsByReceiver(query);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Get booking statistics (admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookingService.BookingStatistics> getBookingStatistics() {
        BookingService.BookingStatistics stats = bookingService.getBookingStatistics();
        return ResponseEntity.ok(stats);
    }

    /**
     * Calculate delivery cost
     */
    @PostMapping("/calculate-cost")
    public ResponseEntity<Map<String, Object>> calculateCost(@RequestBody Map<String, Object> request) {
        try {
            Double weight = Double.valueOf(request.get("weight").toString());
            String deliveryType = request.get("deliveryType").toString();

            // This method needs to be added to BookingService
            // For now, return a calculated cost based on weight and type
            Booking.DeliveryType type = Booking.DeliveryType.valueOf(deliveryType.toUpperCase());
            java.math.BigDecimal baseRate = type == Booking.DeliveryType.EXPRESS ? 
                    java.math.BigDecimal.valueOf(100) : java.math.BigDecimal.valueOf(50);
            java.math.BigDecimal weightCharges = java.math.BigDecimal.valueOf(weight)
                    .divide(java.math.BigDecimal.valueOf(500), 2, java.math.BigDecimal.ROUND_UP)
                    .multiply(java.math.BigDecimal.valueOf(30));
            java.math.BigDecimal cost = baseRate.add(weightCharges);

            return ResponseEntity.ok(Map.of("cost", cost));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid parameters"));
        }
    }
}
