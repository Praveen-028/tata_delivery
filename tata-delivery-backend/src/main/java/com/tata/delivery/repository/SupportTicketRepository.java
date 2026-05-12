package com.tata.delivery.repository;

import com.tata.delivery.entity.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for SupportTicket entity
 */
@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, String> {

    /**
     * Find all tickets by user ID
     */
    @Query("SELECT t FROM SupportTicket t WHERE t.user.userId = :userId ORDER BY t.createdDate DESC")
    List<SupportTicket> findByUserIdOrderByCreatedDateDesc(@Param("userId") String userId);

    /**
     * Find tickets by status
     */
    List<SupportTicket> findByStatus(SupportTicket.TicketStatus status);

    /**
     * Find tickets by user and status
     */
    @Query("SELECT t FROM SupportTicket t WHERE t.user.userId = :userId AND t.status = :status ORDER BY t.createdDate DESC")
    List<SupportTicket> findByUserIdAndStatus(@Param("userId") String userId, 
                                              @Param("status") SupportTicket.TicketStatus status);

    /**
     * Count tickets by status
     */
    @Query("SELECT COUNT(t) FROM SupportTicket t WHERE t.status = :status")
    long countByStatus(@Param("status") SupportTicket.TicketStatus status);

    /**
     * Count tickets by user
     */
    @Query("SELECT COUNT(t) FROM SupportTicket t WHERE t.user.userId = :userId")
    long countByUserId(@Param("userId") String userId);

    /**
     * Find tickets by date range
     */
    @Query("SELECT t FROM SupportTicket t WHERE t.createdDate BETWEEN :startDate AND :endDate ORDER BY t.createdDate DESC")
    List<SupportTicket> findByCreatedDateBetween(@Param("startDate") LocalDateTime startDate, 
                                                @Param("endDate") LocalDateTime endDate);

    /**
     * Find tickets by subject containing keyword
     */
    @Query("SELECT t FROM SupportTicket t WHERE t.subject LIKE %:keyword% ORDER BY t.createdDate DESC")
    List<SupportTicket> findBySubjectContaining(@Param("keyword") String keyword);

    /**
     * Find unresolved tickets
     */
    @Query("SELECT t FROM SupportTicket t WHERE t.status IN ('OPEN', 'IN_PROGRESS') ORDER BY t.createdDate ASC")
    List<SupportTicket> findUnresolvedTickets();

    /**
     * Find tickets that need admin attention (open tickets older than 24 hours)
     */
    @Query("SELECT t FROM SupportTicket t WHERE t.status = 'OPEN' AND t.createdDate < :threshold ORDER BY t.createdDate ASC")
    List<SupportTicket> findTicketsNeedingAttention(@Param("threshold") LocalDateTime threshold);

    /**
     * Get today's tickets
     */
    @Query("SELECT t FROM SupportTicket t WHERE DATE(t.createdDate) = CURRENT_DATE ORDER BY t.createdDate DESC")
    List<SupportTicket> getTodayTickets();

    /**
     * Search tickets by subject or description
     */
    @Query("SELECT t FROM SupportTicket t WHERE t.subject LIKE %:search% OR t.description LIKE %:search%")
    List<SupportTicket> searchTickets(@Param("search") String search);
}
