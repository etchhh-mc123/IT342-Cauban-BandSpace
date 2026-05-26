package edu.cit.cauban.bandspace.features.auth.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import edu.cit.cauban.bandspace.features.booking.model.Booking;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendVerificationEmail(String toEmail, String firstName, String token) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("BandSpace - Verify Your Email Address");

            String verificationUrl = "http://localhost:3000/verify?token=" + token;

            String htmlContent = "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #eee; border-radius: 10px;'>" +
                    "<h2 style='color: #8b0000; text-align: center;'>Welcome to BandSpace!</h2>" +
                    "<p>Hi " + firstName + ",</p>" +
                    "<p>Thank you for registering. Please click the button below to verify your email address and activate your account:</p>" +
                    "<div style='text-align: center; margin: 30px 0;'>" +
                    "<a href='" + verificationUrl + "' style='background-color: #8b0000; color: white; padding: 12px 24px; text-decoration: none; border-radius: 5px; font-weight: bold;'>Verify Email</a>" +
                    "</div>" +
                    "<p>Or copy and paste this link into your browser:</p>" +
                    "<p style='word-break: break-all; color: #555;'><a href='" + verificationUrl + "'>" + verificationUrl + "</a></p>" +
                    "<br><p>Rock on,<br>The BandSpace Team</p>" +
                    "</div>";

            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }

    public void sendBookingStatusEmail(Booking booking, String reason) {
        try {
            String toEmail = booking.getUser().getEmail();
            String firstName = booking.getUser().getFirstName();
            String roomName = booking.getRoom().getName();
            String bookingDate = booking.getBookingDate().toString();
            String status = booking.getStatus();

            java.time.LocalTime start = booking.getStartTime();
            java.time.LocalTime end = start.plusHours(booking.getDurationHours());
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("h:mm a");
            String timeString = start.format(formatter) + " - " + end.format(formatter);

            double totalFee = booking.getRoom().getPricePerHour() * booking.getDurationHours();
            String totalFeeString = String.format("₱%,.2f", totalFee);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);

            boolean isConfirmed = "CONFIRMED".equalsIgnoreCase(status);
            String emoji = isConfirmed ? "✅" : "❌";
            String word = isConfirmed ? "confirmed" : "declined";
            String accentColor = isConfirmed ? "#10b981" : "#dc2626";

            helper.setSubject("BandSpace — Your booking has been " + word);

            String reasonBlock = "";
            if (!isConfirmed && reason != null && !reason.trim().isEmpty()) {
                reasonBlock = "<div style='background:#fff3cd;border-left:4px solid #f59e0b;padding:12px 16px;border-radius:6px;margin:16px 0;'>" +
                        "<strong>Reason:</strong> " + reason + "</div>";
            }

            String htmlContent =
                "<div style='font-family:Arial,sans-serif;max-width:600px;margin:0 auto;padding:20px;border:1px solid #eee;border-radius:10px;'>" +
                "<h2 style='color:" + accentColor + ";text-align:center;'>" + emoji + " Booking " +
                    word.substring(0, 1).toUpperCase() + word.substring(1) + "</h2>" +
                "<p>Hi " + firstName + ",</p>" +
                "<p>Your booking request has been <strong style='color:" + accentColor + ";'>" + word + "</strong> by the admin.</p>" +
                "<div style='background:#f9f9f9;border-radius:8px;padding:16px;margin:16px 0;'>" +
                "<table style='width:100%;border-collapse:collapse;'>" +
                "<tr><td style='padding:6px 0;color:#555;'>📍 Studio</td><td style='padding:6px 0;font-weight:bold;'>" + roomName + "</td></tr>" +
                "<tr><td style='padding:6px 0;color:#555;'>📅 Date</td><td style='padding:6px 0;font-weight:bold;'>" + bookingDate + "</td></tr>" +
                "<tr><td style='padding:6px 0;color:#555;'>⏰ Time</td><td style='padding:6px 0;font-weight:bold;'>" + timeString + "</td></tr>" +
                "<tr><td style='padding:6px 0;color:#555;'>💰 Total Amount</td><td style='padding:6px 0;font-weight:bold;color:#8b0000;'>" + totalFeeString + "</td></tr>" +
                "</table></div>" +
                reasonBlock +
                (isConfirmed
                    ? "<p>Your slot is confirmed! We look forward to seeing you at the studio. 🎸</p>"
                    : "<p>You are welcome to book a different time slot that works for you.</p>") +
                "<br><p>Rock on,<br>The BandSpace Team</p>" +
                "</div>";

            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            // Log but don't crash — booking status was already updated in DB
            System.err.println("Warning: Failed to send booking status email to " + booking.getUser().getEmail() + ": " + e.getMessage());
        }
    }
}
