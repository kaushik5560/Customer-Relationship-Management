package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.common.PageResponse;
import com.skybrisk.crm.dto.sale.SaleRequest;
import com.skybrisk.crm.dto.sale.SaleResponse;
import com.skybrisk.crm.exception.ForbiddenException;
import com.skybrisk.crm.exception.ResourceNotFoundException;
import com.skybrisk.crm.model.Customer;
import com.skybrisk.crm.model.Sale;
import com.skybrisk.crm.model.SaleStatus;
import com.skybrisk.crm.model.User;
import com.skybrisk.crm.repository.CustomerRepository;
import com.skybrisk.crm.repository.SaleRepository;
import com.skybrisk.crm.repository.UserRepository;
import com.skybrisk.crm.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    public SaleService(
            SaleRepository saleRepository,
            CustomerRepository customerRepository,
            UserRepository userRepository,
            SecurityUtils securityUtils
    ) {
        this.saleRepository = saleRepository;
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public PageResponse<SaleResponse> getSales(
            SaleStatus status,
            Long customerId,
            Long salesRepId,
            String search,
            Pageable pageable
    ) {
        User currentUser = securityUtils.getCurrentUser();
        Long effectiveRepId = securityUtils.isAdmin(currentUser) ? salesRepId : currentUser.getId();
        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();

        Page<SaleResponse> page = saleRepository
                .findFiltered(effectiveRepId, status, customerId, normalizedSearch, pageable)
                .map(SaleResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public SaleResponse getSaleById(Long id) {
        Sale sale = findOrThrow(id);
        enforceAccess(sale, securityUtils.getCurrentUser());
        return SaleResponse.from(sale);
    }

    @Transactional
    public SaleResponse createSale(SaleRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        Customer customer = resolveCustomer(request.getCustomerId());

        if (!securityUtils.isAdmin(currentUser)) {
            Long customerRepId = customer.getAssignedSalesRep() != null ? customer.getAssignedSalesRep().getId() : null;
            if (customerRepId != null && !currentUser.getId().equals(customerRepId)) {
                throw new ForbiddenException("You can only create sales for your assigned customers");
            }
        }

        Sale sale = new Sale();
        sale.setCustomer(customer);
        sale.setAmount(request.getAmount());
        sale.setStatus(request.getStatus() != null ? request.getStatus() : SaleStatus.PROPOSAL);
        sale.setDate(request.getDate() != null ? request.getDate() : LocalDate.now());

        if (securityUtils.isAdmin(currentUser)) {
            if (request.getAssignedSalesRepId() != null) {
                sale.setAssignedSalesRep(resolveSalesRep(request.getAssignedSalesRepId()));
            } else {
                sale.setAssignedSalesRep(customer.getAssignedSalesRep());
            }
        } else {
            sale.setAssignedSalesRep(currentUser);
        }

        return SaleResponse.from(saleRepository.save(sale));
    }

    @Transactional
    public SaleResponse updateSale(Long id, SaleRequest request) {
        Sale sale = findOrThrow(id);
        User currentUser = securityUtils.getCurrentUser();
        enforceAccess(sale, currentUser);

        Customer customer = resolveCustomer(request.getCustomerId());
        sale.setCustomer(customer);
        sale.setAmount(request.getAmount());
        if (request.getStatus() != null) {
            sale.setStatus(request.getStatus());
        }
        if (request.getDate() != null) {
            sale.setDate(request.getDate());
        }
        if (securityUtils.isAdmin(currentUser)) {
            sale.setAssignedSalesRep(resolveSalesRep(request.getAssignedSalesRepId()));
        }

        return SaleResponse.from(saleRepository.save(sale));
    }

    private Sale findOrThrow(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found with id: " + id));
    }

    private Customer resolveCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + customerId));
    }

    private User resolveSalesRep(Long salesRepId) {
        if (salesRepId == null) {
            return null;
        }
        return userRepository.findById(salesRepId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales rep not found with id: " + salesRepId));
    }

    private void enforceAccess(Sale sale, User currentUser) {
        if (!securityUtils.isAdmin(currentUser)) {
            Long assignedId = sale.getAssignedSalesRep() != null ? sale.getAssignedSalesRep().getId() : null;
            if (!currentUser.getId().equals(assignedId)) {
                throw new ForbiddenException("You do not have access to this sale");
            }
        }
    }
}
