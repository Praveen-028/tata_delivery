package com.tata.delivery.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Booking entity representing parcel bookings in the system
 */
@Entity
@Table(name = "bookings")
public class Booking {
    
    @Id
    @Column(name = "booking_id", length = 20)
    private String bookingId;
    
    @Column(name = "tracking_id", length = 20, unique = true, nullable = false)
    private String trackingId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @NotBlank(message = "Receiver name is required")
    @Size(max = 50, message = "Receiver name must not exceed 50 characters")
    @Column(name = "receiver_name", nullable = false)
    private String receiverName;
    
    @NotBlank(message = "Receiver address is required")
    @Column(name = "receiver_address", nullable = false, length = 500)
    private String receiverAddress;
    
    @NotBlank(message = "Receiver city is required")
    @Column(name = "receiver_city", nullable = false)
    private String receiverCity;
    
    @NotBlank(message = "Receiver state is required")
    @Column(name = "receiver_state", nullable = false)
    private String receiverState;
    
    @NotBlank(message = "Receiver PIN code is required")
    @Column(name = "receiver_pin", nullable = false, length = 6)
    private String receiverPin;
    
    @NotBlank(message = "Receiver mobile is required")
    @Pattern(regexp = "\\d{10}", message = "Receiver mobile must be 10 digits")
    @Column(name = "receiver_mobile", nullable = false, length = 10)
    private String receiverMobile;
    
    @NotNull(message = "Parcel weight is required")
    @DecimalMin(value = "0.1", message = "Weight must be at least 0.1 grams")
    @Column(name = "parcel_weight", nullable = false)
    private BigDecimal parcelWeight;
    
    @NotBlank(message = "Parcel description is required")
    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(name = "parcel_description", nullable = false)
    private String parcelDescription;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_type", nullable = false)
    private DeliveryType deliveryType = DeliveryType.STANDARD;
    
    @Column(name = "pickup_time")
    private LocalDateTime pickupTime;
    
    @Column(name = "drop_time")
    private LocalDateTime dropTime;
    
    @Column(name = "packing_preference")
    private String packingPreference;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than 0")
    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BookingStatus status = BookingStatus.BOOKED;
    
    @Column(name = "booking_date", nullable = false)
    private LocalDateTime bookingDate;
    
    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
    
    public enum DeliveryType {
        STANDARD, EXPRESS
    }
    
    public enum PaymentMethod {
        CARD, UPI, NET_BANKING
    }
    
    public enum BookingStatus {
        BOOKED, PICKED_UP, IN_TRANSIT, OUT_FOR_DELIVERY, DELIVERED, CANCELLED
    }
    
    // Constructors
    public Booking() {
        this.bookingDate = LocalDateTime.now();
    }
    
    public Booking(String bookingId, String trackingId, User user) {
        this();
        this.bookingId = bookingId;
        this.trackingId = trackingId;
        this.user = user;
    }
    
    // Getters and Setters
    public String getBookingId() {
        return bookingId;
    }
    
    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }
    
    public String getTrackingId() {
        return trackingId;
    }
    
    public void setTrackingId(String trackingId) {
        this.trackingId = trackingId;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public String getReceiverName() {
        return receiverName;
    }
    
    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }
    
    public String getReceiverAddress() {
        return receiverAddress;
    }
    
    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }
    
    public String getReceiverCity() {
        return receiverCity;
    }
    
    public void setReceiverCity(String receiverCity) {
        this.receiverCity = receiverCity;
    }
    
    public String getReceiverState() {
        return receiverState;
    }
    
    public void setReceiverState(String receiverState) {
        this.receiverState = receiverState;
    }
    
    public String getReceiverPin() {
        return receiverPin;
    }
    
    public void setReceiverPin(String receiverPin) {
        this.receiverPin = receiverPin;
    }
    
    public String getReceiverMobile() {
        return receiverMobile;
    }
    
    public void setReceiverMobile(String receiverMobile) {
        this.receiverMobile = receiverMobile;
    }
    
    public BigDecimal getParcelWeight() {
        return parcelWeight;
    }
    
    public void setParcelWeight(BigDecimal parcelWeight) {
        this.parcelWeight = parcelWeight;
    }
    
    public String getParcelDescription() {
        return parcelDescription;
    }
    
    public void setParcelDescription(String parcelDescription) {
        this.parcelDescription = parcelDescription;
    }
    
    public DeliveryType getDeliveryType() {
        return deliveryType;
    }
    
    public void setDeliveryType(DeliveryType deliveryType) {
        this.deliveryType = deliveryType;
    }
    
    public LocalDateTime getPickupTime() {
        return pickupTime;
    }
    
    public void setPickupTime(LocalDateTime pickupTime) {
        this.pickupTime = pickupTime;
    }
    
    public LocalDateTime getDropTime() {
        return dropTime;
    }
    
    public void setDropTime(LocalDateTime dropTime) {
        this.dropTime = dropTime;
    }
    
    public String getPackingPreference() {
        return packingPreference;
    }
    
    public void setPackingPreference(String packingPreference) {
        this.packingPreference = packingPreference;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
    
    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
    
    public BookingStatus getStatus() {
        return status;
    }
    
    public void setStatus(BookingStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getBookingDate() {
        return bookingDate;
    }
    
    public void setBookingDate(LocalDateTime bookingDate) {
        this.bookingDate = bookingDate;
    }
    
    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }
    
    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedDate = LocalDateTime.now();
    }
}
