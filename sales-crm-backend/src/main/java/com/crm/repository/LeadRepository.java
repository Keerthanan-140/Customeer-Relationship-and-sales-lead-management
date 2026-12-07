package com.crm.repository;

import com.crm.model.Lead;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {
    List<Lead> findAllByOrderByLeadIdDesc();
    boolean existsByCompany_CompanyId(Long companyId);
    boolean existsByContact_ContactId(Long contactId);
}