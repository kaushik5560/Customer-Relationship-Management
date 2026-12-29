package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.common.PageResponse;
import com.skybrisk.crm.dto.customer.CustomerRequest;
import com.skybrisk.crm.dto.customer.CustomerResponse;
import com.skybrisk.crm.exception.BadRequestException;
import com.skybrisk.crm.exception.ForbiddenException;
import com.skybrisk.crm.exception.ResourceNotFoundException;
import com.skybrisk.crm.model.Customer;
import com.skybrisk.crm.model.User;
import com.skybrisk.crm.repository.CustomerRepository;
import com.skybrisk.crm.repository.SaleRepository;
import com.skybrisk.crm.repository.UserRepository;
import com.skybrisk.crm.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final UserRepository userRepository;
    private final SaleRepository saleRepository;
    private final SecurityUtils securityUtils;

    public CustomerService(
            CustomerRepository customerRepository,
            UserRepository userRepository,
            SaleRepository saleRepository,
            SecurityUtils securityUtils
    ) {
        this.customerRepository = customerRepository;
        this.userRepository = userRepository;
        this.saleRepository = saleRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> getCustomers(String search, Long salesRepId, Pageable pageable) {
        User currentUser = securityUtils.getCurrentUser();
        Long effectiveRepId = securityUtils.isAdmin(currentUser) ? salesRepId : currentUser.getId();
        String normalizedSearch = normalizeSearch(search);

        Page<CustomerResponse> page = customerRepository
                .findFiltered(effectiveRepId, normalizedSearch, pageable)
                .map(CustomerResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = findOrThrow(id);
        User currentUser = securityUtils.getCurrentUser();
        enforceReadAccess(customer, currentUser);
        return CustomerResponse.from(customer);
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        Customer customer = new Customer();
        applyFields(customer, request);

        if (securityUtils.isAdmin(currentUser)) {
            customer.setAssignedSalesRep(resolveSalesRep(request.getAssignedSalesRepId()));
        } else {
            customer.setAssignedSalesRep(currentUser);
        }

        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = findOrThrow(id);
        User currentUser = securityUtils.getCurrentUser();
        enforceReadAccess(customer, currentUser);

        applyFields(customer, request);
        if (securityUtils.isAdmin(currentUser)) {
            customer.setAssignedSalesRep(resolveSalesRep(request.getAssignedSalesRepId()));
        }

        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional
    public void deleteCustomer(Long id) {
        User currentUser = securityUtils.getCurrentUser();
        if (!securityUtils.isAdmin(currentUser)) {
            throw new ForbiddenException("Only Admins can delete customers");
        }
        Customer customer = findOrThrow(id);
        if (saleRepository.existsByCustomerId(id)) {
            throw new BadRequestException("Cannot delete customer with existing sales records. Update or reassign sales first.");
        }
        customerRepository.delete(customer);
    }

    private void applyFields(Customer customer, CustomerRequest request) {
        customer.setName(request.getName().trim());
        customer.setEmail(request.getEmail().trim().toLowerCase());
        customer.setPhone(request.getPhone());
        customer.setCompany(request.getCompany());
        customer.setAddress(request.getAddress());
        customer.setNotes(request.getNotes());
    }

    private User resolveSalesRep(Long salesRepId) {
        if (salesRepId == null) {
            return null;
        }
        return userRepository.findById(salesRepId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales rep not found with id: " + salesRepId));
    }

    private Customer findOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    private void enforceReadAccess(Customer customer, User currentUser) {
        if (!securityUtils.isAdmin(currentUser)) {
            Long assignedId = customer.getAssignedSalesRep() != null ? customer.getAssignedSalesRep().getId() : null;
            if (!currentUser.getId().equals(assignedId)) {
                throw new ForbiddenException("You do not have access to this customer");
            }
        }
    }

    private String normalizeSearch(String search) {
        return (search == null || search.isBlank()) ? null : search.trim();
    }
}
