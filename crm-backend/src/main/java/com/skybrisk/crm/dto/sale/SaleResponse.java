package com.skybrisk.crm.dto.sale;

import com.skybrisk.crm.model.Sale;
import com.skybrisk.crm.model.SaleStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class SaleResponse {
    private Long id;
    private Long customerId;
    private String customerName;
    private String customerCompany;
    private BigDecimal amount;
    private SaleStatus status;
    private LocalDate date;
    private Long assignedSalesRepId;
    private String assignedSalesRepName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static SaleResponse from(Sale sale) {
        SaleResponse dto = new SaleResponse();
        dto.setId(sale.getId());
        if (sale.getCustomer() != null) {
            dto.setCustomerId(sale.getCustomer().getId());
            dto.setCustomerName(sale.getCustomer().getName());
            dto.setCustomerCompany(sale.getCustomer().getCompany());
        }
        dto.setAmount(sale.getAmount());
        dto.setStatus(sale.getStatus());
        dto.setDate(sale.getDate());
        if (sale.getAssignedSalesRep() != null) {
            dto.setAssignedSalesRepId(sale.getAssignedSalesRep().getId());
            dto.setAssignedSalesRepName(sale.getAssignedSalesRep().getFullName());
        }
        dto.setCreatedAt(sale.getCreatedAt());
        dto.setUpdatedAt(sale.getUpdatedAt());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerCompany() { return customerCompany; }
    public void setCustomerCompany(String customerCompany) { this.customerCompany = customerCompany; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public SaleStatus getStatus() { return status; }
    public void setStatus(SaleStatus status) { this.status = status; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public Long getAssignedSalesRepId() { return assignedSalesRepId; }
    public void setAssignedSalesRepId(Long assignedSalesRepId) { this.assignedSalesRepId = assignedSalesRepId; }
    public String getAssignedSalesRepName() { return assignedSalesRepName; }
    public void setAssignedSalesRepName(String assignedSalesRepName) { this.assignedSalesRepName = assignedSalesRepName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
