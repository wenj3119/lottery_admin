package com.lottery.admin.order.controller;

import com.lottery.admin.common.api.*;
import com.lottery.admin.common.web.RequestIdFilter;
import com.lottery.admin.order.dto.*;
import com.lottery.admin.order.entity.OrderStatus;
import com.lottery.admin.order.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {
    private final OrderService orderService; private final OrderQueryService queryService;
    public OrderController(OrderService orderService, OrderQueryService queryService) { this.orderService = orderService; this.queryService = queryService; }
    @PostMapping public ApiResponse<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request, @RequestHeader(value = "Idempotency-Key", required = false) String key) { return success(orderService.create(request, key)); }
    @GetMapping public ApiResponse<PageResponse<OrderListItemResponse>> list(@RequestParam(required = false) OrderStatus status, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) { return success(queryService.list(status, page, size)); }
    @GetMapping("/{orderId}") public ApiResponse<OrderDetailResponse> detail(@PathVariable UUID orderId) { return success(queryService.detail(orderId)); }
    @PostMapping("/{orderId}/cancel") public ApiResponse<OrderDetailResponse> cancel(@PathVariable UUID orderId, @Valid @RequestBody(required = false) CancelOrderRequest request) { return success(orderService.cancel(orderId, request)); }
    @PostMapping("/{orderId}/submit-mock-payment") public ApiResponse<OrderDetailResponse> submitMockPayment(@PathVariable UUID orderId) { return success(orderService.submitMockPayment(orderId)); }
    @GetMapping("/{orderId}/timeline") public ApiResponse<OrderDetailTimelineResponse> timeline(@PathVariable UUID orderId) { return success(queryService.timeline(orderId)); }
    private <T> ApiResponse<T> success(T data) { String id = org.slf4j.MDC.get(RequestIdFilter.MDC_KEY); return ApiResponse.success(data, id == null ? ApiResponse.fallbackRequestId() : id); }
}
