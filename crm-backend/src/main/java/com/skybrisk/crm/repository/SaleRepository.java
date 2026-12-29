package com.skybrisk.crm.repository;

import com.skybrisk.crm.model.Sale;
import com.skybrisk.crm.model.SaleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    @Query("""
            SELECT s FROM Sale s
            JOIN s.customer c
            WHERE (:salesRepId IS NULL OR s.assignedSalesRep.id = :salesRepId)
              AND (:status IS NULL OR s.status = :status)
              AND (:customerId IS NULL OR c.id = :customerId)
              AND (:search IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(c.company, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Sale> findFiltered(
            @Param("salesRepId") Long salesRepId,
            @Param("status") SaleStatus status,
            @Param("customerId") Long customerId,
            @Param("search") String search,
            Pageable pageable
    );

    boolean existsByCustomerId(Long customerId);

    long countByStatus(SaleStatus status);
    long countByAssignedSalesRepId(Long salesRepId);
    long countByAssignedSalesRepIdAndStatus(Long salesRepId, SaleStatus status);

    @Query("SELECT COALESCE(SUM(s.amount), 0) FROM Sale s WHERE (:salesRepId IS NULL OR s.assignedSalesRep.id = :salesRepId) AND (:status IS NULL OR s.status = :status)")
    BigDecimal sumAmountByRepAndStatus(
            @Param("salesRepId") Long salesRepId,
            @Param("status") SaleStatus status
    );
}
