package com.tata.delivery.service;

import com.tata.delivery.entity.SupportTicket;
import com.tata.delivery.entity.User;
import com.tata.delivery.repository.SupportTicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service class for SupportTicket operations
 */
@Service
@Transactional
public class SupportTicketService {

    @Autowired
    private SupportTicketRepository supportTicketRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    private final AtomicInteger ticketIdCounter = new AtomicInteger(1000);

    /**
     * Generate unique ticket ID
     */
    private String generateTicketId() {
        return "TK" + System.currentTimeMillis() + ticketIdCounter.incrementAndGet();
    }

    /**
     * Create a new support ticket
     */
    public SupportTicket createTicket(SupportTicket ticket, String userId) {
        // Get user
        User user = userService.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate ticket ID
        ticket.setTicketId(generateTicketId());

        // Set user and default values
        ticket.setUser(user);
        ticket.setStatus(SupportTicket.TicketStatus.OPEN);
        ticket.setCreatedDate(LocalDateTime.now());

        // Save ticket
        SupportTicket savedTicket = supportTicketRepository.save(ticket);

        // Send confirmation email to user
        try {
            emailService.sendSupportTicketResponse(user, savedTicket);
        } catch (Exception e) {
            System.err.println("Failed to send support ticket confirmation email: " + e.getMessage());
        }

        return savedTicket;
    }

    /**
     * Find ticket by ticket ID
     */
    public Optional<SupportTicket> findByTicketId(String ticketId) {
        return supportTicketRepository.findById(ticketId);
    }

    /**
     * Get all tickets for a user
     */
    public List<SupportTicket> getUserTickets(String userId) {
        return supportTicketRepository.findByUserIdOrderByCreatedDateDesc(userId);
    }

    /**
     * Get all tickets (admin only)
     */
    public List<SupportTicket> getAllTickets() {
        return supportTicketRepository.findAll();
    }

    /**
     * Update ticket status
     */
    public SupportTicket updateTicketStatus(String ticketId, SupportTicket.TicketStatus status) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        ticket.setStatus(status);
        ticket.setUpdatedDate(LocalDateTime.now());

        SupportTicket updatedTicket = supportTicketRepository.save(ticket);

        // Send email notification to user if status changed
        try {
            emailService.sendSupportTicketResponse(ticket.getUser(), updatedTicket);
        } catch (Exception e) {
            System.err.println("Failed to send ticket status update email: " + e.getMessage());
        }

        return updatedTicket;
    }

    /**
     * Add admin reply to ticket
     */
    public SupportTicket addAdminReply(String ticketId, String adminReply, SupportTicket.TicketStatus status) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        ticket.setAdminReply(adminReply);
        ticket.setStatus(status);
        ticket.setUpdatedDate(LocalDateTime.now());

        SupportTicket updatedTicket = supportTicketRepository.save(ticket);

        // Send email notification to user
        try {
            emailService.sendSupportTicketResponse(ticket.getUser(), updatedTicket);
        } catch (Exception e) {
            System.err.println("Failed to send ticket reply email: " + e.getMessage());
        }

        return updatedTicket;
    }

    /**
     * Get tickets by status
     */
    public List<SupportTicket> getTicketsByStatus(SupportTicket.TicketStatus status) {
        return supportTicketRepository.findByStatus(status);
    }

    /**
     * Get unresolved tickets (admin only)
     */
    public List<SupportTicket> getUnresolvedTickets() {
        return supportTicketRepository.findUnresolvedTickets();
    }

    /**
     * Get tickets needing attention (open for more than 24 hours)
     */
    public List<SupportTicket> getTicketsNeedingAttention() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(24);
        return supportTicketRepository.findTicketsNeedingAttention(threshold);
    }

    /**
     * Get today's tickets
     */
    public List<SupportTicket> getTodayTickets() {
        return supportTicketRepository.getTodayTickets();
    }

    /**
     * Search tickets by subject or description
     */
    public List<SupportTicket> searchTickets(String search) {
        return supportTicketRepository.searchTickets(search);
    }

    /**
     * Get tickets by date range
     */
    public List<SupportTicket> getTicketsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return supportTicketRepository.findByCreatedDateBetween(startDate, endDate);
    }

    /**
     * Get ticket statistics
     */
    public TicketStatistics getTicketStatistics() {
        long totalTickets = supportTicketRepository.count();
        long openTickets = supportTicketRepository.countByStatus(SupportTicket.TicketStatus.OPEN);
        long inProgressTickets = supportTicketRepository.countByStatus(SupportTicket.TicketStatus.IN_PROGRESS);
        long resolvedTickets = supportTicketRepository.countByStatus(SupportTicket.TicketStatus.RESOLVED);
        long closedTickets = supportTicketRepository.countByStatus(SupportTicket.TicketStatus.CLOSED);

        return new TicketStatistics(
                totalTickets, openTickets, inProgressTickets, resolvedTickets, closedTickets
        );
    }

    /**
     * Close ticket (admin only)
     */
    public SupportTicket closeTicket(String ticketId) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        ticket.setStatus(SupportTicket.TicketStatus.CLOSED);
        ticket.setUpdatedDate(LocalDateTime.now());

        return supportTicketRepository.save(ticket);
    }

    /**
     * Delete ticket (admin only)
     */
    public void deleteTicket(String ticketId) {
        if (!supportTicketRepository.existsById(ticketId)) {
            throw new RuntimeException("Ticket not found");
        }
        supportTicketRepository.deleteById(ticketId);
    }

    /**
     * Ticket statistics record
     */
    public record TicketStatistics(
            long totalTickets,
            long openTickets,
            long inProgressTickets,
            long resolvedTickets,
            long closedTickets
    ) {}
}
