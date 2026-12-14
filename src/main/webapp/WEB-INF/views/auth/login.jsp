<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Login - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body class="gc-auth-body">

<div class="gc-auth-card">
    <!-- Left Illustration Panel -->
    <div class="gc-auth-illustration">
        <div class="gc-brand-icon mb-3" style="width: 64px; height: 64px; font-size: 2rem; border-radius: 18px;">
            <i class="bi bi-mortarboard-fill"></i>
        </div>
        <h2 class="fw-bold text-dark mb-1">Classroom</h2>
        <p class="text-success fw-medium small mb-4">Learn &bull; Collaborate &bull; Grow</p>

        <!-- Custom SVG Stack of Books & Cap -->
        <svg width="210" height="160" viewBox="0 0 210 160" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
            <ellipse cx="105" cy="144" rx="76" ry="10" fill="#86efac" fill-opacity="0.55"/>
            <rect x="44" y="114" width="122" height="22" rx="6" fill="#22c55e"/>
            <rect x="52" y="119" width="90" height="12" rx="3" fill="#dcfce7"/>
            <rect x="54" y="90" width="106" height="22" rx="6" fill="#3b82f6"/>
            <rect x="62" y="95" width="76" height="12" rx="3" fill="#dbeafe"/>
            <rect x="64" y="66" width="88" height="22" rx="6" fill="#f59e0b"/>
            <rect x="72" y="71" width="60" height="12" rx="3" fill="#fef3c7"/>
            <polygon points="105,22 152,42 105,62 58,42" fill="#1e293b"/>
            <path d="M78 50V63C78 68 90 72 105 72C120 72 132 68 132 63V50" fill="#334155"/>
            <line x1="146" y1="44" x2="146" y2="68" stroke="#facc15" stroke-width="3" stroke-linecap="round"/>
            <circle cx="146" cy="70" r="4" fill="#facc15"/>
        </svg>
    </div>

    <!-- Right Form Panel -->
    <div class="gc-auth-form-panel">
        <div class="gc-auth-tabs">
            <a href="${pageContext.request.contextPath}/login" class="gc-auth-tab active">Login</a>
            <a href="${pageContext.request.contextPath}/register" class="gc-auth-tab">Register</a>
        </div>

        <div class="text-center mb-4">
            <h4 class="fw-bold text-dark mb-1">Welcome Back!</h4>
            <p class="text-muted small mb-0">Login to your account</p>
        </div>

        <c:if test="${not empty success}">
            <div class="alert alert-success alert-dismissible fade show small rounded-3" role="alert">
                <i class="bi bi-check-circle-fill me-1"></i> ${success}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${not empty message}">
            <div class="alert alert-info alert-dismissible fade show small rounded-3" role="alert">
                <i class="bi bi-info-circle-fill me-1"></i> ${message}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-danger alert-dismissible fade show small rounded-3" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-1"></i> ${error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <form:form modelAttribute="loginObj" action="${pageContext.request.contextPath}/login" method="post" cssClass="needs-validation" novalidate="true">
            <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
            <div class="mb-3">
                <div class="input-group">
                    <span class="input-group-text bg-light border-end-0 text-muted"><i class="bi bi-envelope"></i></span>
                    <form:input path="email" type="email" class="form-control border-start-0 ps-1" placeholder="Email Address" required="required" />
                    <div class="invalid-feedback">Please enter a valid email address.</div>
                </div>
                <form:errors path="email" cssClass="text-danger small d-block mt-1" />
            </div>

            <div class="mb-3">
                <div class="input-group">
                    <span class="input-group-text bg-light border-end-0 text-muted"><i class="bi bi-lock"></i></span>
                    <form:password path="password" id="loginPassword" class="form-control border-start-0 border-end-0 ps-1" placeholder="Password" required="required" />
                    <button class="btn btn-light border border-start-0 text-muted" type="button" data-toggle-password="loginPassword" title="Show/Hide Password">
                        <i class="bi bi-eye"></i>
                    </button>
                    <div class="invalid-feedback">Please enter your password.</div>
                </div>
                <form:errors path="password" cssClass="text-danger small d-block mt-1" />
            </div>

            <div class="d-flex justify-content-between align-items-center mb-3 small">
                <div class="form-check">
                    <input class="form-check-input" type="checkbox" id="rememberMe" checked>
                    <label class="form-check-label text-secondary" for="rememberMe">Remember me</label>
                </div>
                <a href="#" class="text-decoration-none text-success fw-medium" onclick="alert('Contact your administrator or login with your registered email and password.'); return false;">Forgot password?</a>
            </div>

            <div class="d-grid mb-3">
                <button type="submit" class="btn gc-btn-primary py-2">Login</button>
            </div>
        </form:form>

        <p class="text-center small text-muted mb-0">
            Don't have an account?
            <a href="${pageContext.request.contextPath}/register" class="text-success fw-semibold text-decoration-none">Register here</a>
        </p>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
