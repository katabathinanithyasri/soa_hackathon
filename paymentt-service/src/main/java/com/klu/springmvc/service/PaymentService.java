package com.klu.springmvc.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.klu.springmvc.model.Payment;
import com.klu.springmvc.model.PaymentStatus;
import com.klu.springmvc.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final EmailService emailService;
    private final WebClient webClient;

    @Value("${service.internal-key}")
    private String internalKey;

    public PaymentService(
            PaymentRepository paymentRepository,
            EmailService emailService) {

        this.paymentRepository = paymentRepository;
        this.emailService = emailService;

        this.webClient = WebClient.builder().build();
    }

    public Payment makePayment(Long visitId, String username) {

        Payment existing = paymentRepository.findByVisitId(visitId)
                .orElse(null);

        if (existing != null) {

            if (!username.equals(existing.getClientUsername())) {
                throw new RuntimeException("Access denied");
            }

            if (existing.getPaymentStatus() == PaymentStatus.SUCCESS) {
                return existing;
            }

            markVisitPaid(visitId);

            existing.setPaymentStatus(PaymentStatus.SUCCESS);
            existing.setPaymentDate(LocalDateTime.now());

            Payment completed = paymentRepository.save(existing);

            sendEmail(completed);

            return completed;
        }

        // Get approved purchase details from Visit Service
        Map visit = webClient.get()
                .uri(
                    "http://localhost:8083/visits/{id}/payment-details",
                    visitId
                )
                .header("X-Internal-Key", internalKey)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (visit == null) {
            throw new RuntimeException("Visit not found");
        }

        // Verify client ownership
        String owner = String.valueOf(visit.get("clientUsername"));

        if (!username.equals(owner)) {
            throw new RuntimeException(
                    "This visit does not belong to you"
            );
        }

        // Verify purchase approval
        if (!"APPROVED".equals(
                String.valueOf(visit.get("purchaseStatus")))) {

            throw new RuntimeException("Purchase is not approved");
        }

        // Get amount approved by agent
        BigDecimal amount = new BigDecimal(
                String.valueOf(visit.get("purchaseAmount"))
        );

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid payment amount");
        }

        // Get client email from Auth Service
        Map user = webClient.get()
                .uri(
                    "http://localhost:8081/auth/internal/users/{username}",
                    username
                )
                .header("X-Internal-Key", internalKey)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (user == null || user.get("email") == null) {
            throw new RuntimeException("Client email not found");
        }

        // Create payment record
        Payment payment = new Payment();

        payment.setVisitId(visitId);
        payment.setClientUsername(username);
        payment.setClientEmail(String.valueOf(user.get("email")));
        payment.setAmount(amount);
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setTransactionId("PH-" + UUID.randomUUID());
        payment.setPaymentDate(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        // Mark visit as paid in Visit Service
        markVisitPaid(visitId);

        // Update payment status
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setPaymentDate(LocalDateTime.now());

        Payment completed = paymentRepository.save(payment);

        // Send confirmation emails
        sendEmail(completed);

        return completed;
    }

    private void markVisitPaid(Long visitId) {

        webClient.put()
                .uri(
                    "http://localhost:8083/visits/{id}/mark-paid",
                    visitId
                )
                .header("X-Internal-Key", internalKey)
                .retrieve()
                .toBodilessEntity()
                .block();
    }

    private void sendEmail(Payment payment) {

        try {
            emailService.sendPaymentConfirmation(
                    payment.getClientEmail(),
                    payment.getClientUsername(),
                    payment.getVisitId(),
                    payment.getTransactionId(),
                    payment.getAmount().toPlainString()
            );

        } catch (Exception e) {
            System.err.println("Email error: " + e.getMessage());
        }
    }

    public Payment getPayment(
            Long id,
            String username,
            String role) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        if (!"AGENT".equals(role) &&
                !payment.getClientUsername().equals(username)) {

            throw new RuntimeException("Access denied");
        }

        return payment;
    }
}
