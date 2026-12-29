package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.dashboard.DashboardStatsResponse;
import com.skybrisk.crm.dto.task.TaskResponse;
import com.skybrisk.crm.model.LeadStatus;
import com.skybrisk.crm.model.SaleStatus;
import com.skybrisk.crm.model.TaskStatus;
import com.skybrisk.crm.model.User;
import com.skybrisk.crm.repository.CustomerRepository;
import com.skybrisk.crm.repository.LeadRepository;
import com.skybrisk.crm.repository.SaleRepository;
import com.skybrisk.crm.repository.TaskRepository;
import com.skybrisk.crm.security.SecurityUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final CustomerRepository customerRepository;
    private final LeadRepository leadRepository;
    private final TaskRepository taskRepository;
    private final SaleRepository saleRepository;
    private final SecurityUtils securityUtils;

    public DashboardService(
            CustomerRepository customerRepository,
            LeadRepository leadRepository,
            TaskRepository taskRepository,
            SaleRepository saleRepository,
            SecurityUtils securityUtils
    ) {
        this.customerRepository = customerRepository;
        this.leadRepository = leadRepository;
        this.taskRepository = taskRepository;
        this.saleRepository = saleRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public DashboardStatsResponse getStats() {
        User currentUser = securityUtils.getCurrentUser();
        boolean isAdmin = securityUtils.isAdmin(currentUser);
        Long repId = isAdmin ? null : currentUser.getId();

        DashboardStatsResponse stats = new DashboardStatsResponse();
        stats.setTotalCustomers(isAdmin ? customerRepository.count() : customerRepository.countByAssignedSalesRepId(repId));
        stats.setTotalLeads(isAdmin ? leadRepository.count() : leadRepository.countByAssignedSalesRepId(repId));
        stats.setTotalTasks(isAdmin ? taskRepository.count() : taskRepository.countByAssignedToId(repId));
        stats.setTotalSales(isAdmin ? saleRepository.count() : saleRepository.countByAssignedSalesRepId(repId));

        Map<String, Long> leadsByStatus = new LinkedHashMap<>();
        for (LeadStatus status : LeadStatus.values()) {
            long count = isAdmin
                    ? leadRepository.countByStatus(status)
                    : leadRepository.countByAssignedSalesRepIdAndStatus(repId, status);
            leadsByStatus.put(status.name(), count);
        }
        stats.setLeadsByStatus(leadsByStatus);

        Map<String, Long> tasksByStatus = new LinkedHashMap<>();
        for (TaskStatus status : TaskStatus.values()) {
            long count = isAdmin
                    ? taskRepository.countByStatus(status)
                    : taskRepository.countByAssignedToIdAndStatus(repId, status);
            tasksByStatus.put(status.name(), count);
        }
        stats.setTasksByStatus(tasksByStatus);

        Map<String, Long> salesByStatus = new LinkedHashMap<>();
        Map<String, BigDecimal> salesAmountByStatus = new LinkedHashMap<>();
        BigDecimal pipelineValue = BigDecimal.ZERO;
        BigDecimal wonRevenue = BigDecimal.ZERO;

        for (SaleStatus status : SaleStatus.values()) {
            long count = isAdmin
                    ? saleRepository.countByStatus(status)
                    : saleRepository.countByAssignedSalesRepIdAndStatus(repId, status);
            BigDecimal amount = saleRepository.sumAmountByRepAndStatus(repId, status);
            if (amount == null) {
                amount = BigDecimal.ZERO;
            }
            salesByStatus.put(status.name(), count);
            salesAmountByStatus.put(status.name(), amount);

            if (status == SaleStatus.CLOSED_WON) {
                wonRevenue = wonRevenue.add(amount);
            } else if (status == SaleStatus.PROPOSAL || status == SaleStatus.NEGOTIATION) {
                pipelineValue = pipelineValue.add(amount);
            }
        }
        stats.setSalesByStatus(salesByStatus);
        stats.setSalesAmountByStatus(salesAmountByStatus);
        stats.setTotalRevenueWon(wonRevenue);
        stats.setTotalPipelineValue(pipelineValue);

        // Upcoming or overdue tasks within next 7 days (for notifications)
        List<TaskResponse> upcoming = taskRepository
                .findUpcomingOrOverdueTasks(repId, LocalDate.now().plusDays(7))
                .stream()
                .limit(10)
                .map(TaskResponse::from)
                .toList();
        stats.setUpcomingTasks(upcoming);

        return stats;
    }
}
