
package com.klu.springmvc.controller;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klu.springmvc.model.Visit;
import com.klu.springmvc.service.JWTService;
import com.klu.springmvc.service.VisitService;

@RestController
@RequestMapping("/visits")
public class VisitController {

    private final VisitService visitService;
    private final JWTService jwtService;

    @Value("${service.internal-key}")
    private String internalKey;

    public VisitController(VisitService visitService,
                           JWTService jwtService) {
        this.visitService = visitService;
        this.jwtService = jwtService;
    }

    @PostMapping
    public ResponseEntity<?> addVisit(
            @RequestHeader("Token") String token,
            @RequestBody Visit visit) {

        try {
            Map<String, String> user = jwtService.validateJWT(token);

            if (!"CLIENT".equals(user.get("role"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only CLIENT can book visits");
            }

            visit.setClientUsername(user.get("username"));
            visit.setStatus("SCHEDULED");
            visit.setPurchaseStatus("NOT_INTERESTED");
            visit.setPurchaseAmount(null);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(visitService.addVisit(visit));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllVisits(
            @RequestHeader("Token") String token) {

        try {
            Map<String, String> user = jwtService.validateJWT(token);

            if (!"AGENT".equals(user.get("role"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only AGENT can view all visits");
            }

            return ResponseEntity.ok(visitService.getAllVisits());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getVisit(
            @RequestHeader("Token") String token,
            @PathVariable Long id) {

        try {
            Map<String, String> user = jwtService.validateJWT(token);

            Visit visit = visitService.getVisit(id);

            if (visit == null) {
                return ResponseEntity.notFound().build();
            }

            if ("CLIENT".equals(user.get("role")) &&
                    !user.get("username").equals(visit.getClientUsername())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            if (!"CLIENT".equals(user.get("role")) &&
                    !"AGENT".equals(user.get("role"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            return ResponseEntity.ok(visit);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @GetMapping("/client/{username}")
    public ResponseEntity<?> getByClient(
            @RequestHeader("Token") String token,
            @PathVariable String username) {

        try {
            Map<String, String> user = jwtService.validateJWT(token);

            if (!"AGENT".equals(user.get("role")) &&
                    !username.equals(user.get("username"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }

            return ResponseEntity.ok(
                    visitService.getVisitsByClient(username));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @GetMapping("/property/{propertyId}")
    public ResponseEntity<?> getByProperty(
            @RequestHeader("Token") String token,
            @PathVariable Long propertyId) {

        try {
            Map<String, String> user = jwtService.validateJWT(token);

            if (!"AGENT".equals(user.get("role"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only AGENT can view visits by property");
            }

            return ResponseEntity.ok(
                    visitService.getVisitsByProperty(propertyId));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateVisit(
            @RequestHeader("Token") String token,
            @PathVariable Long id,
            @RequestBody Visit visit) {

        try {
            Map<String, String> user = jwtService.validateJWT(token);

            if (!"AGENT".equals(user.get("role"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only AGENT can update visits");
            }

            Visit updated = visitService.updateVisit(id, visit);

            if (updated == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(updated);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteVisit(
            @RequestHeader("Token") String token,
            @PathVariable Long id) {

        try {
            Map<String, String> user = jwtService.validateJWT(token);

            if (!"AGENT".equals(user.get("role"))) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only AGENT can delete visits");
            }

            if (!visitService.deleteVisit(id)) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok("Visit deleted successfully");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @PutMapping("/{id}/purchase-interest")
    public ResponseEntity<?> expressInterest(
            @RequestHeader("Token") String token,
            @PathVariable Long id) {

        Map<String, String> user;

        try {
            user = jwtService.validateJWT(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }

        if (!"CLIENT".equals(user.get("role"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only CLIENT can express purchase interest");
        }

        Visit existing = visitService.getVisit(id);

        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        if (existing.getClientUsername() == null ||
                !existing.getClientUsername().equals(user.get("username"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("You can only express interest in your own visit");
        }

        try {
            return ResponseEntity.ok(
                    visitService.expressPurchaseInterest(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/purchase-approval")
    public ResponseEntity<?> approvePurchase(
            @RequestHeader("Token") String token,
            @PathVariable Long id,
            @RequestBody Map<String, BigDecimal> request) {

        Map<String, String> user;

        try {
            user = jwtService.validateJWT(token);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }

        if (!"AGENT".equals(user.get("role"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only AGENT can approve purchases");
        }

        if (request == null) {
            return ResponseEntity.badRequest().body("Request body required");
        }

        BigDecimal amount = request.get("purchaseAmount");

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest()
                    .body("Enter a valid purchase amount");
        }

        try {
            Visit updated = visitService.approvePurchase(id, amount);

            if (updated == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(updated);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{id}/payment-details")
    public ResponseEntity<?> getPaymentDetails(
            @RequestHeader(value = "X-Internal-Key", required = false) String key,
            @PathVariable Long id) {

        if (!validInternalKey(key)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Unauthorized service");
        }

        try {
            return ResponseEntity.ok(visitService.getPaymentDetails(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}/mark-paid")
    public ResponseEntity<?> markPaid(
            @RequestHeader(value = "X-Internal-Key", required = false) String key,
            @PathVariable Long id) {

        if (!validInternalKey(key)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Unauthorized service");
        }

        try {
            return ResponseEntity.ok(visitService.markPaid(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    private boolean validInternalKey(String key) {

        if (key == null || internalKey == null ||
                internalKey.isBlank()) {
            return false;
        }

        return MessageDigest.isEqual(
                key.getBytes(StandardCharsets.UTF_8),
                internalKey.getBytes(StandardCharsets.UTF_8));
    }
}
