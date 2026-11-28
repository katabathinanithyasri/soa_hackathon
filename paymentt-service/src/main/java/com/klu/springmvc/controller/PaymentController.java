package com.klu.springmvc.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klu.springmvc.model.Payment;
import com.klu.springmvc.service.JWTService;
import com.klu.springmvc.service.PaymentService;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final JWTService jwtService;

    public PaymentController(
            PaymentService paymentService,
            JWTService jwtService) {

        this.paymentService = paymentService;
        this.jwtService = jwtService;
    }

    @PostMapping("/demo")
    public ResponseEntity<?> makePayment(
            @RequestHeader("Token") String token,
            @RequestBody Map<String, Long> request) {

        try {

            Map<String, String> user =
                    jwtService.validateJWT(token);

            if (!"CLIENT".equals(user.get("role"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only clients can make payments");
            }

            Long visitId = request.get("visitId");

            if (visitId == null) {
                return ResponseEntity.badRequest()
                        .body("Visit ID is required");
            }

            Payment payment = paymentService.makePayment(
                    visitId,
                    user.get("username")
            );

            return ResponseEntity.ok(payment);

        } catch (Exception e) {

            return ResponseEntity.badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPayment(
            @RequestHeader("Token") String token,
            @PathVariable Long id) {

        try {

            Map<String, String> user =
                    jwtService.validateJWT(token);

            Payment payment = paymentService.getPayment(
                    id,
                    user.get("username"),
                    user.get("role")
            );

            return ResponseEntity.ok(payment);

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(e.getMessage());
        }
    }
}
