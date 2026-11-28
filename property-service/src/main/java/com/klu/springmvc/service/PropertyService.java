package com.klu.springmvc.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.klu.springmvc.model.Property;
import com.klu.springmvc.repository.PropertyRepository;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;

    public PropertyService(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    public Property addProperty(Property property) {
        return propertyRepository.save(property);
    }

    public List<Property> getAllProperties() {
        return propertyRepository.findAll();
    }

    public Property getProperty(Long id) {
        return propertyRepository.findById(id).orElse(null);
    }

    public Property updateProperty(Long id, Property property) {

        Property existing = propertyRepository.findById(id).orElse(null);

        if (existing == null) {
            return null;
        }

        existing.setTitle(property.getTitle());
        existing.setLocation(property.getLocation());
        existing.setPrice(property.getPrice());
        existing.setType(property.getType());
        existing.setStatus(property.getStatus());
        existing.setDescription(property.getDescription());
        existing.setAgentUsername(property.getAgentUsername());

        return propertyRepository.save(existing);
    }

    public boolean deleteProperty(Long id) {

        if (!propertyRepository.existsById(id)) {
            return false;
        }

        propertyRepository.deleteById(id);
        return true;
    }
}