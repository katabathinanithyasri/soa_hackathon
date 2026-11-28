
package com.klu.springmvc.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.klu.springmvc.model.Visit;
import com.klu.springmvc.repository.VisitRepository;

@Service
public class VisitService {

    private final VisitRepository visitRepository;

    public VisitService(VisitRepository visitRepository) {
        this.visitRepository = visitRepository;
    }

    public Visit addVisit(Visit visit) {
        visit.setStatus("SCHEDULED");
        visit.setPurchaseStatus("NOT_INTERESTED");
        visit.setPurchaseAmount(null);
        return visitRepository.save(visit);
    }

    public List<Visit> getAllVisits() {
        return visitRepository.findAll();
    }

    public Visit getVisit(Long id) {
        return visitRepository.findById(id).orElse(null);
    }

    public List<Visit> getVisitsByClient(String username) {
        return visitRepository.findByClientUsername(username);
    }

    public List<Visit> getVisitsByProperty(Long propertyId) {
        return visitRepository.findByPropertyId(propertyId);
    }

    public Visit updateVisit(Long id, Visit visit) {

        Visit existing = visitRepository.findById(id).orElse(null);

        if (existing == null) {
            return null;
        }

        existing.setPropertyId(visit.getPropertyId());
        existing.setVisitDate(visit.getVisitDate());
        existing.setVisitTime(visit.getVisitTime());
        existing.setStatus(visit.getStatus());

        return visitRepository.save(existing);
    }

    public boolean deleteVisit(Long id) {

        if (!visitRepository.existsById(id)) {
            return false;
        }

        visitRepository.deleteById(id);
        return true;
    }

    public Visit expressPurchaseInterest(Long id) {

        Visit visit = visitRepository.findById(id).orElse(null);

        if (visit == null) {
            return null;
        }

        if (!"CONFIRMED".equals(visit.getStatus())) {
            throw new RuntimeException("Visit must be confirmed first");
        }

        if (!"NOT_INTERESTED".equals(visit.getPurchaseStatus())) {
            throw new RuntimeException("Purchase interest already submitted");
        }

        visit.setPurchaseStatus("PENDING_APPROVAL");

        return visitRepository.save(visit);
    }

    public Visit approvePurchase(Long id, BigDecimal amount) {

        Visit visit = visitRepository.findById(id).orElse(null);

        if (visit == null) {
            return null;
        }

        if (!"PENDING_APPROVAL".equals(visit.getPurchaseStatus())) {
            throw new RuntimeException("No pending purchase request");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid purchase amount");
        }

        visit.setPurchaseAmount(amount);
        visit.setPurchaseStatus("APPROVED");

        return visitRepository.save(visit);
    }

    public Visit getPaymentDetails(Long id) {

        Visit visit = visitRepository.findById(id).orElse(null);

        if (visit == null) {
            throw new RuntimeException("Visit not found");
        }

        if (!"APPROVED".equals(visit.getPurchaseStatus())) {
            throw new RuntimeException("Purchase not approved");
        }

        if (visit.getPurchaseAmount() == null ||
                visit.getPurchaseAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Invalid approved purchase amount");
        }

        return visit;
    }

    public Visit markPaid(Long id) {

        Visit visit = visitRepository.findById(id).orElse(null);

        if (visit == null) {
            throw new RuntimeException("Visit not found");
        }

        if (!"APPROVED".equals(visit.getPurchaseStatus())) {
            throw new RuntimeException("Purchase not approved or already paid");
        }

        visit.setPurchaseStatus("PAID");

        return visitRepository.save(visit);
    }
}
