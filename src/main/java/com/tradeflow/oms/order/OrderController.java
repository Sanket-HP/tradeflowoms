package com.tradeflow.oms.order;

import com.tradeflow.oms.common.dto.ApiResponse;
import com.tradeflow.oms.order.dto.OrderRequest;
import com.tradeflow.oms.order.dto.OrderResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Order Management", description = "Endpoints for creating, canceling, searching and managing orders.")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    @Operation(summary = "Submit a new order", description = "Places a new BUY or SELL order. Forwards NewOrderSingle to the FIX simulator.")
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody OrderRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        OrderResponse response = orderService.createOrder(request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Order submitted successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER', 'VIEWER')")
    @Operation(summary = "Search and filter orders", description = "Retrieves orders matching optional filters: symbol, side, status, and traderName.")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getOrders(
            @RequestParam(required = false) String symbol,
            @RequestParam(required = false) OrderSide side,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String traderName) {
        List<OrderResponse> orders = orderService.searchOrders(symbol, side, status, traderName);
        return ResponseEntity.ok(ApiResponse.success("Orders retrieved successfully", orders));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER', 'VIEWER')")
    @Operation(summary = "Get order by ID", description = "Retrieves details of a single order by database ID.")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrderById(@PathVariable Long id) {
        OrderResponse response = orderService.getOrderById(id);
        return ResponseEntity.ok(ApiResponse.success("Order retrieved successfully", response));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    @Operation(summary = "Update an order", description = "Updates details of a pending/new order.")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrder(
            @PathVariable Long id,
            @Valid @RequestBody OrderRequest request) {
        OrderResponse response = orderService.updateOrder(id, request);
        return ResponseEntity.ok(ApiResponse.success("Order updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an order", description = "Deletes an order from the database by ID.")
    public ResponseEntity<ApiResponse<Void>> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.ok(ApiResponse.success("Order deleted successfully"));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER')")
    @Operation(summary = "Cancel an order", description = "Initiates cancellation for an order. Forwards OrderCancelRequest to the FIX simulator.")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        OrderResponse response = orderService.cancelOrder(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Cancellation request submitted", response));
    }

    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'TRADER', 'VIEWER')")
    @Operation(summary = "Get all valid order statuses", description = "Returns a list of all statuses that an order can possess in the lifecyle.")
    public ResponseEntity<ApiResponse<List<OrderStatus>>> getOrderStatuses() {
        List<OrderStatus> statuses = Arrays.asList(OrderStatus.values());
        return ResponseEntity.ok(ApiResponse.success("Statuses retrieved successfully", statuses));
    }
}
