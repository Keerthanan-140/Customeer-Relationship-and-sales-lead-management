package com.crm.repository;

import com.crm.model.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    List<Company> findAllByOrderByCompanyIdDesc();
    Optional<Company> findByCompanyNameIgnoreCase(String companyName);
}