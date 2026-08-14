package com.lottery.admin.common.web;

import com.lottery.admin.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/system")
public class SystemHealthController {
    @GetMapping("/health")
    public ApiResponse<Map<String, String>> health() {
        return ApiResponse.success(Map.of("status", "UP", "mode", "DEMO"), requestId());
    }
    private String requestId() {
        String id = org.slf4j.MDC.get(RequestIdFilter.MDC_KEY);
        return id == null ? ApiResponse.fallbackRequestId() : id;
    }
}
