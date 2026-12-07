package com.crm.controller;

import com.crm.model.*;
import com.crm.service.CrmService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {
    "http://localhost:4200",
    "http://localhost:64881",
    "http://localhost:57923"
})
public class CrmController {

    private final CrmService crmService;

    public CrmController(CrmService crmService) {
        this.crmService = crmService;
    }

    @GetMapping("/")
    public String home() {
        return "Sales CRM Backend is running on port 8080";
    }

    @GetMapping("/companies")
    public List<Company> getAllCompanies() {
        return crmService.getAllCompanies();
    }

    @GetMapping("/companies/{id}")
    public ResponseEntity<Company> getCompanyById(@PathVariable Long id) {
        return crmService.getCompanyById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/companies")
    public ResponseEntity<?> createCompany(@RequestBody Company company) {
        if (company.getCompanyName() == null || company.getCompanyName().isBlank() ||
            company.getIndustry() == null || company.getIndustry().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "companyName and industry are required"));
        }
        Company saved = crmService.createCompany(company);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/companies/quick")
    public ResponseEntity<?> createCompanyFromParams(
            @RequestParam String companyName,
            @RequestParam String industry,
            @RequestParam(required = false) String website,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String phone,
            @RequestParam(defaultValue = "Active") String status) {
        if (companyName.isBlank() || industry.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "companyName and industry are required"));
        }
        Company company = new Company();
        company.setCompanyName(companyName);
        company.setIndustry(industry);
        company.setWebsite(website);
        company.setCity(city);
        company.setPhone(phone);
        company.setStatus(status);
        return ResponseEntity.status(HttpStatus.CREATED).body(crmService.createCompany(company));
    }

    @PutMapping("/companies/{id}")
    public ResponseEntity<?> updateCompany(@PathVariable Long id, @RequestBody Company company) {
        if (company.getCompanyName() == null || company.getCompanyName().isBlank() ||
            company.getIndustry() == null || company.getIndustry().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "companyName and industry are required"));
        }
        return crmService.updateCompany(id, company)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/companies/{id}")
    public ResponseEntity<?> deleteCompany(@PathVariable Long id) {
        String result = crmService.deleteCompany(id);
        return switch (result) {
            case "DELETED" -> ResponseEntity.noContent().build();
            case "CONFLICT" -> ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Cannot delete company with linked contacts or leads"));
            default -> ResponseEntity.notFound().build();
        };
    }

    // ==================== CONTACTS ====================
    @GetMapping("/contacts")
    public List<Contact> getAllContacts() {
        return crmService.getAllContacts();
    }

    @GetMapping("/contacts/{id}")
    public ResponseEntity<Contact> getContactById(@PathVariable Long id) {
        return crmService.getContactById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/contacts")
    public ResponseEntity<?> createContact(@RequestBody Contact contact) {
        Long companyId = contact.getCompany() != null ? contact.getCompany().getCompanyId() : null;
        if (companyId == null ||
            contact.getFirstName() == null || contact.getFirstName().isBlank() ||
            contact.getLastName() == null || contact.getLastName().isBlank() ||
            contact.getEmail() == null || contact.getEmail().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "company.companyId, firstName, lastName, and email are required"));
        }
        return crmService.createContact(companyId, contact)
                .<ResponseEntity<?>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElse(ResponseEntity.badRequest().body(Map.of("error", "Invalid companyId")));
    }

    @PostMapping("/companies/{companyId}/contacts")
    public ResponseEntity<?> createContactUnderCompany(
            @PathVariable Long companyId,
            @RequestBody Contact contact) {
        if (contact.getFirstName() == null || contact.getFirstName().isBlank() ||
            contact.getLastName() == null || contact.getLastName().isBlank() ||
            contact.getEmail() == null || contact.getEmail().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "firstName, lastName, and email are required"));
        }
        return crmService.createContact(companyId, contact)
                .<ResponseEntity<?>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElse(ResponseEntity.badRequest().body(Map.of("error", "Invalid companyId")));
    }

    @PutMapping("/contacts/{id}")
    public ResponseEntity<?> updateContact(@PathVariable Long id, @RequestBody Contact contact) {
        Long companyId = contact.getCompany() != null ? contact.getCompany().getCompanyId() : null;
        if (companyId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "company.companyId is required"));
        }
        return crmService.updateContact(id, companyId, contact)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/contacts/{id}")
    public ResponseEntity<?> deleteContact(@PathVariable Long id) {
        String result = crmService.deleteContact(id);
        return switch (result) {
            case "DELETED" -> ResponseEntity.noContent().build();
            case "CONFLICT" -> ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Cannot delete contact linked to existing leads"));
            default -> ResponseEntity.notFound().build();
        };
    }

    // ==================== LEADS ====================
    @GetMapping("/leads")
    public List<Lead> getAllLeads() {
        return crmService.getAllLeads();
    }

    @GetMapping("/leads/{id}")
    public ResponseEntity<Lead> getLeadById(@PathVariable Long id) {
        return crmService.getLeadById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/leads")
    public ResponseEntity<?> createLead(@RequestBody Lead lead) {
        Long companyId = lead.getCompany() != null ? lead.getCompany().getCompanyId() : null;
        Long contactId = lead.getContact() != null ? lead.getContact().getContactId() : null;

        if (companyId == null ||
            lead.getLeadSource() == null || lead.getLeadSource().isBlank() ||
            lead.getAssignedTo() == null || lead.getAssignedTo().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "company.companyId, leadSource, and assignedTo are required"));
        }

        return crmService.createLead(companyId, contactId, lead)
                .<ResponseEntity<?>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElse(ResponseEntity.badRequest().body(Map.of("error", "Invalid companyId or contactId")));
    }

    @PostMapping("/companies/{companyId}/leads")
    public ResponseEntity<?> createLeadUnderCompany(
            @PathVariable Long companyId,
            @RequestParam(required = false) Long contactId,
            @RequestBody Lead lead) {
        if (lead.getLeadSource() == null || lead.getLeadSource().isBlank() ||
            lead.getAssignedTo() == null || lead.getAssignedTo().isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "leadSource and assignedTo are required"));
        }
        return crmService.createLead(companyId, contactId, lead)
                .<ResponseEntity<?>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElse(ResponseEntity.badRequest().body(Map.of("error", "Invalid companyId or contactId")));
    }

    @PutMapping("/leads/{id}")
    public ResponseEntity<?> updateLead(@PathVariable Long id, @RequestBody Lead lead) {
        Long companyId = lead.getCompany() != null ? lead.getCompany().getCompanyId() : null;
        Long contactId = lead.getContact() != null ? lead.getContact().getContactId() : null;

        if (companyId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "company.companyId is required"));
        }

        return crmService.updateLead(id, companyId, contactId, lead)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/leads/{id}")
    public ResponseEntity<?> deleteLead(@PathVariable Long id) {
        String result = crmService.deleteLead(id);
        return switch (result) {
            case "DELETED" -> ResponseEntity.noContent().build();
            case "CONFLICT" -> ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Cannot delete lead with linked activities or opportunities"));
            default -> ResponseEntity.notFound().build();
        };
    }

    // ==================== ACTIVITIES ====================
    @GetMapping("/activities")
    public List<Activity> getAllActivities() {
        return crmService.getAllActivities();
    }

    @GetMapping("/activities/{id}")
    public ResponseEntity<Activity> getActivityById(@PathVariable Long id) {
        return crmService.getActivityById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/activities")
    public ResponseEntity<?> createActivity(@RequestBody Activity activity) {
        Long leadId = activity.getLead() != null ? activity.getLead().getLeadId() : null;
        if (leadId == null ||
            activity.getActivityType() == null || activity.getActivityType().isBlank() ||
            activity.getSubject() == null || activity.getSubject().isBlank() ||
            activity.getDueDate() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "lead.leadId, activityType, subject, and dueDate are required"));
        }
        return crmService.createActivity(leadId, activity)
                .<ResponseEntity<?>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElse(ResponseEntity.badRequest().body(Map.of("error", "Invalid leadId")));
    }

    @PostMapping("/leads/{leadId}/activities")
    public ResponseEntity<?> createActivityUnderLead(
            @PathVariable Long leadId,
            @RequestBody Activity activity) {
        if (activity.getActivityType() == null || activity.getActivityType().isBlank() ||
            activity.getSubject() == null || activity.getSubject().isBlank() ||
            activity.getDueDate() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "activityType, subject, and dueDate are required"));
        }
        return crmService.createActivity(leadId, activity)
                .<ResponseEntity<?>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElse(ResponseEntity.badRequest().body(Map.of("error", "Invalid leadId")));
    }

    @PutMapping("/activities/{id}")
    public ResponseEntity<?> updateActivity(@PathVariable Long id, @RequestBody Activity activity) {
        Long leadId = activity.getLead() != null ? activity.getLead().getLeadId() : null;
        if (leadId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "lead.leadId is required"));
        }
        return crmService.updateActivity(id, leadId, activity)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/activities/{id}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long id) {
        return crmService.deleteActivity(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    // ==================== OPPORTUNITIES ====================
    @GetMapping("/opportunities")
    public List<Opportunity> getAllOpportunities() {
        return crmService.getAllOpportunities();
    }

    @GetMapping("/opportunities/{id}")
    public ResponseEntity<Opportunity> getOpportunityById(@PathVariable Long id) {
        return crmService.getOpportunityById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/opportunities")
    public ResponseEntity<?> createOpportunity(@RequestBody Opportunity opportunity) {
        Long leadId = opportunity.getLead() != null ? opportunity.getLead().getLeadId() : null;
        if (leadId == null ||
            opportunity.getOpportunityName() == null || opportunity.getOpportunityName().isBlank() ||
            opportunity.getEstimatedValue() == null ||
            opportunity.getExpectedCloseDate() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "lead.leadId, opportunityName, estimatedValue, and expectedCloseDate are required"));
        }
        return crmService.createOpportunity(leadId, opportunity)
                .<ResponseEntity<?>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElse(ResponseEntity.badRequest().body(Map.of("error", "Invalid leadId")));
    }

    @PostMapping("/leads/{leadId}/opportunities")
    public ResponseEntity<?> createOpportunityUnderLead(
            @PathVariable Long leadId,
            @RequestBody Opportunity opportunity) {
        if (opportunity.getOpportunityName() == null || opportunity.getOpportunityName().isBlank() ||
            opportunity.getEstimatedValue() == null ||
            opportunity.getExpectedCloseDate() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "opportunityName, estimatedValue, and expectedCloseDate are required"));
        }
        return crmService.createOpportunity(leadId, opportunity)
                .<ResponseEntity<?>>map(saved -> ResponseEntity.status(HttpStatus.CREATED).body(saved))
                .orElse(ResponseEntity.badRequest().body(Map.of("error", "Invalid leadId")));
    }

    @PutMapping("/opportunities/{id}")
    public ResponseEntity<?> updateOpportunity(@PathVariable Long id, @RequestBody Opportunity opportunity) {
        Long leadId = opportunity.getLead() != null ? opportunity.getLead().getLeadId() : null;
        if (leadId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "lead.leadId is required"));
        }
        return crmService.updateOpportunity(id, leadId, opportunity)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/opportunities/{id}")
    public ResponseEntity<Void> deleteOpportunity(@PathVariable Long id) {
        return crmService.deleteOpportunity(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}