package com.skybrisk.crm.service;

import com.skybrisk.crm.dto.common.PageResponse;
import com.skybrisk.crm.dto.lead.LeadRequest;
import com.skybrisk.crm.dto.lead.LeadResponse;
import com.skybrisk.crm.exception.ForbiddenException;
import com.skybrisk.crm.exception.ResourceNotFoundException;
import com.skybrisk.crm.model.Lead;
import com.skybrisk.crm.model.LeadSource;
import com.skybrisk.crm.model.LeadStatus;
import com.skybrisk.crm.model.User;
import com.skybrisk.crm.repository.LeadRepository;
import com.skybrisk.crm.repository.UserRepository;
import com.skybrisk.crm.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeadService {

    private final LeadRepository leadRepository;
    private final UserRepository userRepository;
    private final SecurityUtils securityUtils;

    public LeadService(LeadRepository leadRepository, UserRepository userRepository, SecurityUtils securityUtils) {
        this.leadRepository = leadRepository;
        this.userRepository = userRepository;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public PageResponse<LeadResponse> getLeads(
            LeadStatus status,
            LeadSource source,
            Long salesRepId,
            String search,
            Pageable pageable
    ) {
        User currentUser = securityUtils.getCurrentUser();
        Long effectiveRepId = securityUtils.isAdmin(currentUser) ? salesRepId : currentUser.getId();
        String normalizedSearch = (search == null || search.isBlank()) ? null : search.trim();

        Page<LeadResponse> page = leadRepository
                .findFiltered(effectiveRepId, status, source, normalizedSearch, pageable)
                .map(LeadResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public LeadResponse getLeadById(Long id) {
        Lead lead = findOrThrow(id);
        enforceAccess(lead, securityUtils.getCurrentUser());
        return LeadResponse.from(lead);
    }

    @Transactional
    public LeadResponse createLead(LeadRequest request) {
        User currentUser = securityUtils.getCurrentUser();
        Lead lead = new Lead();
        lead.setName(request.getName().trim());
        lead.setContactInfo(request.getContactInfo().trim());
        lead.setSource(request.getSource());
        lead.setStatus(request.getStatus() != null ? request.getStatus() : LeadStatus.NEW);

        if (securityUtils.isAdmin(currentUser)) {
            lead.setAssignedSalesRep(resolveSalesRep(request.getAssignedSalesRepId()));
        } else {
            lead.setAssignedSalesRep(currentUser);
        }

        return LeadResponse.from(leadRepository.save(lead));
    }

    @Transactional
    public LeadResponse updateLead(Long id, LeadRequest request) {
        Lead lead = findOrThrow(id);
        User currentUser = securityUtils.getCurrentUser();
        enforceAccess(lead, currentUser);

        lead.setName(request.getName().trim());
        lead.setContactInfo(request.getContactInfo().trim());
        lead.setSource(request.getSource());
        if (request.getStatus() != null) {
            lead.setStatus(request.getStatus());
        }
        if (securityUtils.isAdmin(currentUser)) {
            lead.setAssignedSalesRep(resolveSalesRep(request.getAssignedSalesRepId()));
        }

        return LeadResponse.from(leadRepository.save(lead));
    }

    @Transactional
    public void deleteLead(Long id) {
        User currentUser = securityUtils.getCurrentUser();
        if (!securityUtils.isAdmin(currentUser)) {
            throw new ForbiddenException("Only Admins can delete leads");
        }
        Lead lead = findOrThrow(id);
        leadRepository.delete(lead);
    }

    private Lead findOrThrow(Long id) {
        return leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found with id: " + id));
    }

    private User resolveSalesRep(Long salesRepId) {
        if (salesRepId == null) {
            return null;
        }
        return userRepository.findById(salesRepId)
                .orElseThrow(() -> new ResourceNotFoundException("Sales rep not found with id: " + salesRepId));
    }

    private void enforceAccess(Lead lead, User currentUser) {
        if (!securityUtils.isAdmin(currentUser)) {
            Long assignedId = lead.getAssignedSalesRep() != null ? lead.getAssignedSalesRep().getId() : null;
            if (!currentUser.getId().equals(assignedId)) {
                throw new ForbiddenException("You do not have access to this lead");
            }
        }
    }
}
