package com.klu.springmvc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.springmvc.model.Inquiry;

public interface InquiryRepository
        extends JpaRepository<Inquiry, Long> {

    List<Inquiry> findByClientUsername(String clientUsername);

    List<Inquiry> findByPropertyId(Long propertyId);
}