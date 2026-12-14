package com.spring.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Synchronizer-token CSRF protection for state-changing HTTP requests.
 */
public class CsrfInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath() != null ? request.getContextPath() : "";
        String path = uri != null && uri.startsWith(contextPath) ? uri.substring(contextPath.length()) : uri;

        if (path != null && path.startsWith("/resources/")) {
            return true;
        }

        HttpSession session = request.getSession(true);
        String token = CsrfTokenManager.getOrCreateToken(session);
        request.setAttribute("_csrf", token);

        String method = request.getMethod();
        if (method == null || "GET".equalsIgnoreCase(method) || "HEAD".equalsIgnoreCase(method)
                || "OPTIONS".equalsIgnoreCase(method) || "TRACE".equalsIgnoreCase(method)) {
            return true;
        }

        if (!CsrfTokenManager.isValid(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.sendRedirect(contextPath + "/access-denied?reason=csrf");
            return false;
        }

        return true;
    }
}
