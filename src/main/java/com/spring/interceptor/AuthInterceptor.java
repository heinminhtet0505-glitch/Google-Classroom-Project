package com.spring.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;
import com.spring.dto.UserDTO;

public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath() != null ? request.getContextPath() : "";
        String path = uri.substring(contextPath.length());

        // 1. Whitelist public paths (Login, Register, Logout, Resources, Access Denied)
        if (path.equals("/login") || path.equals("/register") || path.equals("/logout")
                || path.startsWith("/resources/") || path.equals("/access-denied")) {
            return true;
        }

        // 2. Check if user is authenticated in Session
        HttpSession session = request.getSession(false);
        UserDTO currentUser = (session != null) ? (UserDTO) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            response.sendRedirect(contextPath + "/login?error=session_expired");
            return false;
        }

        // Block unapproved / rejected accounts even if a stale session exists
        String status = currentUser.getAccountStatus();
        if ("PENDING_APPROVAL".equalsIgnoreCase(status) || "REJECTED".equalsIgnoreCase(status)) {
            response.sendRedirect(contextPath + "/login?error=auth_required");
            return false;
        }

        String role = currentUser.getRole() != null ? currentUser.getRole().toUpperCase() : "STUDENT";

        // 3. Role-Based Access Control (Page & Function Permissions)
        // Admin-Only Actions
        boolean isAdminAction = path.startsWith("/admin") || path.startsWith("/user");
        if (isAdminAction && !"ADMIN".equals(role)) {
            response.sendRedirect(contextPath + "/access-denied");
            return false;
        }

        // Teacher-Only Actions
        boolean isTeacherAction = path.startsWith("/teacher/") ||
                                 path.startsWith("/classroom/create") ||
                                 path.startsWith("/classroom/form") ||
                                 path.startsWith("/classroom/delete") ||
                                 path.startsWith("/classroom/getbyid") ||
                                 path.startsWith("/classroom/update") ||
                                 path.startsWith("/assignment/create") ||
                                 path.startsWith("/assignment/form") ||
                                 path.startsWith("/assignment/delete") ||
                                 path.startsWith("/assignment/getbyid") ||
                                 path.startsWith("/assignment/update") ||
                                 path.startsWith("/material/create") ||
                                 path.startsWith("/material/form") ||
                                 path.startsWith("/material/delete") ||
                                 path.startsWith("/material/getbyid") ||
                                 path.startsWith("/material/update") ||
                                 path.startsWith("/announcement/create") ||
                                 path.startsWith("/announcement/form") ||
                                 path.startsWith("/announcement/delete") ||
                                 path.startsWith("/announcement/getbyid") ||
                                 path.startsWith("/announcement/update") ||
                                 path.startsWith("/grade/create") ||
                                 path.startsWith("/grade/form") ||
                                 path.startsWith("/grade/save") ||
                                 path.startsWith("/grade/update") ||
                                 path.startsWith("/grade/delete") ||
                                 path.startsWith("/grade/getbyid") ||
                                 path.startsWith("/enrollment/delete") ||
                                 path.startsWith("/enrollment/create") ||
                                 path.startsWith("/enrollment/form") ||
                                 path.startsWith("/enrollment/update") ||
                                 path.startsWith("/enrollment/approve") ||
                                 path.startsWith("/enrollment/reject") ||
                                 path.startsWith("/comment/list") ||
                                 path.startsWith("/comment/getbyid") ||
                                 path.startsWith("/comment/update") ||
                                 path.startsWith("/comment/form") ||
                                 path.startsWith("/student/form") ||
                                 path.startsWith("/student/create") ||
                                 path.startsWith("/student/list") ||
                                 path.startsWith("/student/getbyid") ||
                                 path.startsWith("/student/update") ||
                                 path.startsWith("/student/delete");

        if (isTeacherAction && !"TEACHER".equals(role)) {
            response.sendRedirect(contextPath + "/access-denied");
            return false;
        }

        // Student-Only Actions
        boolean isStudentAction = path.startsWith("/submission/submit") ||
                                 path.startsWith("/classroom/join") ||
                                 path.startsWith("/enrollment/cancel") ||
                                 path.startsWith("/student/dashboard");

        if (isStudentAction && !"STUDENT".equals(role)) {
            response.sendRedirect(contextPath + "/access-denied");
            return false;
        }

        return true;
    }
}
