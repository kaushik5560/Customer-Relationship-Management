package com.skybrisk.crm.repository;

import com.skybrisk.crm.model.Lead;
import com.skybrisk.crm.model.LeadSource;
import com.skybrisk.crm.model.LeadStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeadRepository extends JpaRepository<Lead, Long> {

    @Query("""
            SELECT l FROM Lead l
            WHERE (:salesRepId IS NULL OR l.assignedSalesRep.id = :salesRepId)
              AND (:status IS NULL OR l.status = :status)
              AND (:source IS NULL OR l.source = :source)
              AND (:search IS NULL OR LOWER(l.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(l.contactInfo) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Lead> findFiltered(
            @Param("salesRepId") Long salesRepId,
            @Param("status") LeadStatus status,
            @Param("source") LeadSource source,
            @Param("search") String search,
            Pageable pageable
    );

    long countByStatus(LeadStatus status);
    long countByAssignedSalesRepId(Long salesRepId);
    long countByAssignedSalesRepIdAndStatus(Long salesRepId, LeadStatus status);
}
