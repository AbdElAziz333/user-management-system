package com.aziz.ums_backend.util;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmailMessageSender {
    private final JavaMailSender mailSender;

    public void sendEmailVerification(String to, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Verify Your Email | User Management System");
        message.setText(String.format("Your OTP code: %s\nIt will expire after 10 minutes.\nPlease don't share it with anyone.", otp));
        mailSender.send(message);
    }

    public void sendEmailVerified(String to, String firstName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Email Verified | User Management System");
        message.setText(String.format("Thanks %s for using our services! We hope you like it!", firstName));
        mailSender.send(message);
    }

    public void sendForgetPasswordVerification(String to, String firstName, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Password Reset | User Management System");
        message.setText(String.format("""
        Hi %s,
        We received a password reset request for your account.
        Click the link below to reset your password (valid for 10 minutes):
       \s
        %s

        If you didn't request this, you can ignore this email.
   \s""", firstName, resetLink));
        mailSender.send(message);
    }
}