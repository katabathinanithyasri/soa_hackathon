package com.klu.springmvc.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.springmvc.model.Visit;

public interface VisitRepository
        extends JpaRepository<Visit, Long> {

    List<Visit> findByClientUsername(String clientUsername);

    List<Visit> findByPropertyId(Long propertyId);
}