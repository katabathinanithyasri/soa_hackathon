package com.klu.springmvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klu.springmvc.model.Property;
import com.klu.springmvc.repository.PropertyRepository;
import com.klu.springmvc.service.PropertyService;

@ExtendWith(MockitoExtension.class)
public class PropertyServiceTest {

    @Mock
    PropertyRepository repo;

    @InjectMocks
    PropertyService service;

    @Test
    void addProperty() {
        Property p = new Property();

        when(repo.save(p)).thenReturn(p);

        assertNotNull(service.addProperty(p));
    }

    @Test
    void getMissingProperty() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.getProperty(99L));
    }

    @Test
    void deleteProperty() {
        when(repo.existsById(1L)).thenReturn(true);

        assertTrue(service.deleteProperty(1L));

        verify(repo).deleteById(1L);
    }
}