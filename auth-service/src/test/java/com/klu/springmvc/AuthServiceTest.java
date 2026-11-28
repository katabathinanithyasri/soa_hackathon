package com.klu.springmvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.klu.springmvc.model.User;
import com.klu.springmvc.repository.UserRepository;
import com.klu.springmvc.service.AuthService;
import com.klu.springmvc.service.JWTService;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    UserRepository repo;

    @Mock
    PasswordEncoder encoder;

    @Mock
    JWTService jwt;

    @InjectMocks
    AuthService service;

    @Test
    void registerUser() {
        User u = new User();
        u.setUsername("test");
        u.setPassword("123");

        when(repo.findByUsername("test")).thenReturn(Optional.empty());
        when(encoder.encode("123")).thenReturn("encoded");

        assertEquals("User registered successfully", service.register(u));
        verify(repo).save(u);
    }

    @Test
    void duplicateUser() {
        User u = new User();
        u.setUsername("test");

        when(repo.findByUsername("test")).thenReturn(Optional.of(u));

        assertEquals("Username already exists", service.register(u));
    }
}