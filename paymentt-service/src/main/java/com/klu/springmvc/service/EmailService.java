package com.klu.springmvc.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String sender;

    @Value("${app.admin-email}")
    private String adminEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPaymentConfirmation(
            String clientEmail,
            String username,
            Long visitId,
            String transactionId,
            String amount) {

        String subject = "PrimeHaven Payment Successful";

        String body =
                "Hello " + username + ",\n\n" +
                "Your PrimeHaven payment was successful.\n\n" +
                "Visit ID: " + visitId + "\n" +
                "Transaction ID: " + transactionId + "\n" +
                "Amount: Rs. " + amount + "\n\n" +
                "Thank you for using PrimeHaven.";

        sendEmail(clientEmail, subject, body);

        String adminBody =
                "A new payment has been completed.\n\n" +
                "Client: " + username + "\n" +
                "Client Email: " + clientEmail + "\n" +
                "Visit ID: " + visitId + "\n" +
                "Transaction ID: " + transactionId + "\n" +
                "Amount: Rs. " + amount;

        sendEmail(
                adminEmail,
                "PrimeHaven Payment Notification",
                adminBody
        );
    }

    private void sendEmail(String to, String subject, String body) {

        if (to == null || to.isBlank()) {
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(sender);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }
}
