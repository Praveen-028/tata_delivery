package com.tata.delivery.service;

import com.tata.delivery.entity.Booking;
import com.tata.delivery.entity.Payment;
import com.tata.delivery.entity.User;
import com.tata.delivery.repository.BookingRepository;
import com.tata.delivery.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Service class for Booking operations
 */
@Service
@Transactional
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    private final AtomicInteger bookingIdCounter = new AtomicInteger(1000);
    private final AtomicInteger trackingIdCounter = new AtomicInteger(5000);

    /**
     * Generate unique booking ID
     */
    private String generateBookingId() {
        return "BK" + System.currentTimeMillis() + bookingIdCounter.incrementAndGet();
    }

    /**
     * Generate unique tracking ID
     */
    private String generateTrackingId() {
        return "TR" + System.currentTimeMillis() + trackingIdCounter.incrementAndGet();
    }

    /**
     * Calculate delivery cost based on weight and delivery type
     */
    private BigDecimal calculateDeliveryCost(BigDecimal weight, Booking.DeliveryType deliveryType) {
        // Base rates
        BigDecimal baseRate = BigDecimal.valueOf(50); // Base rate for standard delivery
        BigDecimal expressRate = BigDecimal.valueOf(100); // Base rate for express delivery
        
        // Weight-based pricing (per 500 grams)
        BigDecimal weightCharges = weight.divide(BigDecimal.valueOf(500), 2, BigDecimal.ROUND_UP)
                .multiply(BigDecimal.valueOf(30));
        
        BigDecimal totalCost = deliveryType == Booking.DeliveryType.EXPRESS ? 
                expressRate.add(weightCharges) : baseRate.add(weightCharges);
        
        return totalCost;
    }

    /**
     * Create a new booking
     */
    public Booking createBooking(Booking booking, String userId) {
        // Get user
        User user = userService.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate IDs
        booking.setBookingId(generateBookingId());
        booking.setTrackingId(generateTrackingId());

        // Set user
        booking.setUser(user);

        // Calculate amount
        booking.setAmount(calculateDeliveryCost(booking.getParcelWeight(), booking.getDeliveryType()));

        // Set default status
        booking.setStatus(Booking.BookingStatus.BOOKED);
        booking.setBookingDate(LocalDateTime.now());

        // Save booking
        Booking savedBooking = bookingRepository.save(booking);

        // Create payment record
        Payment payment = new Payment();
        payment.setPaymentId("PAY" + System.currentTimeMillis());
        payment.setBooking(savedBooking);
        payment.setAmount(savedBooking.getAmount());
        payment.setPaymentMethod(savedBooking.getPaymentMethod());
        payment.setPaymentStatus(Payment.PaymentStatus.PENDING);
        
        paymentRepository.save(payment);

        // Send booking confirmation email
        try {
            emailService.sendBookingConfirmationEmail(user, savedBooking);
        } catch (Exception e) {
            System.err.println("Failed to send booking confirmation email: " + e.getMessage());
        }

        return savedBooking;
    }

    /**
     * Find booking by booking ID
     */
    public Optional<Booking> findByBookingId(String bookingId) {
        return bookingRepository.findById(bookingId);
    }

    /**
     * Find booking by tracking ID
     */
    public Optional<Booking> findByTrackingId(String trackingId) {
        return bookingRepository.findByTrackingId(trackingId);
    }

    /**
     * Get all bookings for a user
     */
    public List<Booking> getUserBookings(String userId) {
        return bookingRepository.findByUserIdOrderByBookingDateDesc(userId);
    }

    /**
     * Get all bookings (admin only)
     */
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    /**
     * Update booking status
     */
    public Booking updateBookingStatus(String bookingId, Booking.BookingStatus status) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus(status);
        booking.setUpdatedDate(LocalDateTime.now());

        Booking updatedBooking = bookingRepository.save(booking);

        // Send tracking update email
        try {
            emailService.sendTrackingUpdateEmail(booking.getUser(), updatedBooking);
        } catch (Exception e) {
            System.err.println("Failed to send tracking update email: " + e.getMessage());
        }

        return updatedBooking;
    }

    /**
     * Update pickup and drop times
     */
    public Booking updatePickupDropTimes(String bookingId, LocalDateTime pickupTime, LocalDateTime dropTime) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setPickupTime(pickupTime);
        booking.setDropTime(dropTime);
        booking.setUpdatedDate(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    /**
     * Cancel booking
     */
    public Booking cancelBooking(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        // Can only cancel if not picked up or in transit
        if (booking.getStatus() == Booking.BookingStatus.PICKED_UP || 
            booking.getStatus() == Booking.BookingStatus.IN_TRANSIT) {
            throw new RuntimeException("Cannot cancel booking after pickup");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setUpdatedDate(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    /**
     * Get bookings by status
     */
    public List<Booking> getBookingsByStatus(Booking.BookingStatus status) {
        return bookingRepository.findByStatus(status);
    }

    /**
     * Get bookings by delivery type
     */
    public List<Booking> getBookingsByDeliveryType(Booking.DeliveryType deliveryType) {
        return bookingRepository.findByDeliveryType(deliveryType);
    }

    /**
     * Get today's bookings
     */
    public List<Booking> getTodayBookings() {
        return bookingRepository.getTodayBookings();
    }

    /**
     * Get bookings by date range
     */
    public List<Booking> getBookingsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return bookingRepository.findByBookingDateBetween(startDate, endDate);
    }

    /**
     * Search bookings by receiver details
     */
    public List<Booking> searchBookingsByReceiver(String search) {
        return bookingRepository.searchByReceiver(search);
    }

    /**
     * Get booking statistics
     */
    public BookingStatistics getBookingStatistics() {
        long totalBookings = bookingRepository.count();
        long bookedCount = bookingRepository.countByStatus(Booking.BookingStatus.BOOKED);
        long pickedUpCount = bookingRepository.countByStatus(Booking.BookingStatus.PICKED_UP);
        long inTransitCount = bookingRepository.countByStatus(Booking.BookingStatus.IN_TRANSIT);
        long outForDeliveryCount = bookingRepository.countByStatus(Booking.BookingStatus.OUT_FOR_DELIVERY);
        long deliveredCount = bookingRepository.countByStatus(Booking.BookingStatus.DELIVERED);
        long cancelledCount = bookingRepository.countByStatus(Booking.BookingStatus.CANCELLED);

        Double totalRevenue = bookingRepository.getTotalRevenue();

        return new BookingStatistics(
                totalBookings, bookedCount, pickedUpCount, inTransitCount,
                outForDeliveryCount, deliveredCount, cancelledCount, totalRevenue
        );
    }

    /**
     * Booking statistics record
     */
    public record BookingStatistics(
            long totalBookings,
            long bookedCount,
            long pickedUpCount,
            long inTransitCount,
            long outForDeliveryCount,
            long deliveredCount,
            long cancelledCount,
            Double totalRevenue
    ) {}
}
