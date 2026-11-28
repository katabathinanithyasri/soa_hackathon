package com.klu.springmvc.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.klu.springmvc.model.Property;

public interface PropertyRepository
        extends JpaRepository<Property, Long> {

}