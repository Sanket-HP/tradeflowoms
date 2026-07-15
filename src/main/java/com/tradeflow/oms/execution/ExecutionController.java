package com.tradeflow.oms.execution;

import com.tradeflow.oms.common.dto.ApiResponse;
import com.tradeflow.oms.execution.dto.ExecutionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/executions")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasAnyRole('ADMIN', 'TRADER', 'VIEWER')")
@Tag(name = "Execution Reports", description = "Endpoints for viewing order executions and trade logs.")
public class ExecutionController {

    private final ExecutionService executionService;

    @GetMapping
    @Operation(summary = "Get all executions", description = "Retrieves a listing of all trade executions in the system.")
    public ResponseEntity<ApiResponse<List<ExecutionResponse>>> getAllExecutions() {
        List<ExecutionResponse> executions = executionService.getAllExecutions();
        return ResponseEntity.ok(ApiResponse.success("Executions retrieved successfully", executions));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get executions by order ID", description = "Retrieves a listing of trade executions for a specific order.")
    public ResponseEntity<ApiResponse<List<ExecutionResponse>>> getExecutionsByOrderId(@PathVariable Long orderId) {
        List<ExecutionResponse> executions = executionService.getExecutionsByOrderId(orderId);
        return ResponseEntity.ok(ApiResponse.success("Executions retrieved successfully for order " + orderId, executions));
    }
}
