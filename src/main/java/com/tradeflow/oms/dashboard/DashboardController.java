package com.tradeflow.oms.dashboard;

import com.tradeflow.oms.common.dto.ApiResponse;
import com.tradeflow.oms.dashboard.dto.DashboardDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('ADMIN', 'TRADER', 'VIEWER')")
@Tag(name = "Dashboard Statistics", description = "Endpoints for viewing live system volumes, session statuses and metrics summaries.")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    @Operation(summary = "Get system dashboard metrics", description = "Retrieves a summary of FIX session connections, order status counts, and daily volume.")
    public ResponseEntity<ApiResponse<DashboardDto>> getDashboardMetrics() {
        DashboardDto metrics = dashboardService.getDashboardData();
        return ResponseEntity.ok(ApiResponse.success("Dashboard metrics retrieved successfully", metrics));
    }
}
