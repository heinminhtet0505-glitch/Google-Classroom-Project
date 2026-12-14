<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Access Denied - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body class="gc-auth-body">
    <div class="gc-card p-5 text-center" style="max-width: 480px; width: 100%;">
        <div class="gc-stat-icon bg-danger bg-opacity-10 text-danger mx-auto mb-3" style="width: 72px; height: 72px; font-size: 2rem;">
            <i class="bi bi-shield-lock-fill"></i>
        </div>
        <h3 class="fw-bold text-dark mb-2">Access Denied</h3>
        <p class="text-secondary small mb-4">
            <c:choose>
                <c:when test="${not empty deniedReason}">${deniedReason}</c:when>
                <c:otherwise>You do not have permission to access this resource.</c:otherwise>
            </c:choose>
            <c:if test="${not empty sessionScope.userRole}">
                <br><span class="badge bg-light text-dark border mt-2">Current Role: ${sessionScope.userRole}</span>
            </c:if>
        </p>
        <div class="d-flex justify-content-center gap-2">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn gc-btn-primary">Return to Home</a>
            <a href="javascript:history.back()" class="btn gc-btn-outline">Go Back</a>
        </div>
    </div>
</body>
</html>
