package com.crm.repository;

import com.crm.model.Opportunity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OpportunityRepository extends JpaRepository<Opportunity, Long> {
    List<Opportunity> findAllByOrderByOpportunityIdDesc();
    boolean existsByLead_LeadId(Long leadId);
}