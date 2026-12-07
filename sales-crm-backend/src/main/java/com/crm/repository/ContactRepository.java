package com.crm.repository;

import com.crm.model.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContactRepository extends JpaRepository<Contact, Long> {
    List<Contact> findAllByOrderByContactIdDesc();
    boolean existsByCompany_CompanyId(Long companyId);
}