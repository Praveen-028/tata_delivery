package com.tata.delivery.repository;

import com.tata.delivery.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Payment entity
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {

    /**
     * Find payment by booking ID
     */
    Optional<Payment> findByBookingBookingId(String bookingId);

    /**
     * Find payments by status
     */
    List<Payment> findByPaymentStatus(Payment.PaymentStatus paymentStatus);

    /**
     * Find payments by payment method
     */
    List<Payment> findByPaymentMethod(com.tata.delivery.entity.Booking.PaymentMethod paymentMethod);

    /**
     * Count payments by status
     */
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentStatus = :status")
    long countByPaymentStatus(@Param("status") Payment.PaymentStatus status);

    /**
     * Find payments by date range
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentDate BETWEEN :startDate AND :endDate ORDER BY p.paymentDate DESC")
    List<Payment> findByPaymentDateBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);

    /**
     * Find payments by transaction ID
     */
    Optional<Payment> findByTransactionId(String transactionId);

    /**
     * Get total revenue by status
     */
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.paymentStatus = :status")
    Double getTotalRevenueByStatus(@Param("status") Payment.PaymentStatus status);

    /**
     * Get total revenue by payment method
     */
    @Query("SELECT p.paymentMethod, SUM(p.amount) FROM Payment p WHERE p.paymentStatus = 'COMPLETED' GROUP BY p.paymentMethod")
    List<Object[]> getRevenueByPaymentMethod();

    /**
     * Get today's payments
     */
    @Query("SELECT p FROM Payment p WHERE DATE(p.paymentDate) = CURRENT_DATE ORDER BY p.paymentDate DESC")
    List<Payment> getTodayPayments();

    /**
     * Get completed payments by date range
     */
    @Query("SELECT p FROM Payment p WHERE p.paymentStatus = 'COMPLETED' AND p.paymentDate BETWEEN :startDate AND :endDate ORDER BY p.paymentDate DESC")
    List<Payment> getCompletedPaymentsByDateRange(@Param("startDate") LocalDateTime startDate, 
                                                 @Param("endDate") LocalDateTime endDate);

    /**
     * Count payments by payment method
     */
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.paymentMethod = :method")
    long countByPaymentMethod(@Param("method") com.tata.delivery.entity.Booking.PaymentMethod method);
}
