package com.application.stringapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@RequiredArgsConstructor
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    public void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true); // Set to true for HTML content
            
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }

    public void sendWelcomeEmail(String email, String name, String username) {
        String subject = "Welcome to Our Application!";
        
        String htmlBody = "<div style='font-family: Arial, sans-serif; padding: 20px; max-width: 600px; margin: 0 auto;'>" +
                "<h2 style='color: #4285f4;'>Welcome to Our Application!</h2>" +
                "<p>Dear <b>" + name + "</b>,</p>" +
                "<p>Thank you for registering with us. Your account has been successfully created.</p>" +
                "<div style='background-color: #f8f9fa; padding: 15px; border-radius: 5px; margin: 20px 0;'>" +
                "   <p><strong>Username:</strong> " + username + "</p>" +
                "   <p><strong>Email:</strong> " + email + "</p>" +
                "</div>" +
                "<p>With your new account, you can now:</p>" +
                "<ul>" +
                "   <li>Create and manage subscriptions</li>" +
                "   <li>Access exclusive content</li>" +
                "   <li>Customize your profile settings</li>" +
                "</ul>" +
                "<p>If you have any questions or need assistance, please don't hesitate to contact our support team.</p>" +
                "<p>Best regards,<br>The Application Team</p>" +
                "<hr style='border: 1px solid #eee; margin: 20px 0;'>" +
                "<p style='font-size: 12px; color: #777;'>This is an automated message. Please do not reply to this email.</p>" +
                "</div>";
        
        sendEmail(email, subject, htmlBody);
    }
}