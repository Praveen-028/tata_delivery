package com.tata.delivery.controller;

import com.tata.delivery.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Admin controller for administrative operations and dashboard
 */
@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "http://localhost:4200")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private SupportTicketService supportTicketService;

    /**
     * Get dashboard statistics
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardStatistics() {
        UserService.UserStatistics userStats = userService.getUserStatistics();
        BookingService.BookingStatistics bookingStats = bookingService.getBookingStatistics();
        SupportTicketService.TicketStatistics ticketStats = supportTicketService.getTicketStatistics();

        Map<String, Object> dashboard = Map.of(
                "userStatistics", userStats,
                "bookingStatistics", bookingStats,
                "ticketStatistics", ticketStats,
                "recentBookings", bookingService.getTodayBookings(),
                "unresolvedTickets", supportTicketService.getUnresolvedTickets(),
                "ticketsNeedingAttention", supportTicketService.getTicketsNeedingAttention()
        );

        return ResponseEntity.ok(dashboard);
    }

    /**
     * Get all users summary
     */
    @GetMapping("/users-summary")
    public ResponseEntity<Map<String, Object>> getUsersSummary() {
        var allUsers = userService.getAllUsers();
        var customers = userService.getUsersByRole(com.tata.delivery.entity.User.Role.CUSTOMER);
        var admins = userService.getUsersByRole(com.tata.delivery.entity.User.Role.ADMIN);
        var activeUsers = userService.getUsersByStatus(com.tata.delivery.entity.User.UserStatus.ACTIVE);

        Map<String, Object> summary = Map.of(
                "totalUsers", allUsers.size(),
                "customers", customers.size(),
                "admins", admins.size(),
                "activeUsers", activeUsers.size(),
                "users", allUsers
        );

        return ResponseEntity.ok(summary);
    }

    /**
     * Get all bookings summary
     */
    @GetMapping("/bookings-summary")
    public ResponseEntity<Map<String, Object>> getBookingsSummary() {
        var allBookings = bookingService.getAllBookings();
        var todayBookings = bookingService.getTodayBookings();
        var expressBookings = bookingService.getBookingsByDeliveryType(com.tata.delivery.entity.Booking.DeliveryType.EXPRESS);
        var standardBookings = bookingService.getBookingsByDeliveryType(com.tata.delivery.entity.Booking.DeliveryType.STANDARD);

        Map<String, Object> summary = Map.of(
                "totalBookings", allBookings.size(),
                "todayBookings", todayBookings.size(),
                "expressBookings", expressBookings.size(),
                "standardBookings", standardBookings.size(),
                "bookings", allBookings
        );

        return ResponseEntity.ok(summary);
    }

    /**
     * Get all support tickets summary
     */
    @GetMapping("/tickets-summary")
    public ResponseEntity<Map<String, Object>> getTicketsSummary() {
        var allTickets = supportTicketService.getAllTickets();
        var openTickets = supportTicketService.getTicketsByStatus(com.tata.delivery.entity.SupportTicket.TicketStatus.OPEN);
        var inProgressTickets = supportTicketService.getTicketsByStatus(com.tata.delivery.entity.SupportTicket.TicketStatus.IN_PROGRESS);
        var resolvedTickets = supportTicketService.getTicketsByStatus(com.tata.delivery.entity.SupportTicket.TicketStatus.RESOLVED);

        Map<String, Object> summary = Map.of(
                "totalTickets", allTickets.size(),
                "openTickets", openTickets.size(),
                "inProgressTickets", inProgressTickets.size(),
                "resolvedTickets", resolvedTickets.size(),
                "tickets", allTickets
        );

        return ResponseEntity.ok(summary);
    }

    /**
     * Get system health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> getSystemHealth() {
        Map<String, Object> health = Map.of(
                "status", "UP",
                "database", "CONNECTED",
                "timestamp", System.currentTimeMillis(),
                "version", "1.0.0"
        );

        return ResponseEntity.ok(health);
    }

    /**
     * Get recent activities
     */
    @GetMapping("/recent-activities")
    public ResponseEntity<Map<String, Object>> getRecentActivities() {
        Map<String, Object> activities = Map.of(
                "recentBookings", bookingService.getTodayBookings(),
                "recentTickets", supportTicketService.getTodayTickets(),
                "unresolvedTickets", supportTicketService.getUnresolvedTickets()
        );

        return ResponseEntity.ok(activities);
    }

    /**
     * Get revenue analytics
     */
    @GetMapping("/revenue")
    public ResponseEntity<Map<String, Object>> getRevenueAnalytics() {
        var bookingStats = bookingService.getBookingStatistics();
        
        Map<String, Object> revenue = Map.of(
                "totalRevenue", bookingStats.totalRevenue(),
                "deliveredBookings", bookingStats.deliveredCount(),
                "averageRevenuePerBooking", bookingStats.totalRevenue() != null ? 
                        bookingStats.totalRevenue() / bookingStats.deliveredCount() : 0.0
        );

        return ResponseEntity.ok(revenue);
    }

    /**
     * Get performance metrics
     */
    @GetMapping("/performance")
    public ResponseEntity<Map<String, Object>> getPerformanceMetrics() {
        var bookingStats = bookingService.getBookingStatistics();
        var ticketStats = supportTicketService.getTicketStatistics();

        Map<String, Object> metrics = Map.of(
                "deliveryRate", bookingStats.totalBookings() > 0 ? 
                        (double) bookingStats.deliveredCount() / bookingStats.totalBookings() * 100 : 0.0,
                "cancellationRate", bookingStats.totalBookings() > 0 ? 
                        (double) bookingStats.cancelledCount() / bookingStats.totalBookings() * 100 : 0.0,
                "ticketResolutionRate", ticketStats.totalTickets() > 0 ? 
                        (double) ticketStats.resolvedTickets() / ticketStats.totalTickets() * 100 : 0.0,
                "totalBookings", bookingStats.totalBookings(),
                "totalTickets", ticketStats.totalTickets()
        );

        return ResponseEntity.ok(metrics);
    }
}
