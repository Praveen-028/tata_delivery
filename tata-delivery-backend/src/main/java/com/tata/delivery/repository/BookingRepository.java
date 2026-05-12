package com.tata.delivery.repository;

import com.tata.delivery.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Booking entity
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {

    /**
     * Find booking by tracking ID
     */
    Optional<Booking> findByTrackingId(String trackingId);

    /**
     * Find all bookings by user ID
     */
    @Query("SELECT b FROM Booking b WHERE b.user.userId = :userId ORDER BY b.bookingDate DESC")
    List<Booking> findByUserIdOrderByBookingDateDesc(@Param("userId") String userId);

    /**
     * Find bookings by status
     */
    List<Booking> findByStatus(Booking.BookingStatus status);

    /**
     * Find bookings by user and status
     */
    @Query("SELECT b FROM Booking b WHERE b.user.userId = :userId AND b.status = :status ORDER BY b.bookingDate DESC")
    List<Booking> findByUserIdAndStatus(@Param("userId") String userId, @Param("status") Booking.BookingStatus status);

    /**
     * Check if tracking ID exists
     */
    boolean existsByTrackingId(String trackingId);

    /**
     * Count bookings by status
     */
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = :status")
    long countByStatus(@Param("status") Booking.BookingStatus status);

    /**
     * Count bookings by user
     */
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.user.userId = :userId")
    long countByUserId(@Param("userId") String userId);

    /**
     * Find bookings by date range
     */
    @Query("SELECT b FROM Booking b WHERE b.bookingDate BETWEEN :startDate AND :endDate ORDER BY b.bookingDate DESC")
    List<Booking> findByBookingDateBetween(@Param("startDate") LocalDateTime startDate, 
                                           @Param("endDate") LocalDateTime endDate);

    /**
     * Find bookings by pickup date
     */
    @Query("SELECT b FROM Booking b WHERE b.pickupTime BETWEEN :startDate AND :endDate ORDER BY b.pickupTime ASC")
    List<Booking> findByPickupTimeBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);

    /**
     * Find bookings by delivery type
     */
    List<Booking> findByDeliveryType(Booking.DeliveryType deliveryType);

    /**
     * Find bookings by payment method
     */
    List<Booking> findByPaymentMethod(Booking.PaymentMethod paymentMethod);

    /**
     * Search bookings by receiver name or mobile
     */
    @Query("SELECT b FROM Booking b WHERE b.receiverName LIKE %:search% OR b.receiverMobile LIKE %:search%")
    List<Booking> searchByReceiver(@Param("search") String search);

    /**
     * Get total revenue
     */
    @Query("SELECT SUM(b.amount) FROM Booking b WHERE b.status IN ('DELIVERED', 'OUT_FOR_DELIVERY')")
    Double getTotalRevenue();

    /**
     * Get today's bookings
     */
    @Query("SELECT b FROM Booking b WHERE DATE(b.bookingDate) = CURRENT_DATE ORDER BY b.bookingDate DESC")
    List<Booking> getTodayBookings();
}
