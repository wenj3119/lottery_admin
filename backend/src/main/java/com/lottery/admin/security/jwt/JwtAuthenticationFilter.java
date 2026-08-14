package com.lottery.admin.security.jwt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lottery.admin.common.api.ApiResponse;
import com.lottery.admin.common.exception.*;
import com.lottery.admin.security.context.CurrentUser;
import com.lottery.admin.user.entity.UserEntity;
import com.lottery.admin.user.entity.UserStatus;
import com.lottery.admin.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.slf4j.MDC;
import com.lottery.admin.common.web.RequestIdFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtTokenProvider tokenProvider; private final UserRepository userRepository; private final ObjectMapper objectMapper;
    public JwtAuthenticationFilter(JwtTokenProvider tokenProvider, UserRepository userRepository, ObjectMapper objectMapper) { this.tokenProvider = tokenProvider; this.userRepository = userRepository; this.objectMapper = objectMapper; }
    @Override protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && !header.isBlank()) {
            try {
                if (!header.startsWith("Bearer ")) throw new BusinessException(ErrorCode.AUTH_TOKEN_INVALID, "Authorization 格式无效", HttpStatus.UNAUTHORIZED);
                Claims claims = tokenProvider.parse(header.substring(7));
                UUID userId = UUID.fromString(claims.get("userId", String.class));
                UserEntity user = userRepository.findById(userId).orElseThrow(() -> new BusinessException(ErrorCode.AUTH_TOKEN_INVALID, "Access Token 无效", HttpStatus.UNAUTHORIZED));
                if (user.getStatus() == UserStatus.FROZEN) throw new BusinessException(ErrorCode.USER_FROZEN, "用户已被冻结", HttpStatus.FORBIDDEN);
                if (user.getStatus() == UserStatus.DISABLED) throw new BusinessException(ErrorCode.USER_DISABLED, "用户已禁用", HttpStatus.FORBIDDEN);
                Integer tokenVersion = claims.get("tokenVersion", Integer.class);
                if (!user.getTokenVersion().equals(tokenVersion)) throw new BusinessException(ErrorCode.AUTH_TOKEN_REVOKED, "Access Token 已撤销", HttpStatus.UNAUTHORIZED);
                CurrentUser currentUser = new CurrentUser(user.getId(), user.getUsername(), user.getRole());
                var authentication = new UsernamePasswordAuthenticationToken(currentUser, null, List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (BusinessException exception) {
                writeFailure(request, response, exception.getStatus().value(), exception.getCode().name(), exception.getMessage()); return;
            } catch (IllegalArgumentException exception) {
                writeFailure(request, response, HttpServletResponse.SC_UNAUTHORIZED, ErrorCode.AUTH_TOKEN_INVALID.name(), "Access Token 无效"); return;
            }
        }
        chain.doFilter(request, response);
    }
    private void writeFailure(HttpServletRequest request, HttpServletResponse response, int status, String code, String message) throws IOException {
        response.setStatus(status); response.setContentType(MediaType.APPLICATION_JSON_VALUE); response.setCharacterEncoding("UTF-8");
        String requestId = MDC.get(RequestIdFilter.MDC_KEY); if (requestId == null) requestId = request.getHeader(RequestIdFilter.HEADER); if (requestId == null) requestId = ApiResponse.fallbackRequestId();
        objectMapper.writeValue(response.getWriter(), ApiResponse.error(code, message, requestId));
    }
}
