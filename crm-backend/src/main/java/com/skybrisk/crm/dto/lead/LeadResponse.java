package com.skybrisk.crm.dto.lead;

import com.skybrisk.crm.model.Lead;
import com.skybrisk.crm.model.LeadSource;
import com.skybrisk.crm.model.LeadStatus;
import java.time.LocalDateTime;

public class LeadResponse {
    private Long id;
    private String name;
    private String contactInfo;
    private LeadSource source;
    private LeadStatus status;
    private Long assignedSalesRepId;
    private String assignedSalesRepName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static LeadResponse from(Lead lead) {
        LeadResponse dto = new LeadResponse();
        dto.setId(lead.getId());
        dto.setName(lead.getName());
        dto.setContactInfo(lead.getContactInfo());
        dto.setSource(lead.getSource());
        dto.setStatus(lead.getStatus());
        if (lead.getAssignedSalesRep() != null) {
            dto.setAssignedSalesRepId(lead.getAssignedSalesRep().getId());
            dto.setAssignedSalesRepName(lead.getAssignedSalesRep().getFullName());
        }
        dto.setCreatedAt(lead.getCreatedAt());
        dto.setUpdatedAt(lead.getUpdatedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    public LeadSource getSource() { return source; }
    public void setSource(LeadSource source) { this.source = source; }
    public LeadStatus getStatus() { return status; }
    public void setStatus(LeadStatus status) { this.status = status; }
    public Long getAssignedSalesRepId() { return assignedSalesRepId; }
    public void setAssignedSalesRepId(Long assignedSalesRepId) { this.assignedSalesRepId = assignedSalesRepId; }
    public String getAssignedSalesRepName() { return assignedSalesRepName; }
    public void setAssignedSalesRepName(String assignedSalesRepName) { this.assignedSalesRepName = assignedSalesRepName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
