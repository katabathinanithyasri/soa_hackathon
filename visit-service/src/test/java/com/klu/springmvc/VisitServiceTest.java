package com.klu.springmvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klu.springmvc.model.Visit;
import com.klu.springmvc.repository.VisitRepository;
import com.klu.springmvc.service.VisitService;

@ExtendWith(MockitoExtension.class)
public class VisitServiceTest {

    @Mock
    VisitRepository repo;

    @InjectMocks
    VisitService service;

    @Test
    void addVisit() {
        Visit v = new Visit();

        when(repo.save(v)).thenReturn(v);

        assertNotNull(service.addVisit(v));
        assertEquals("SCHEDULED", v.getStatus());
    }

    @Test
    void getMissingVisit() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.getVisit(99L));
    }

    @Test
    void deleteVisit() {
        when(repo.existsById(1L)).thenReturn(true);

        assertTrue(service.deleteVisit(1L));

        verify(repo).deleteById(1L);
    }
}