package com.klu.springmvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klu.springmvc.model.Inquiry;
import com.klu.springmvc.repository.InquiryRepository;
import com.klu.springmvc.service.InquiryService;

@ExtendWith(MockitoExtension.class)
public class InquiryServiceTest {

    @Mock
    InquiryRepository repo;

    @InjectMocks
    InquiryService service;

    @Test
    void addInquiry() {
        Inquiry i = new Inquiry();

        when(repo.save(i)).thenReturn(i);

        assertNotNull(service.addInquiry(i));
        assertEquals("OPEN", i.getStatus());
    }

    @Test
    void getMissingInquiry() {
        when(repo.findById(99L)).thenReturn(Optional.empty());

        assertNull(service.getInquiry(99L));
    }

    @Test
    void deleteInquiry() {
        when(repo.existsById(1L)).thenReturn(true);

        assertTrue(service.deleteInquiry(1L));

        verify(repo).deleteById(1L);
    }
}