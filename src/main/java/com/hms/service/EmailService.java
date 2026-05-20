package com.hms.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public void sendRegistrationEmail(String toEmail, String name) {
        logger.info("[EMAIL LOG] Registration email to: {} for {}", toEmail, name);
        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(toEmail);
                message.setSubject("Welcome to HMS");
                message.setText("Dear " + name + ",\n\nYour registration with our Hospital Management System was successful.\n\nThank you!");
                mailSender.send(message);
            } catch (Exception e) {
                logger.error("Failed to send registration email to {}: {}", toEmail, e.getMessage());
            }
        }
    }

    public void sendAppointmentConfirmation(String toEmail, String name, String date, String time) {
        logger.info("[EMAIL LOG] Appointment confirmation email to: {} for {} at {} {}", toEmail, name, date, time);
        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(toEmail);
                message.setSubject("Appointment Confirmed");
                message.setText("Dear " + name + ",\n\nYour appointment has been confirmed for " + date + " at " + time + ".\n\nThank you!");
                mailSender.send(message);
            } catch (Exception e) {
                logger.error("Failed to send appointment confirmation email to {}: {}", toEmail, e.getMessage());
            }
        }
    }

    public void sendAppointmentStatusUpdate(String toEmail, String name, String status) {
        logger.info("[EMAIL LOG] Appointment status update email to: {} for {} - Status: {}", toEmail, name, status);
        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(toEmail);
                message.setSubject("Appointment Status Update");
                message.setText("Dear " + name + ",\n\nYour appointment status has been updated to: " + status + ".\n\nThank you!");
                mailSender.send(message);
            } catch (Exception e) {
                logger.error("Failed to send appointment status update email to {}: {}", toEmail, e.getMessage());
            }
        }
    }
}
