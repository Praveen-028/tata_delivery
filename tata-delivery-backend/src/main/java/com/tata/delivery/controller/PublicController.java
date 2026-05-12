package com.tata.delivery.controller;

import com.tata.delivery.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Public controller for public endpoints like contact form
 */
@RestController
@RequestMapping("/public")
@CrossOrigin(origins = "http://localhost:4200")
public class PublicController {

    @Autowired
    private EmailService emailService;

    /**
     * Contact form submission
     */
    @PostMapping("/contact")
    public ResponseEntity<Map<String, String>> submitContactForm(@RequestBody Map<String, String> contactRequest) {
        try {
            String name = contactRequest.get("name");
            String email = contactRequest.get("email");
            String subject = contactRequest.get("subject");
            String message = contactRequest.get("message");

            // Validate required fields
            if (name == null || name.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                subject == null || subject.trim().isEmpty() ||
                message == null || message.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "All fields are required"));
            }

            // Send contact form emails
            emailService.sendContactFormResponse(name, email, subject, message);

            return ResponseEntity.ok(Map.of("message", "Contact form submitted successfully. We will get back to you soon."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to submit contact form"));
        }
    }

    /**
     * Get system information
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getSystemInfo() {
        Map<String, Object> info = Map.of(
                "applicationName", "TATA Delivery",
                "tagline", "Smart Parcel Management System",
                "version", "1.0.0",
                "description", "A comprehensive parcel management system for booking, tracking, and managing deliveries",
                "features", Map.of(
                        "customerFeatures", new String[]{
                                "Secure Parcel Booking",
                                "Real Time Parcel Tracking",
                                "Pickup Scheduling",
                                "Delivery Notifications",
                                "Invoice Generation",
                                "Customer Support"
                        },
                        "adminFeatures", new String[]{
                                "User Management",
                                "Booking Management",
                                "Delivery Status Updates",
                                "Support Ticket Management",
                                "Revenue Analytics",
                                "Performance Metrics"
                        }
                )
        );

        return ResponseEntity.ok(info);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = Map.of(
                "status", "UP",
                "timestamp", System.currentTimeMillis(),
                "application", "TATA Delivery Backend"
        );

        return ResponseEntity.ok(health);
    }

    /**
     * Get available delivery types
     */
    @GetMapping("/delivery-types")
    public ResponseEntity<Map<String, Object>> getDeliveryTypes() {
        Map<String, Object> deliveryTypes = Map.of(
                "deliveryTypes", new String[]{
                        "STANDARD",
                        "EXPRESS"
                },
                "paymentMethods", new String[]{
                        "CARD",
                        "UPI",
                        "NET_BANKING"
                },
                "bookingStatuses", new String[]{
                        "BOOKED",
                        "PICKED_UP",
                        "IN_TRANSIT",
                        "OUT_FOR_DELIVERY",
                        "DELIVERED",
                        "CANCELLED"
                }
        );

        return ResponseEntity.ok(deliveryTypes);
    }
}
