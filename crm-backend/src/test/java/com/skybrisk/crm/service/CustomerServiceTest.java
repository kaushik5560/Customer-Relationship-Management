package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.customer.CustomerRequest;
import com.skybrisk.crm.dto.customer.CustomerResponse;
import com.skybrisk.crm.exception.BadRequestException;
import com.skybrisk.crm.exception.ForbiddenException;
import com.skybrisk.crm.model.Customer;
import com.skybrisk.crm.model.Role;
import com.skybrisk.crm.model.User;
import com.skybrisk.crm.repository.CustomerRepository;
import com.skybrisk.crm.repository.SaleRepository;
import com.skybrisk.crm.repository.UserRepository;
import com.skybrisk.crm.security.SecurityUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SaleRepository saleRepository;
    @Mock
    private SecurityUtils securityUtils;

    @InjectMocks
    private CustomerService customerService;

    private User admin;
    private User salesRep;

    @BeforeEach
    void setUp() {
        admin = new User("Admin", "admin@crm.com", "pw", Role.ADMIN);
        admin.setId(1L);
        salesRep = new User("Sales", "sales@crm.com", "pw", Role.SALES);
        salesRep.setId(2L);
    }

    @Test
    void createCustomer_asSalesRepAssignsSelf() {
        CustomerRequest req = new CustomerRequest();
        req.setName("Acme Contact");
        req.setEmail("contact@acme.com");
        req.setCompany("Acme Corp");

        when(securityUtils.getCurrentUser()).thenReturn(salesRep);
        when(securityUtils.isAdmin(salesRep)).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });

        CustomerResponse res = customerService.createCustomer(req);

        assertEquals(10L, res.getId());
        assertEquals(2L, res.getAssignedSalesRepId());
        assertEquals("Sales", res.getAssignedSalesRepName());
    }

    @Test
    void deleteCustomer_asSalesRepForbidden() {
        when(securityUtils.getCurrentUser()).thenReturn(salesRep);
        when(securityUtils.isAdmin(salesRep)).thenReturn(false);

        assertThrows(ForbiddenException.class, () -> customerService.deleteCustomer(10L));
        verify(customerRepository, never()).delete(any());
    }

    @Test
    void deleteCustomer_withExistingSalesThrowsBadRequest() {
        Customer customer = new Customer();
        customer.setId(10L);

        when(securityUtils.getCurrentUser()).thenReturn(admin);
        when(securityUtils.isAdmin(admin)).thenReturn(true);
        when(customerRepository.findById(10L)).thenReturn(Optional.of(customer));
        when(saleRepository.existsByCustomerId(10L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> customerService.deleteCustomer(10L));
        verify(customerRepository, never()).delete(any());
    }
}
