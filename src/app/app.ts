import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';

type NavTab = 'dashboard' | 'companies' | 'contacts' | 'leads' | 'activities' | 'opportunities';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api';

  activeTab: NavTab = 'dashboard';
  searchQuery = '';
  statusMessage = '';
  errorMessage = '';
  loading = false;

  companies: any[] = [];
  contacts: any[] = [];
  leads: any[] = [];
  activities: any[] = [];
  opportunities: any[] = [];

  companyForm = {
    companyName: '',
    industry: '',
    website: '',
    city: '',
    phone: '',
    status: 'Active'
  };

  contactForm = {
    companyId: null as number | null,
    firstName: '',
    lastName: '',
    designation: '',
    email: '',
    phone: ''
  };

  leadForm = {
    companyId: null as number | null,
    contactId: null as number | null,
    leadSource: 'Website',
    assignedTo: '',
    status: 'New',
    rating: 'Warm',
    notes: ''
  };

  activityForm = {
    leadId: null as number | null,
    activityType: 'Call',
    subject: '',
    dueDate: '',
    completedDate: '',
    outcome: '',
    notes: ''
  };

  opportunityForm = {
    leadId: null as number | null,
    opportunityName: '',
    estimatedValue: null as number | null,
    expectedCloseDate: '',
    stage: 'Prospecting',
    probability: 20
  };

  ngOnInit(): void {
    this.loadAllData();
  }

  setTab(tab: NavTab): void {
    this.activeTab = tab;
    this.searchQuery = '';
    this.clearAlerts();
  }

  openNewLead(): void {
    this.setTab('leads');
  }

  clearAlerts(): void {
    this.statusMessage = '';
    this.errorMessage = '';
  }

  loadAllData(): void {
    this.loading = true;
    this.http.get<any[]>(`${this.baseUrl}/companies`).subscribe({
      next: (data) => (this.companies = data || []),
      error: () => (this.errorMessage = 'Could not load companies from backend.')
    });

    this.http.get<any[]>(`${this.baseUrl}/contacts`).subscribe({
      next: (data) => (this.contacts = data || []),
      error: () => (this.errorMessage = 'Could not load contacts from backend.')
    });

    this.http.get<any[]>(`${this.baseUrl}/leads`).subscribe({
      next: (data) => (this.leads = data || []),
      error: () => (this.errorMessage = 'Could not load leads from backend.')
    });

    this.http.get<any[]>(`${this.baseUrl}/activities`).subscribe({
      next: (data) => (this.activities = data || []),
      error: () => (this.errorMessage = 'Could not load activities from backend.')
    });

    this.http.get<any[]>(`${this.baseUrl}/opportunities`).subscribe({
      next: (data) => {
        this.opportunities = data || [];
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Could not load opportunities from backend.';
        this.loading = false;
      }
    });
  }

  getLeadCountByStatus(status: string): number {
    return this.leads.filter((l) => (l.status || '').toLowerCase() === status.toLowerCase()).length;
  }

  get totalPipelineValue(): number {
    return this.opportunities.reduce((sum, opp) => sum + Number(opp.estimatedValue || 0), 0);
  }

  getStageValue(stage: string): number {
    return this.opportunities
      .filter((o) => (o.stage || '').toLowerCase() === stage.toLowerCase())
      .reduce((sum, o) => sum + Number(o.estimatedValue || 0), 0);
  }

  get filteredCompanies(): any[] {
    const q = this.searchQuery.trim().toLowerCase();
    if (!q) return this.companies;
    return this.companies.filter((c) =>
      `${c.companyName || ''} ${c.industry || ''} ${c.city || ''} ${c.status || ''}`.toLowerCase().includes(q)
    );
  }

  get filteredContacts(): any[] {
    const q = this.searchQuery.trim().toLowerCase();
    if (!q) return this.contacts;
    return this.contacts.filter((c) =>
      `${c.firstName || ''} ${c.lastName || ''} ${c.email || ''} ${c.company?.companyName || ''}`
        .toLowerCase()
        .includes(q)
    );
  }

  get filteredLeads(): any[] {
    const q = this.searchQuery.trim().toLowerCase();
    if (!q) return this.leads;
    return this.leads.filter((l) =>
      `${l.leadSource || ''} ${l.assignedTo || ''} ${l.status || ''} ${l.company?.companyName || ''}`
        .toLowerCase()
        .includes(q)
    );
  }

  get filteredActivities(): any[] {
    const q = this.searchQuery.trim().toLowerCase();
    if (!q) return this.activities;
    return this.activities.filter((a) =>
      `${a.activityType || ''} ${a.subject || ''} ${a.outcome || ''} ${a.lead?.company?.companyName || ''}`
        .toLowerCase()
        .includes(q)
    );
  }

  get filteredOpportunities(): any[] {
    const q = this.searchQuery.trim().toLowerCase();
    if (!q) return this.opportunities;
    return this.opportunities.filter((o) =>
      `${o.opportunityName || ''} ${o.stage || ''} ${o.lead?.company?.companyName || ''}`
        .toLowerCase()
        .includes(q)
    );
  }

  addCompany(): void {
    this.clearAlerts();
    if (!this.companyForm.companyName.trim() || !this.companyForm.industry.trim()) {
      this.errorMessage = 'Company name and industry are required.';
      return;
    }
    this.http.post(`${this.baseUrl}/companies`, this.companyForm).subscribe({
      next: () => {
        this.statusMessage = 'Company saved.';
        this.companyForm = { companyName: '', industry: '', website: '', city: '', phone: '', status: 'Active' };
        this.loadAllData();
      },
      error: (err) => (this.errorMessage = err?.error?.error || 'Failed to create company.')
    });
  }

  deleteCompany(id: number): void {
    this.clearAlerts();
    this.http.delete(`${this.baseUrl}/companies/${id}`).subscribe({
      next: () => {
        this.statusMessage = 'Company deleted.';
        this.loadAllData();
      },
      error: (err) => (this.errorMessage = err?.error?.error || 'Cannot delete company with linked records.')
    });
  }

  addContact(): void {
    this.clearAlerts();
    if (!this.contactForm.companyId || !this.contactForm.firstName.trim() || !this.contactForm.lastName.trim() || !this.contactForm.email.trim()) {
      this.errorMessage = 'Company, first name, last name, and email are required.';
      return;
    }
    const payload = {
      company: { companyId: Number(this.contactForm.companyId) },
      firstName: this.contactForm.firstName,
      lastName: this.contactForm.lastName,
      designation: this.contactForm.designation,
      email: this.contactForm.email,
      phone: this.contactForm.phone
    };
    this.http.post(`${this.baseUrl}/contacts`, payload).subscribe({
      next: () => {
        this.statusMessage = 'Contact saved.';
        this.contactForm = { companyId: null, firstName: '', lastName: '', designation: '', email: '', phone: '' };
        this.loadAllData();
      },
      error: (err) => (this.errorMessage = err?.error?.error || 'Failed to create contact.')
    });
  }

  deleteContact(id: number): void {
    this.clearAlerts();
    this.http.delete(`${this.baseUrl}/contacts/${id}`).subscribe({
      next: () => {
        this.statusMessage = 'Contact deleted.';
        this.loadAllData();
      },
      error: (err) => (this.errorMessage = err?.error?.error || 'Cannot delete contact linked to a lead.')
    });
  }

  addLead(): void {
    this.clearAlerts();
    if (!this.leadForm.companyId || !this.leadForm.leadSource.trim() || !this.leadForm.assignedTo.trim()) {
      this.errorMessage = 'Company, lead source, and assigned rep are required.';
      return;
    }
    const payload: any = {
      company: { companyId: Number(this.leadForm.companyId) },
      contact: this.leadForm.contactId ? { contactId: Number(this.leadForm.contactId) } : null,
      leadSource: this.leadForm.leadSource,
      assignedTo: this.leadForm.assignedTo,
      status: this.leadForm.status,
      rating: this.leadForm.rating,
      notes: this.leadForm.notes
    };
    this.http.post(`${this.baseUrl}/leads`, payload).subscribe({
      next: () => {
        this.statusMessage = 'Lead saved.';
        this.leadForm = {
          companyId: null,
          contactId: null,
          leadSource: 'Website',
          assignedTo: '',
          status: 'New',
          rating: 'Warm',
          notes: ''
        };
        this.loadAllData();
      },
      error: (err) => (this.errorMessage = err?.error?.error || 'Failed to create lead.')
    });
  }

  updateLeadStatus(lead: any, newStatus: string): void {
    this.clearAlerts();
    const payload = {
      ...lead,
      status: newStatus,
      company: { companyId: lead.company?.companyId },
      contact: lead.contact?.contactId ? { contactId: lead.contact.contactId } : null
    };
    this.http.put(`${this.baseUrl}/leads/${lead.leadId}`, payload).subscribe({
      next: () => {
        this.statusMessage = `Lead #${lead.leadId} updated to ${newStatus}.`;
        this.loadAllData();
      },
      error: (err) => (this.errorMessage = err?.error?.error || 'Failed to update lead.')
    });
  }

  deleteLead(id: number): void {
    this.clearAlerts();
    this.http.delete(`${this.baseUrl}/leads/${id}`).subscribe({
      next: () => {
        this.statusMessage = 'Lead deleted.';
        this.loadAllData();
      },
      error: (err) => (this.errorMessage = err?.error?.error || 'Cannot delete lead with activities or opportunities.')
    });
  }

  addActivity(): void {
    this.clearAlerts();
    if (!this.activityForm.leadId || !this.activityForm.subject.trim() || !this.activityForm.dueDate) {
      this.errorMessage = 'Lead, subject, and due date are required.';
      return;
    }
    const payload = {
      lead: { leadId: Number(this.activityForm.leadId) },
      activityType: this.activityForm.activityType,
      subject: this.activityForm.subject,
      dueDate: this.activityForm.dueDate,
      completedDate: this.activityForm.completedDate || null,
      outcome: this.activityForm.outcome,
      notes: this.activityForm.notes
    };
    this.http.post(`${this.baseUrl}/activities`, payload).subscribe({
      next: () => {
        this.statusMessage = 'Activity saved.';
        this.activityForm = {
          leadId: null,
          activityType: 'Call',
          subject: '',
          dueDate: '',
          completedDate: '',
          outcome: '',
          notes: ''
        };
        this.loadAllData();
      },
      error: (err) => (this.errorMessage = err?.error?.error || 'Failed to create activity.')
    });
  }

  markActivityCompleted(activity: any): void {
    this.clearAlerts();
    const today = new Date().toISOString().split('T')[0];
    const payload = {
      ...activity,
      lead: { leadId: activity.lead?.leadId },
      completedDate: today,
      outcome: activity.outcome || 'Completed'
    };
    this.http.put(`${this.baseUrl}/activities/${activity.activityId}`, payload).subscribe({
      next: () => {
        this.statusMessage = 'Activity marked completed.';
        this.loadAllData();
      },
      error: (err) => (this.errorMessage = err?.error?.error || 'Failed to update activity.')
    });
  }

  deleteActivity(id: number): void {
    this.clearAlerts();
    this.http.delete(`${this.baseUrl}/activities/${id}`).subscribe({
      next: () => {
        this.statusMessage = 'Activity deleted.';
        this.loadAllData();
      },
      error: () => (this.errorMessage = 'Failed to delete activity.')
    });
  }

  addOpportunity(): void {
    this.clearAlerts();
    if (!this.opportunityForm.leadId || !this.opportunityForm.opportunityName.trim() || !this.opportunityForm.estimatedValue || !this.opportunityForm.expectedCloseDate) {
      this.errorMessage = 'Lead, opportunity name, value, and close date are required.';
      return;
    }
    const payload = {
      lead: { leadId: Number(this.opportunityForm.leadId) },
      opportunityName: this.opportunityForm.opportunityName,
      estimatedValue: Number(this.opportunityForm.estimatedValue),
      expectedCloseDate: this.opportunityForm.expectedCloseDate,
      stage: this.opportunityForm.stage,
      probability: Number(this.opportunityForm.probability || 20)
    };
    this.http.post(`${this.baseUrl}/opportunities`, payload).subscribe({
      next: () => {
        this.statusMessage = 'Opportunity saved.';
        this.opportunityForm = {
          leadId: null,
          opportunityName: '',
          estimatedValue: null,
          expectedCloseDate: '',
          stage: 'Prospecting',
          probability: 20
        };
        this.loadAllData();
      },
      error: (err) => (this.errorMessage = err?.error?.error || 'Failed to create opportunity.')
    });
  }

  deleteOpportunity(id: number): void {
    this.clearAlerts();
    this.http.delete(`${this.baseUrl}/opportunities/${id}`).subscribe({
      next: () => {
        this.statusMessage = 'Opportunity deleted.';
        this.loadAllData();
      },
      error: () => (this.errorMessage = 'Failed to delete opportunity.')
    });
  }
}