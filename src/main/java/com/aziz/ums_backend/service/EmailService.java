package com.aziz.ums_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;

    public void sendEmailVerification(String to, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Verify Your Email | User Management System OTP");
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

    public void sendPasswordChangeVerification(String to) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Password Change Notification | UMS");
        message.setText(String.format("Verification tells you that you changed your password."));
        mailSender.send(message);
    }
}