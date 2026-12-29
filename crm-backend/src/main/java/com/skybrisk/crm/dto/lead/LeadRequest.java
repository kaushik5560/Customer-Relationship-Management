package com.skybrisk.crm.dto.lead;

import com.skybrisk.crm.model.LeadSource;
import com.skybrisk.crm.model.LeadStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class LeadRequest {

    @NotBlank(message = "Lead name is required")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Contact info is required")
    @Size(max = 200)
    private String contactInfo;

    @NotNull(message = "Lead source is required (REFERRAL, ADS, WEB)")
    private LeadSource source;

    private LeadStatus status;

    private Long assignedSalesRepId;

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
}
