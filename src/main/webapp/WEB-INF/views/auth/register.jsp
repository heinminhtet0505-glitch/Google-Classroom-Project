<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Register - Classroom</title>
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
            <a href="${pageContext.request.contextPath}/login" class="gc-auth-tab">Login</a>
            <a href="${pageContext.request.contextPath}/register" class="gc-auth-tab active">Register</a>
        </div>

        <div class="text-center mb-3">
            <h4 class="fw-bold text-dark mb-1">Create Account</h4>
            <p class="text-muted small mb-0">Join Classroom as a Student or Teacher.</p>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-danger alert-dismissible fade show small rounded-3" role="alert">
                <i class="bi bi-exclamation-triangle-fill me-1"></i> ${error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <form:form modelAttribute="userObj" action="${pageContext.request.contextPath}/register" method="post" cssClass="needs-validation" novalidate="true">
            <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
            <form:hidden path="role" value="STUDENT" />

            <div class="mb-3">
                <div class="input-group">
                    <span class="input-group-text bg-light border-end-0 text-muted"><i class="bi bi-person"></i></span>
                    <form:input path="name" class="form-control border-start-0 ps-1" placeholder="Full Name" minlength="2" maxlength="100" required="required" />
                    <div class="invalid-feedback">Please enter your full name (2–100 characters).</div>
                </div>
                <form:errors path="name" cssClass="text-danger small d-block mt-1" />
            </div>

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
                    <form:password path="password" id="registerPassword" class="form-control border-start-0 border-end-0 ps-1" placeholder="Password (min 6 characters)" minlength="6" required="required" />
                    <button class="btn btn-light border border-start-0 text-muted" type="button" data-toggle-password="registerPassword" title="Show/Hide Password">
                        <i class="bi bi-eye"></i>
                    </button>
                    <div class="invalid-feedback">Password must be at least 6 characters.</div>
                </div>
                <form:errors path="password" cssClass="text-danger small d-block mt-1" />
            </div>

            <!-- Account Type: Student or Teacher -->
            <div class="mb-3">
                <label class="form-label small fw-semibold text-secondary mb-1">Account Type</label>
                <div class="d-flex gap-2">
                    <input type="radio" class="btn-check" name="accountType" id="typeStudent" value="STUDENT" ${accountType != 'TEACHER' ? 'checked' : ''}>
                    <label class="btn btn-sm btn-outline-success flex-fill" for="typeStudent">
                        <i class="bi bi-mortarboard me-1"></i> Student
                    </label>

                    <input type="radio" class="btn-check" name="accountType" id="typeTeacher" value="TEACHER" ${accountType == 'TEACHER' ? 'checked' : ''}>
                    <label class="btn btn-sm btn-outline-primary flex-fill" for="typeTeacher">
                        <i class="bi bi-person-badge me-1"></i> Teacher
                    </label>
                </div>
            </div>

            <div class="mb-3">
                <form:textarea path="bio" class="form-control" rows="2" placeholder="Short bio or headline (optional)" />
            </div>

            <div class="d-grid mb-3">
                <button type="submit" class="btn gc-btn-primary py-2">Create Account</button>
            </div>
        </form:form>

        <p class="text-center small text-muted mb-0">
            Already have an account?
            <a href="${pageContext.request.contextPath}/login" class="text-success fw-semibold text-decoration-none">Login here</a>
        </p>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
