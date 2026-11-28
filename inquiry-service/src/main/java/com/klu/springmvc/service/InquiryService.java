package com.klu.springmvc.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.klu.springmvc.model.Inquiry;
import com.klu.springmvc.repository.InquiryRepository;

@Service
public class InquiryService {

    private final InquiryRepository inquiryRepository;

    public InquiryService(InquiryRepository inquiryRepository) {
        this.inquiryRepository = inquiryRepository;
    }

    public Inquiry addInquiry(Inquiry inquiry) {
        inquiry.setStatus("OPEN");
        return inquiryRepository.save(inquiry);
    }

    public List<Inquiry> getAllInquiries() {
        return inquiryRepository.findAll();
    }

    public Inquiry getInquiry(Long id) {
        return inquiryRepository.findById(id).orElse(null);
    }

    public List<Inquiry> getByClient(String username) {
        return inquiryRepository.findByClientUsername(username);
    }

    public List<Inquiry> getByProperty(Long propertyId) {
        return inquiryRepository.findByPropertyId(propertyId);
    }

    public Inquiry updateInquiry(Long id, Inquiry inquiry) {

        Inquiry existing =
                inquiryRepository.findById(id).orElse(null);

        if (existing == null) {
            return null;
        }

        existing.setPropertyId(inquiry.getPropertyId());
        existing.setClientUsername(inquiry.getClientUsername());
        existing.setMessage(inquiry.getMessage());
        existing.setStatus(inquiry.getStatus());

        return inquiryRepository.save(existing);
    }

    public boolean deleteInquiry(Long id) {

        if (!inquiryRepository.existsById(id)) {
            return false;
        }

        inquiryRepository.deleteById(id);
        return true;
    }
}