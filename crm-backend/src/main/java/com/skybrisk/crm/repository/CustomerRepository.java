package com.skybrisk.crm.repository;

import com.skybrisk.crm.model.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("""
            SELECT c FROM Customer c
            WHERE (:salesRepId IS NULL OR c.assignedSalesRep.id = :salesRepId)
              AND (:search IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(c.company, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Customer> findFiltered(
            @Param("salesRepId") Long salesRepId,
            @Param("search") String search,
            Pageable pageable
    );

    long countByAssignedSalesRepId(Long salesRepId);
}
