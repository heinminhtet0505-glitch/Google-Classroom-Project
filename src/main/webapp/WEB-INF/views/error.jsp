<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Error - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body class="gc-auth-body">
    <div class="gc-card p-5 text-center" style="max-width: 520px; width: 100%;">
        <div class="gc-stat-icon bg-warning bg-opacity-10 text-warning mx-auto mb-3" style="width: 72px; height: 72px; font-size: 2rem;">
            <i class="bi bi-exclamation-triangle-fill"></i>
        </div>
        <h3 class="fw-bold text-dark mb-2">Something Went Wrong</h3>
        <p class="text-secondary small mb-3">An unexpected error occurred while processing your request.</p>
        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger py-2 px-3 small text-start mb-4">
                <strong>Details:</strong> ${errorMessage}
            </div>
        </c:if>
        <div class="d-flex justify-content-center gap-2">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn gc-btn-primary">Return to Home</a>
            <a href="javascript:history.back()" class="btn gc-btn-outline">Go Back</a>
        </div>
    </div>
</body>
</html>
