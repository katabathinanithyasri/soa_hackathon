package com.klu.springmvc.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klu.springmvc.model.Property;
import com.klu.springmvc.service.JWTService;
import com.klu.springmvc.service.PropertyService;

@RestController
@RequestMapping("/properties")
public class PropertyController {

    private final PropertyService propertyService;
    private final JWTService jwtService;

    public PropertyController(PropertyService propertyService,
                              JWTService jwtService) {
        this.propertyService = propertyService;
        this.jwtService = jwtService;
    }

    @PostMapping
    public ResponseEntity<?> addProperty(
            @RequestHeader("Token") String token,
            @RequestBody Property property) {

        try {
            Map<String, String> user = jwtService.validateJWT(token);

            if (!user.get("role").equals("AGENT")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only AGENT can add properties");
            }

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(propertyService.addProperty(property));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllProperties(
            @RequestHeader("Token") String token) {

        try {
            jwtService.validateJWT(token);

            List<Property> properties =
                    propertyService.getAllProperties();

            return ResponseEntity.ok(properties);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProperty(
            @RequestHeader("Token") String token,
            @PathVariable Long id) {

        try {
            jwtService.validateJWT(token);

            Property property = propertyService.getProperty(id);

            if (property == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(property);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProperty(
            @RequestHeader("Token") String token,
            @PathVariable Long id,
            @RequestBody Property property) {

        try {
            Map<String, String> user = jwtService.validateJWT(token);

            if (!user.get("role").equals("AGENT")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only AGENT can update properties");
            }

            Property updated =
                    propertyService.updateProperty(id, property);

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
    public ResponseEntity<?> deleteProperty(
            @RequestHeader("Token") String token,
            @PathVariable Long id) {

        try {
            Map<String, String> user = jwtService.validateJWT(token);

            if (!user.get("role").equals("AGENT")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body("Only AGENT can delete properties");
            }

            if (!propertyService.deleteProperty(id)) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok("Property deleted successfully");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid or expired token");
        }
    }
}