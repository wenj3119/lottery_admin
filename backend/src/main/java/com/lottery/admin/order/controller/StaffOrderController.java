package com.lottery.admin.order.controller;

import com.lottery.admin.common.api.ApiResponse;
import com.lottery.admin.common.api.PageResponse;
import com.lottery.admin.common.web.RequestIdFilter;
import com.lottery.admin.order.dto.*;
import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.order.operation.OrderOperationLogResponse;
import com.lottery.admin.order.service.StaffOrderQueryService;
import com.lottery.admin.order.service.StaffOrderService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/staff/orders")
@PreAuthorize("hasRole('STORE_STAFF')")
public class StaffOrderController {
    private final StaffOrderQueryService query; private final StaffOrderService service;
    public StaffOrderController(StaffOrderQueryService query, StaffOrderService service) { this.query = query; this.service = service; }
    @GetMapping public ApiResponse<PageResponse<OrderListItemResponse>> list(@RequestParam(required = false) OrderStatus status, @RequestParam(required = false) String statuses, @RequestParam(required = false) String view, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) { return ok(query.list(status, statuses, view, page, size)); }
    @GetMapping("/stats") public ApiResponse<StaffOrderStatsResponse> stats() { return ok(query.stats()); }
    @GetMapping("/{orderId}") public ApiResponse<OrderDetailResponse> detail(@PathVariable UUID orderId) { return ok(query.detail(orderId)); }
    @PostMapping("/{orderId}/accept") public ApiResponse<OrderDetailResponse> accept(@PathVariable UUID orderId) { return ok(service.accept(orderId)); }
    @PostMapping("/{orderId}/reject") public ApiResponse<OrderDetailResponse> reject(@PathVariable UUID orderId, @Valid @RequestBody RejectOrderRequest request) { return ok(service.reject(orderId, request)); }
    @PostMapping("/{orderId}/request-mock-payment") public ApiResponse<OrderDetailResponse> requestMockPayment(@PathVariable UUID orderId) { return ok(service.requestMockPayment(orderId)); }
    @PostMapping("/{orderId}/confirm-mock-payment") public ApiResponse<OrderDetailResponse> confirmMockPayment(@PathVariable UUID orderId) { return ok(service.confirmMockPayment(orderId)); }
    @PostMapping("/{orderId}/start-processing") public ApiResponse<OrderDetailResponse> startProcessing(@PathVariable UUID orderId) { return ok(service.startProcessing(orderId)); }
    @GetMapping("/{orderId}/operation-logs") public ApiResponse<List<OrderOperationLogResponse>> logs(@PathVariable UUID orderId) { return ok(query.logs(orderId)); }
    private <T> ApiResponse<T> ok(T data) { String id = org.slf4j.MDC.get(RequestIdFilter.MDC_KEY); return ApiResponse.success(data, id == null ? ApiResponse.fallbackRequestId() : id); }
}
