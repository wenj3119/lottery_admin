package com.lottery.admin.user.controller;

import com.lottery.admin.common.api.ApiResponse;
import com.lottery.admin.common.web.RequestIdFilter;
import com.lottery.admin.user.dto.*;
import com.lottery.admin.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/users")
public class UserController {
    private final UserService service; public UserController(UserService service) { this.service = service; }
    @GetMapping("/me") public ApiResponse<CurrentUserResponse> me() { return ApiResponse.success(service.me(), requestId()); }
    @PutMapping("/me") public ApiResponse<CurrentUserResponse> update(@Valid @RequestBody UpdateProfileRequest request) { return ApiResponse.success(service.updateProfile(request), requestId()); }
    private String requestId() { String id = org.slf4j.MDC.get(RequestIdFilter.MDC_KEY); return id == null ? ApiResponse.fallbackRequestId() : id; }
}
