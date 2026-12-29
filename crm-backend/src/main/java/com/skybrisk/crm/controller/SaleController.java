package com.skybrisk.crm.controller;

import com.skybrisk.crm.dto.common.PageResponse;
import com.skybrisk.crm.dto.sale.SaleRequest;
import com.skybrisk.crm.dto.sale.SaleResponse;
import com.skybrisk.crm.model.SaleStatus;
import com.skybrisk.crm.service.SaleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales")
@Tag(name = "6. Sales", description = "Sales pipeline management APIs linked to customers")
@SecurityRequirement(name = "bearerAuth")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping
    @Operation(summary = "List sales with pagination and optional status/customerId/salesRepId/search filters")
    public ResponseEntity<PageResponse<SaleResponse>> getSales(
            @RequestParam(required = false) SaleStatus status,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long salesRepId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(saleService.getSales(status, customerId, salesRepId, search, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a sale record by ID")
    public ResponseEntity<SaleResponse> getSaleById(@PathVariable Long id) {
        return ResponseEntity.ok(saleService.getSaleById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new sale linked to a customer")
    public ResponseEntity<SaleResponse> createSale(@Valid @RequestBody SaleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(saleService.createSale(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a sale deal or status")
    public ResponseEntity<SaleResponse> updateSale(
            @PathVariable Long id,
            @Valid @RequestBody SaleRequest request
    ) {
        return ResponseEntity.ok(saleService.updateSale(id, request));
    }
}
