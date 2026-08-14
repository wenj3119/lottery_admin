package com.lottery.admin.auth.controller;

import com.lottery.admin.auth.dto.*;
import com.lottery.admin.auth.service.AuthService;
import com.lottery.admin.common.api.ApiResponse;
import com.lottery.admin.common.web.RequestIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService service; public AuthController(AuthService service) { this.service = service; }
    @PostMapping("/register") public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) { service.register(request); return ApiResponse.success(requestId()); }
    @PostMapping("/login") public ApiResponse<AuthTokenResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) { return ApiResponse.success(service.login(request, clientIp(http)), requestId()); }
    @PostMapping("/refresh") public ApiResponse<AuthTokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) { return ApiResponse.success(service.refresh(request.refreshToken()), requestId()); }
    @PostMapping("/logout") public ApiResponse<Void> logout(@Valid @RequestBody LogoutRequest request) { service.logout(request.refreshToken()); return ApiResponse.success(requestId()); }
    private String clientIp(HttpServletRequest request) { return request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr(); }
    private String requestId() { String id = org.slf4j.MDC.get(RequestIdFilter.MDC_KEY); return id == null ? ApiResponse.fallbackRequestId() : id; }
}
