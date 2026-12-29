package com.skybrisk.crm.dto.customer;

import com.skybrisk.crm.model.Customer;
import java.time.LocalDateTime;

public class CustomerResponse {
    private Long id;
    private String name;
    private String email;
    private String phone;
    private String company;
    private String address;
    private Long assignedSalesRepId;
    private String assignedSalesRepName;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static CustomerResponse from(Customer customer) {
        CustomerResponse dto = new CustomerResponse();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(customer.getEmail());
        dto.setPhone(customer.getPhone());
        dto.setCompany(customer.getCompany());
        dto.setAddress(customer.getAddress());
        if (customer.getAssignedSalesRep() != null) {
            dto.setAssignedSalesRepId(customer.getAssignedSalesRep().getId());
            dto.setAssignedSalesRepName(customer.getAssignedSalesRep().getFullName());
        }
        dto.setNotes(customer.getNotes());
        dto.setCreatedAt(customer.getCreatedAt());
        dto.setUpdatedAt(customer.getUpdatedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public Long getAssignedSalesRepId() { return assignedSalesRepId; }
    public void setAssignedSalesRepId(Long assignedSalesRepId) { this.assignedSalesRepId = assignedSalesRepId; }
    public String getAssignedSalesRepName() { return assignedSalesRepName; }
    public void setAssignedSalesRepName(String assignedSalesRepName) { this.assignedSalesRepName = assignedSalesRepName; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
