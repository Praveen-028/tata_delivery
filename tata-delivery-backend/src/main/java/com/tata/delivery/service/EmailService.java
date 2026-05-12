package com.tata.delivery.service;

import com.tata.delivery.entity.User;
import com.tata.delivery.entity.Booking;
import com.tata.delivery.entity.SupportTicket;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.format.DateTimeFormatter;

/**
 * Email service for sending notifications
 */
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    /**
     * Send registration email with user ID
     */
    public void sendRegistrationEmail(User user) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(user.getEmail());
        message.setSubject("Welcome to TATA Delivery - Your Account Details");

        String emailBody = String.format("""
            Dear %s,

            Welcome to TATA Delivery - Smart Parcel Management System!

            Your account has been successfully created. Here are your login details:

            User ID: %s
            Email: %s

            Please keep your User ID safe as you will need it for login.

            You can now:
            - Book parcels for delivery
            - Track your parcels in real-time
            - Schedule pickups
            - View booking history
            - Raise support tickets

            Thank you for choosing TATA Delivery!

            Best regards,
            TATA Delivery Team
            """, user.getName(), user.getUserId(), user.getEmail());

        message.setText(emailBody);
        mailSender.send(message);
    }

    /**
     * Send booking confirmation email
     */
    public void sendBookingConfirmationEmail(User user, Booking booking) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(user.getEmail());
        message.setSubject("Booking Confirmation - TATA Delivery");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

        String emailBody = String.format("""
            Dear %s,

            Your parcel booking has been confirmed!

            Booking Details:
            Booking ID: %s
            Tracking ID: %s
            Booking Date: %s

            Receiver Details:
            Name: %s
            Address: %s, %s, %s - %s
            Mobile: %s

            Parcel Details:
            Weight: %s grams
            Description: %s
            Delivery Type: %s
            Amount: ₹%.2f

            You can track your parcel using Tracking ID: %s

            Thank you for using TATA Delivery!

            Best regards,
            TATA Delivery Team
            """, 
            user.getName(),
            booking.getBookingId(),
            booking.getTrackingId(),
            booking.getBookingDate().format(formatter),
            booking.getReceiverName(),
            booking.getReceiverAddress(),
            booking.getReceiverCity(),
            booking.getReceiverState(),
            booking.getReceiverPin(),
            booking.getReceiverMobile(),
            booking.getParcelWeight(),
            booking.getParcelDescription(),
            booking.getDeliveryType(),
            booking.getAmount(),
            booking.getTrackingId());

        message.setText(emailBody);
        mailSender.send(message);
    }

    /**
     * Send tracking update email
     */
    public void sendTrackingUpdateEmail(User user, Booking booking) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(user.getEmail());
        message.setSubject("Delivery Update - " + booking.getTrackingId());

        String emailBody = String.format("""
            Dear %s,

            Your parcel status has been updated!

            Tracking ID: %s
            Current Status: %s
            Updated On: %s

            You can track your parcel in real-time using our tracking system.

            Thank you for choosing TATA Delivery!

            Best regards,
            TATA Delivery Team
            """, 
            user.getName(),
            booking.getTrackingId(),
            booking.getStatus(),
            java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));

        message.setText(emailBody);
        mailSender.send(message);
    }

    /**
     * Send password reset email
     */
    public void sendPasswordResetEmail(User user, String resetToken) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(user.getEmail());
        message.setSubject("Password Reset - TATA Delivery");

        String emailBody = String.format("""
            Dear %s,

            We received a request to reset your password for your TATA Delivery account.

            User ID: %s

            To reset your password, click on the link below or use the reset token:

            Reset Token: %s

            If you did not request a password reset, please ignore this email.

            For security reasons, this link will expire in 24 hours.

            Best regards,
            TATA Delivery Team
            """, user.getName(), user.getUserId(), resetToken);

        message.setText(emailBody);
        mailSender.send(message);
    }

    /**
     * Send support ticket response
     */
    public void sendSupportTicketResponse(User user, SupportTicket ticket) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(user.getEmail());
        message.setSubject("Support Ticket Update - " + ticket.getTicketId());

        String emailBody = String.format("""
            Dear %s,

            Your support ticket has been updated.

            Ticket ID: %s
            Subject: %s
            Status: %s

            Admin Response:
            %s

            If you have any further questions, please reply to this email or create a new support ticket.

            Thank you for contacting TATA Delivery Support!

            Best regards,
            TATA Delivery Support Team
            """, 
            user.getName(),
            ticket.getTicketId(),
            ticket.getSubject(),
            ticket.getStatus(),
            ticket.getAdminReply() != null ? ticket.getAdminReply() : "No response yet.");

        message.setText(emailBody);
        mailSender.send(message);
    }

    /**
     * Send contact form response
     */
    public void sendContactFormResponse(String name, String email, String subject, String message) {
        SimpleMailMessage customerMessage = new SimpleMailMessage();
        customerMessage.setFrom(fromEmail);
        customerMessage.setTo(email);
        customerMessage.setSubject("Thank you for contacting TATA Delivery");

        String customerBody = String.format("""
            Dear %s,

            Thank you for contacting TATA Delivery!

            We have received your message regarding: %s

            Our team will review your inquiry and get back to you within 24 hours.

            Reference ID: CONTACT-%d

            Best regards,
            TATA Delivery Team
            """, name, subject, System.currentTimeMillis());

        customerMessage.setText(customerBody);
        mailSender.send(customerMessage);

        // Send notification to admin
        SimpleMailMessage adminMessage = new SimpleMailMessage();
        adminMessage.setFrom(fromEmail);
        adminMessage.setTo(fromEmail);
        adminMessage.setSubject("New Contact Form Submission");

        String adminBody = String.format("""
            New contact form submission received:

            Name: %s
            Email: %s
            Subject: %s
            Message: %s
            Date: %s

            Please respond to the customer at your earliest convenience.
            """, 
            name, email, subject, message, 
            java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")));

        adminMessage.setText(adminBody);
        mailSender.send(adminMessage);
    }
}
