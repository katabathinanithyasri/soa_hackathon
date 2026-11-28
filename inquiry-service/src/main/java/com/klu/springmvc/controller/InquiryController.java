package com.klu.springmvc.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klu.springmvc.model.Inquiry;
import com.klu.springmvc.service.InquiryService;
import com.klu.springmvc.service.JWTService;

@RestController
@RequestMapping("/inquiries")
public class InquiryController {

    private final InquiryService inquiryService;
    private final JWTService jwtService;

    public InquiryController(InquiryService inquiryService,
                             JWTService jwtService) {
        this.inquiryService = inquiryService;
        this.jwtService = jwtService;
    }

    @PostMapping
    public ResponseEntity<?> addInquiry(
            @RequestHeader("Token") String token,
            @RequestBody Inquiry inquiry) {

        try {
            jwtService.validateJWT(token);

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(inquiryService.addInquiry(inquiry));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllInquiries(
            @RequestHeader("Token") String token) {

        try {
            jwtService.validateJWT(token);

            return ResponseEntity.ok(
                    inquiryService.getAllInquiries());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getInquiry(
            @RequestHeader("Token") String token,
            @PathVariable Long id) {

        try {
            jwtService.validateJWT(token);

            Inquiry inquiry =
                    inquiryService.getInquiry(id);

            if (inquiry == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(inquiry);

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
            jwtService.validateJWT(token);

            return ResponseEntity.ok(
                    inquiryService.getByClient(username));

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
            jwtService.validateJWT(token);

            return ResponseEntity.ok(
                    inquiryService.getByProperty(propertyId));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateInquiry(
            @RequestHeader("Token") String token,
            @PathVariable Long id,
            @RequestBody Inquiry inquiry) {

        try {
            Map<String, String> user =
                    jwtService.validateJWT(token);

            if (!user.get("role").equals("AGENT")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only AGENT can update inquiries");
            }

            Inquiry updated =
                    inquiryService.updateInquiry(id, inquiry);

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
    public ResponseEntity<?> deleteInquiry(
            @RequestHeader("Token") String token,
            @PathVariable Long id) {

        try {
            Map<String, String> user =
                    jwtService.validateJWT(token);

            if (!user.get("role").equals("AGENT")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only AGENT can delete inquiries");
            }

            if (!inquiryService.deleteInquiry(id)) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(
                    "Inquiry deleted successfully");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }
}