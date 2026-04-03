package com.finance.dashboard.controller;

import com.finance.dashboard.entity.Role;
import com.finance.dashboard.security.RequireRoles;
import com.finance.dashboard.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    @RequireRoles({Role.ADMIN, Role.ANALYST, Role.VIEWER})
    public Map<String, Object> summary() {
        return service.summary();
    }
}
