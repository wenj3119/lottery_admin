package com.lottery.admin.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lottery.admin.common.api.ApiResponse;
import com.lottery.admin.common.web.RequestIdFilter;
import jakarta.servlet.http.*;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {
    private final ObjectMapper objectMapper; public RestAccessDeniedHandler(ObjectMapper objectMapper) { this.objectMapper = objectMapper; }
    @Override public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException exception) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN); response.setContentType(MediaType.APPLICATION_JSON_VALUE); response.setCharacterEncoding("UTF-8");
        String requestId = request.getHeader(RequestIdFilter.HEADER); if (requestId == null) requestId = ApiResponse.fallbackRequestId();
        objectMapper.writeValue(response.getWriter(), ApiResponse.error("AUTH_ACCESS_DENIED", "没有访问权限", requestId));
    }
}
