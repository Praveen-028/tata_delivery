package com.tata.delivery.controller;

import com.tata.delivery.entity.SupportTicket;
import com.tata.delivery.service.SupportTicketService;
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
 * SupportTicket controller for support ticket operations
 */
@RestController
@RequestMapping("/support")
@CrossOrigin(origins = "http://localhost:4200")
public class SupportTicketController {

    @Autowired
    private SupportTicketService supportTicketService;

    /**
     * Create a new support ticket
     */
    @PostMapping("/create")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Map<String, Object>> createTicket(@Valid @RequestBody SupportTicket ticket) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String userId = authentication.getName();

            SupportTicket createdTicket = supportTicketService.createTicket(ticket, userId);

            Map<String, Object> response = Map.of(
                    "message", "Support ticket created successfully",
                    "ticket", createdTicket
            );

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get ticket by ticket ID
     */
    @GetMapping("/{ticketId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<SupportTicket> getTicketById(@PathVariable String ticketId) {
        Optional<SupportTicket> ticketOpt = supportTicketService.findByTicketId(ticketId);
        return ticketOpt.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get current user's tickets
     */
    @GetMapping("/my-tickets")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<SupportTicket>> getMyTickets() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();

        List<SupportTicket> tickets = supportTicketService.getUserTickets(userId);
        return ResponseEntity.ok(tickets);
    }

    /**
     * Get all tickets (admin only)
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SupportTicket>> getAllTickets() {
        List<SupportTicket> tickets = supportTicketService.getAllTickets();
        return ResponseEntity.ok(tickets);
    }

    /**
     * Update ticket status (admin only)
     */
    @PutMapping("/{ticketId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> updateTicketStatus(
            @PathVariable String ticketId,
            @RequestBody Map<String, SupportTicket.TicketStatus> request) {

        try {
            SupportTicket.TicketStatus status = request.get("status");
            SupportTicket ticket = supportTicketService.updateTicketStatus(ticketId, status);

            Map<String, Object> response = Map.of(
                    "message", "Ticket status updated successfully",
                    "ticket", ticket
            );

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Add admin reply to ticket (admin only)
     */
    @PutMapping("/{ticketId}/reply")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> addAdminReply(
            @PathVariable String ticketId,
            @RequestBody Map<String, Object> request) {

        try {
            String adminReply = (String) request.get("adminReply");
            SupportTicket.TicketStatus status = SupportTicket.TicketStatus.valueOf(
                    request.get("status").toString());

            SupportTicket ticket = supportTicketService.addAdminReply(ticketId, adminReply, status);

            Map<String, Object> response = Map.of(
                    "message", "Reply added successfully",
                    "ticket", ticket
            );

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get tickets by status (admin only)
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SupportTicket>> getTicketsByStatus(@PathVariable SupportTicket.TicketStatus status) {
        List<SupportTicket> tickets = supportTicketService.getTicketsByStatus(status);
        return ResponseEntity.ok(tickets);
    }

    /**
     * Get unresolved tickets (admin only)
     */
    @GetMapping("/unresolved")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SupportTicket>> getUnresolvedTickets() {
        List<SupportTicket> tickets = supportTicketService.getUnresolvedTickets();
        return ResponseEntity.ok(tickets);
    }

    /**
     * Get tickets needing attention (admin only)
     */
    @GetMapping("/needing-attention")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SupportTicket>> getTicketsNeedingAttention() {
        List<SupportTicket> tickets = supportTicketService.getTicketsNeedingAttention();
        return ResponseEntity.ok(tickets);
    }

    /**
     * Get today's tickets (admin only)
     */
    @GetMapping("/today")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SupportTicket>> getTodayTickets() {
        List<SupportTicket> tickets = supportTicketService.getTodayTickets();
        return ResponseEntity.ok(tickets);
    }

    /**
     * Search tickets (admin only)
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SupportTicket>> searchTickets(@RequestParam String query) {
        List<SupportTicket> tickets = supportTicketService.searchTickets(query);
        return ResponseEntity.ok(tickets);
    }

    /**
     * Get tickets by date range (admin only)
     */
    @GetMapping("/date-range")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SupportTicket>> getTicketsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        List<SupportTicket> tickets = supportTicketService.getTicketsByDateRange(startDate, endDate);
        return ResponseEntity.ok(tickets);
    }

    /**
     * Close ticket (admin only)
     */
    @PutMapping("/{ticketId}/close")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> closeTicket(@PathVariable String ticketId) {
        try {
            SupportTicket ticket = supportTicketService.closeTicket(ticketId);

            Map<String, Object> response = Map.of(
                    "message", "Ticket closed successfully",
                    "ticket", ticket
            );

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Delete ticket (admin only)
     */
    @DeleteMapping("/{ticketId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteTicket(@PathVariable String ticketId) {
        try {
            supportTicketService.deleteTicket(ticketId);
            return ResponseEntity.ok(Map.of("message", "Ticket deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get ticket statistics (admin only)
     */
    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SupportTicketService.TicketStatistics> getTicketStatistics() {
        SupportTicketService.TicketStatistics stats = supportTicketService.getTicketStatistics();
        return ResponseEntity.ok(stats);
    }
}
