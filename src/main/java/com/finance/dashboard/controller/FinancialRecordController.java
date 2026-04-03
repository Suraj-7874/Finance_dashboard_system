package com.finance.dashboard.controller;

import com.finance.dashboard.dto.FinancialRecordRequest;
import com.finance.dashboard.entity.FinancialRecord;
import com.finance.dashboard.entity.RecordType;
import com.finance.dashboard.entity.Role;
import com.finance.dashboard.security.RequireRoles;
import com.finance.dashboard.service.FinancialRecordService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/records")
public class FinancialRecordController {
    private final FinancialRecordService service;

    public FinancialRecordController(FinancialRecordService service) {
        this.service = service;
    }

    @PostMapping
    @RequireRoles({Role.ADMIN, Role.ANALYST})
    public FinancialRecord create(@Valid @RequestBody FinancialRecordRequest request) {
        return service.create(request);
    }

    @GetMapping
    @RequireRoles({Role.ADMIN, Role.ANALYST, Role.VIEWER})
    public List<FinancialRecord> list(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return service.list(type, category, fromDate, toDate);
    }

    @GetMapping("/{id}")
    @RequireRoles({Role.ADMIN, Role.ANALYST, Role.VIEWER})
    public FinancialRecord get(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    @RequireRoles({Role.ADMIN, Role.ANALYST})
    public FinancialRecord update(@PathVariable Long id, @Valid @RequestBody FinancialRecordRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @RequireRoles({Role.ADMIN})
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
