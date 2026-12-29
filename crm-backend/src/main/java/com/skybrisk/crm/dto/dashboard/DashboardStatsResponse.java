package com.skybrisk.crm.dto.dashboard;

import com.skybrisk.crm.dto.task.TaskResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class DashboardStatsResponse {
    private long totalCustomers;
    private long totalLeads;
    private long totalTasks;
    private long totalSales;
    private BigDecimal totalRevenueWon;
    private BigDecimal totalPipelineValue;
    private Map<String, Long> leadsByStatus;
    private Map<String, Long> tasksByStatus;
    private Map<String, Long> salesByStatus;
    private Map<String, BigDecimal> salesAmountByStatus;
    private List<TaskResponse> upcomingTasks;

    public long getTotalCustomers() { return totalCustomers; }
    public void setTotalCustomers(long totalCustomers) { this.totalCustomers = totalCustomers; }
    public long getTotalLeads() { return totalLeads; }
    public void setTotalLeads(long totalLeads) { this.totalLeads = totalLeads; }
    public long getTotalTasks() { return totalTasks; }
    public void setTotalTasks(long totalTasks) { this.totalTasks = totalTasks; }
    public long getTotalSales() { return totalSales; }
    public void setTotalSales(long totalSales) { this.totalSales = totalSales; }
    public BigDecimal getTotalRevenueWon() { return totalRevenueWon; }
    public void setTotalRevenueWon(BigDecimal totalRevenueWon) { this.totalRevenueWon = totalRevenueWon; }
    public BigDecimal getTotalPipelineValue() { return totalPipelineValue; }
    public void setTotalPipelineValue(BigDecimal totalPipelineValue) { this.totalPipelineValue = totalPipelineValue; }
    public Map<String, Long> getLeadsByStatus() { return leadsByStatus; }
    public void setLeadsByStatus(Map<String, Long> leadsByStatus) { this.leadsByStatus = leadsByStatus; }
    public Map<String, Long> getTasksByStatus() { return tasksByStatus; }
    public void setTasksByStatus(Map<String, Long> tasksByStatus) { this.tasksByStatus = tasksByStatus; }
    public Map<String, Long> getSalesByStatus() { return salesByStatus; }
    public void setSalesByStatus(Map<String, Long> salesByStatus) { this.salesByStatus = salesByStatus; }
    public Map<String, BigDecimal> getSalesAmountByStatus() { return salesAmountByStatus; }
    public void setSalesAmountByStatus(Map<String, BigDecimal> salesAmountByStatus) { this.salesAmountByStatus = salesAmountByStatus; }
    public List<TaskResponse> getUpcomingTasks() { return upcomingTasks; }
    public void setUpcomingTasks(List<TaskResponse> upcomingTasks) { this.upcomingTasks = upcomingTasks; }
}
