package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.sale.SaleRequest;
import com.skybrisk.crm.dto.sale.SaleResponse;
import com.skybrisk.crm.exception.ResourceNotFoundException;
import com.skybrisk.crm.model.Customer;
import com.skybrisk.crm.model.Role;
import com.skybrisk.crm.model.Sale;
import com.skybrisk.crm.model.SaleStatus;
import com.skybrisk.crm.model.User;
import com.skybrisk.crm.repository.CustomerRepository;
import com.skybrisk.crm.repository.SaleRepository;
import com.skybrisk.crm.repository.UserRepository;
import com.skybrisk.crm.security.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SaleServiceTest {

    @Mock
    private SaleRepository saleRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SecurityUtils securityUtils;

    @InjectMocks
    private SaleService saleService;

    @Test
    void createSale_linksToCustomerSuccessfully() {
        User admin = new User("Admin", "admin@crm.com", "pw", Role.ADMIN);
        admin.setId(1L);
        User rep = new User("Rep", "rep@crm.com", "pw", Role.SALES);
        rep.setId(2L);

        Customer customer = new Customer();
        customer.setId(10L);
        customer.setName("TechVision");
        customer.setAssignedSalesRep(rep);

        SaleRequest req = new SaleRequest();
        req.setCustomerId(10L);
        req.setAmount(new BigDecimal("125000.00"));
        req.setStatus(SaleStatus.NEGOTIATION);

        when(securityUtils.getCurrentUser()).thenReturn(admin);
        when(securityUtils.isAdmin(admin)).thenReturn(true);
        when(customerRepository.findById(10L)).thenReturn(Optional.of(customer));
        when(saleRepository.save(any(Sale.class))).thenAnswer(inv -> {
            Sale s = inv.getArgument(0);
            s.setId(99L);
            return s;
        });

        SaleResponse res = saleService.createSale(req);

        assertEquals(99L, res.getId());
        assertEquals(10L, res.getCustomerId());
        assertEquals("TechVision", res.getCustomerName());
        assertEquals(SaleStatus.NEGOTIATION, res.getStatus());
        assertEquals(2L, res.getAssignedSalesRepId());
    }

    @Test
    void createSale_missingCustomerThrowsNotFound() {
        User admin = new User("Admin", "admin@crm.com", "pw", Role.ADMIN);
        SaleRequest req = new SaleRequest();
        req.setCustomerId(999L);
        req.setAmount(new BigDecimal("5000.00"));

        when(securityUtils.getCurrentUser()).thenReturn(admin);
        when(customerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> saleService.createSale(req));
    }
}
