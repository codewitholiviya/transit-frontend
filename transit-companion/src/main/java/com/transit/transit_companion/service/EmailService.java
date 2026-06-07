package com.transit.transit_companion.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendResetMail(String email, String token) {

        String resetLink =
                "http://localhost:5500/reset-password.html?token=" + token;

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("Next Stop - Password Reset");

        message.setText(
                "Hello,\n\n" +
                        "You requested a password reset for your Next Stop account.\n\n" +
                        "Click the link below to reset your password:\n\n" +
                        resetLink +
                        "\n\nIf you did not request this, please ignore this email."
        );

        mailSender.send(message);
    }
}