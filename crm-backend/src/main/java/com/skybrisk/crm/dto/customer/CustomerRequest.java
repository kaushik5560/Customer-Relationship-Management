package com.skybrisk.crm.dto.customer;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CustomerRequest {

    @NotBlank(message = "Customer name is required")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Customer email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 160)
    private String email;

    @Size(max = 40)
    private String phone;

    @Size(max = 150)
    private String company;

    @Size(max = 300)
    private String address;

    private Long assignedSalesRepId;

    private String notes;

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
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
