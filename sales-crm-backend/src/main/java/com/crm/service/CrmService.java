package com.crm.service;

import com.crm.model.*;
import com.crm.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class CrmService {

    private final CompanyRepository companyRepository;
    private final ContactRepository contactRepository;
    private final LeadRepository leadRepository;
    private final ActivityRepository activityRepository;
    private final OpportunityRepository opportunityRepository;

    public CrmService(
            CompanyRepository companyRepository,
            ContactRepository contactRepository,
            LeadRepository leadRepository,
            ActivityRepository activityRepository,
            OpportunityRepository opportunityRepository) {
        this.companyRepository = companyRepository;
        this.contactRepository = contactRepository;
        this.leadRepository = leadRepository;
        this.activityRepository = activityRepository;
        this.opportunityRepository = opportunityRepository;
    }

    // --- Company ---
    public List<Company> getAllCompanies() {
        return companyRepository.findAllByOrderByCompanyIdDesc();
    }

    public Optional<Company> getCompanyById(Long id) {
        return companyRepository.findById(id);
    }

    public Company createCompany(Company company) {
        if (company.getStatus() == null || company.getStatus().isBlank()) {
            company.setStatus("Active");
        }
        return companyRepository.save(company);
    }

    public Optional<Company> updateCompany(Long id, Company updated) {
        return companyRepository.findById(id).map(existing -> {
            existing.setCompanyName(updated.getCompanyName());
            existing.setIndustry(updated.getIndustry());
            existing.setWebsite(updated.getWebsite());
            existing.setCity(updated.getCity());
            existing.setPhone(updated.getPhone());
            if (updated.getStatus() != null && !updated.getStatus().isBlank()) {
                existing.setStatus(updated.getStatus());
            }
            return companyRepository.save(existing);
        });
    }

    public String deleteCompany(Long id) {
        if (!companyRepository.existsById(id)) {
            return "NOT_FOUND";
        }
        if (contactRepository.existsByCompany_CompanyId(id) || leadRepository.existsByCompany_CompanyId(id)) {
            return "CONFLICT";
        }
        companyRepository.deleteById(id);
        return "DELETED";
    }

    // --- Contact ---
    public List<Contact> getAllContacts() {
        return contactRepository.findAllByOrderByContactIdDesc();
    }

    public Optional<Contact> getContactById(Long id) {
        return contactRepository.findById(id);
    }

    public Optional<Contact> createContact(Long companyId, Contact contact) {
        return companyRepository.findById(companyId).map(company -> {
            contact.setCompany(company);
            return contactRepository.save(contact);
        });
    }

    public Optional<Contact> updateContact(Long id, Long companyId, Contact updated) {
        return contactRepository.findById(id).flatMap(existing ->
            companyRepository.findById(companyId).map(company -> {
                existing.setCompany(company);
                existing.setFirstName(updated.getFirstName());
                existing.setLastName(updated.getLastName());
                existing.setDesignation(updated.getDesignation());
                existing.setEmail(updated.getEmail());
                existing.setPhone(updated.getPhone());
                return contactRepository.save(existing);
            })
        );
    }

    public String deleteContact(Long id) {
        if (!contactRepository.existsById(id)) {
            return "NOT_FOUND";
        }
        if (leadRepository.existsByContact_ContactId(id)) {
            return "CONFLICT";
        }
        contactRepository.deleteById(id);
        return "DELETED";
    }

    // --- Lead ---
    public List<Lead> getAllLeads() {
        return leadRepository.findAllByOrderByLeadIdDesc();
    }

    public Optional<Lead> getLeadById(Long id) {
        return leadRepository.findById(id);
    }

    public Optional<Lead> createLead(Long companyId, Long contactId, Lead lead) {
        Optional<Company> companyOpt = companyRepository.findById(companyId);
        if (companyOpt.isEmpty()) {
            return Optional.empty();
        }
        lead.setCompany(companyOpt.get());

        if (contactId != null) {
            Optional<Contact> contactOpt = contactRepository.findById(contactId);
            if (contactOpt.isEmpty()) {
                return Optional.empty();
            }
            lead.setContact(contactOpt.get());
        } else {
            lead.setContact(null);
        }

        if (lead.getCreatedDate() == null) {
            lead.setCreatedDate(LocalDate.now());
        }
        if (lead.getStatus() == null || lead.getStatus().isBlank()) {
            lead.setStatus("New");
        }
        if (lead.getRating() == null || lead.getRating().isBlank()) {
            lead.setRating("Warm");
        }
        return Optional.of(leadRepository.save(lead));
    }

    public Optional<Lead> updateLead(Long id, Long companyId, Long contactId, Lead updated) {
        Optional<Lead> leadOpt = leadRepository.findById(id);
        Optional<Company> companyOpt = companyRepository.findById(companyId);
        if (leadOpt.isEmpty() || companyOpt.isEmpty()) {
            return Optional.empty();
        }

        Lead existing = leadOpt.get();
        existing.setCompany(companyOpt.get());

        if (contactId != null) {
            Optional<Contact> contactOpt = contactRepository.findById(contactId);
            if (contactOpt.isEmpty()) {
                return Optional.empty();
            }
            existing.setContact(contactOpt.get());
        } else {
            existing.setContact(null);
        }

        existing.setLeadSource(updated.getLeadSource());
        existing.setAssignedTo(updated.getAssignedTo());
        if (updated.getStatus() != null && !updated.getStatus().isBlank()) {
            existing.setStatus(updated.getStatus());
        }
        if (updated.getRating() != null && !updated.getRating().isBlank()) {
            existing.setRating(updated.getRating());
        }
        existing.setNotes(updated.getNotes());
        return Optional.of(leadRepository.save(existing));
    }

    public String deleteLead(Long id) {
        if (!leadRepository.existsById(id)) {
            return "NOT_FOUND";
        }
        if (activityRepository.existsByLead_LeadId(id) || opportunityRepository.existsByLead_LeadId(id)) {
            return "CONFLICT";
        }
        leadRepository.deleteById(id);
        return "DELETED";
    }

    // --- Activity ---
    public List<Activity> getAllActivities() {
        return activityRepository.findAllByOrderByActivityIdDesc();
    }

    public Optional<Activity> getActivityById(Long id) {
        return activityRepository.findById(id);
    }

    public Optional<Activity> createActivity(Long leadId, Activity activity) {
        return leadRepository.findById(leadId).map(lead -> {
            activity.setLead(lead);
            return activityRepository.save(activity);
        });
    }

    public Optional<Activity> updateActivity(Long id, Long leadId, Activity updated) {
        Optional<Activity> actOpt = activityRepository.findById(id);
        Optional<Lead> leadOpt = leadRepository.findById(leadId);
        if (actOpt.isEmpty() || leadOpt.isEmpty()) {
            return Optional.empty();
        }
        Activity existing = actOpt.get();
        existing.setLead(leadOpt.get());
        existing.setActivityType(updated.getActivityType());
        existing.setSubject(updated.getSubject());
        existing.setDueDate(updated.getDueDate());
        existing.setCompletedDate(updated.getCompletedDate());
        existing.setOutcome(updated.getOutcome());
        existing.setNotes(updated.getNotes());
        return Optional.of(activityRepository.save(existing));
    }

    public boolean deleteActivity(Long id) {
        if (!activityRepository.existsById(id)) {
            return false;
        }
        activityRepository.deleteById(id);
        return true;
    }

    // --- Opportunity ---
    public List<Opportunity> getAllOpportunities() {
        return opportunityRepository.findAllByOrderByOpportunityIdDesc();
    }

    public Optional<Opportunity> getOpportunityById(Long id) {
        return opportunityRepository.findById(id);
    }

    public Optional<Opportunity> createOpportunity(Long leadId, Opportunity opportunity) {
        return leadRepository.findById(leadId).map(lead -> {
            opportunity.setLead(lead);
            if (opportunity.getStage() == null || opportunity.getStage().isBlank()) {
                opportunity.setStage("Prospecting");
            }
            if (opportunity.getProbability() == null) {
                opportunity.setProbability(20);
            }
            return opportunityRepository.save(opportunity);
        });
    }

    public Optional<Opportunity> updateOpportunity(Long id, Long leadId, Opportunity updated) {
        Optional<Opportunity> oppOpt = opportunityRepository.findById(id);
        Optional<Lead> leadOpt = leadRepository.findById(leadId);
        if (oppOpt.isEmpty() || leadOpt.isEmpty()) {
            return Optional.empty();
        }
        Opportunity existing = oppOpt.get();
        existing.setLead(leadOpt.get());
        existing.setOpportunityName(updated.getOpportunityName());
        existing.setEstimatedValue(updated.getEstimatedValue());
        existing.setExpectedCloseDate(updated.getExpectedCloseDate());
        if (updated.getStage() != null && !updated.getStage().isBlank()) {
            existing.setStage(updated.getStage());
        }
        if (updated.getProbability() != null) {
            existing.setProbability(updated.getProbability());
        }
        return Optional.of(opportunityRepository.save(existing));
    }

    public boolean deleteOpportunity(Long id) {
        if (!opportunityRepository.existsById(id)) {
            return false;
        }
        opportunityRepository.deleteById(id);
        return true;
    }
}