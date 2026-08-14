package com.lottery.admin.security.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lottery.admin.common.api.ApiResponse;
import com.lottery.admin.common.web.RequestIdFilter;
import jakarta.servlet.http.*;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private final ObjectMapper objectMapper; public RestAuthenticationEntryPoint(ObjectMapper objectMapper) { this.objectMapper = objectMapper; }
    @Override public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); response.setContentType(MediaType.APPLICATION_JSON_VALUE); response.setCharacterEncoding("UTF-8");
        String requestId = request.getHeader(RequestIdFilter.HEADER); if (requestId == null) requestId = ApiResponse.fallbackRequestId();
        objectMapper.writeValue(response.getWriter(), ApiResponse.error("AUTH_UNAUTHORIZED", "请先登录", requestId));
    }
}
