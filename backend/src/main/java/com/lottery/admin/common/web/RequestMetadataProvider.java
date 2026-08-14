package com.lottery.admin.common.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
public class RequestMetadataProvider {
    public String ipAddress() { HttpServletRequest r = request(); return r == null ? null : r.getRemoteAddr(); }
    public String userAgent() { HttpServletRequest r = request(); return r == null ? null : r.getHeader("User-Agent"); }
    private HttpServletRequest request() { var a = RequestContextHolder.getRequestAttributes(); return a instanceof ServletRequestAttributes s ? s.getRequest() : null; }
}
