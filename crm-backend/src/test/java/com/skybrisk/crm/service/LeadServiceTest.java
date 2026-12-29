package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.lead.LeadRequest;
import com.skybrisk.crm.dto.lead.LeadResponse;
import com.skybrisk.crm.exception.ForbiddenException;
import com.skybrisk.crm.model.Lead;
import com.skybrisk.crm.model.LeadSource;
import com.skybrisk.crm.model.LeadStatus;
import com.skybrisk.crm.model.Role;
import com.skybrisk.crm.model.User;
import com.skybrisk.crm.repository.LeadRepository;
import com.skybrisk.crm.repository.UserRepository;
import com.skybrisk.crm.security.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeadServiceTest {

    @Mock
    private LeadRepository leadRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SecurityUtils securityUtils;

    @InjectMocks
    private LeadService leadService;

    @Test
    void createLead_defaultsToNewStatus() {
        User admin = new User("Admin", "admin@crm.com", "pw", Role.ADMIN);
        admin.setId(1L);
        User rep = new User("Rep", "rep@crm.com", "pw", Role.SALES);
        rep.setId(2L);

        LeadRequest req = new LeadRequest();
        req.setName("New Prospect");
        req.setContactInfo("prospect@example.com");
        req.setSource(LeadSource.WEB);
        req.setAssignedSalesRepId(2L);

        when(securityUtils.getCurrentUser()).thenReturn(admin);
        when(securityUtils.isAdmin(admin)).thenReturn(true);
        when(userRepository.findById(2L)).thenReturn(Optional.of(rep));
        when(leadRepository.save(any(Lead.class))).thenAnswer(inv -> {
            Lead l = inv.getArgument(0);
            l.setId(5L);
            return l;
        });

        LeadResponse res = leadService.createLead(req);

        assertEquals(LeadStatus.NEW, res.getStatus());
        assertEquals(LeadSource.WEB, res.getSource());
        assertEquals(2L, res.getAssignedSalesRepId());
    }

    @Test
    void updateLead_unassignedSalesRepForbidden() {
        User rep1 = new User("Rep1", "rep1@crm.com", "pw", Role.SALES);
        rep1.setId(2L);
        User rep2 = new User("Rep2", "rep2@crm.com", "pw", Role.SALES);
        rep2.setId(3L);

        Lead lead = new Lead();
        lead.setId(5L);
        lead.setAssignedSalesRep(rep2);

        LeadRequest req = new LeadRequest();
        req.setName("Updated");
        req.setContactInfo("x@y.com");
        req.setSource(LeadSource.ADS);

        when(leadRepository.findById(5L)).thenReturn(Optional.of(lead));
        when(securityUtils.getCurrentUser()).thenReturn(rep1);
        when(securityUtils.isAdmin(rep1)).thenReturn(false);

        assertThrows(ForbiddenException.class, () -> leadService.updateLead(5L, req));
    }
}
