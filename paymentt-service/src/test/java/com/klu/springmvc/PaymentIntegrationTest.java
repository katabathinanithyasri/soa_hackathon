package com.klu.springmvc;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import com.klu.springmvc.model.Payment;
import com.klu.springmvc.repository.PaymentRepository;

@DataJpaTest
public class PaymentIntegrationTest {

    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    void paymentSaveAndRetrieveIntegrationTest() {

        Payment payment = new Payment();

        payment.setVisitId(501L);
        payment.setClientUsername("client1");
        payment.setClientEmail("client1@gmail.com");
        payment.setAmount(new BigDecimal("7500000"));
        payment.setTransactionId("PH-TEST-001");

        // Save payment
        Payment savedPayment = paymentRepository.save(payment);

        assertNotNull(savedPayment.getId());

        // Retrieve payment
        Payment retrievedPayment =
                paymentRepository.findById(savedPayment.getId()).orElse(null);

        assertNotNull(retrievedPayment);

        assertEquals(501L, retrievedPayment.getVisitId());
        assertEquals("client1", retrievedPayment.getClientUsername());
        assertEquals("client1@gmail.com", retrievedPayment.getClientEmail());
        assertEquals(new BigDecimal("7500000"), retrievedPayment.getAmount());
        assertEquals("PH-TEST-001", retrievedPayment.getTransactionId());
    }
}