<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Assignment Submitted - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="${not empty assignment and not empty assignment.classroomId ? '/classroom/classwork/' += assignment.classroomId : '/assignment/list'}" />
        <c:set var="topBackLabel" value="${not empty assignment and not empty assignment.classroomId ? 'Back to Class' : 'Back to Assignments'}" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <!-- Gradient Hero Banner -->
            <div class="gc-hero-banner-purple">
                <div class="d-flex align-items-center gap-3">
                    <div class="gc-hero-icon-box">
                        <i class="bi bi-clipboard-check"></i>
                    </div>
                    <div>
                        <h3 class="fw-bold mb-1 text-white">${assignment.title}</h3>
                        <div class="text-white-50 small">
                            <c:if test="${not empty assignment.className}">${assignment.className}</c:if>
                            <c:if test="${not empty assignment.teacherName}"> &bull; Teacher: ${assignment.teacherName}</c:if>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Centered Confirmation Card -->
            <div class="gc-card p-5 text-center mx-auto" style="max-width: 720px;">
                <div class="mb-4">
                    <span class="gc-confirm-circle">
                        <i class="bi bi-check-lg"></i>
                    </span>
                </div>

                <h3 class="fw-bold text-dark mb-2">Assignment Submitted!</h3>
                <p class="text-secondary mb-4">Your work has been successfully submitted to your teacher.</p>

                <div class="mb-4">
                    <div class="gc-submitted-pill w-100" style="max-width: 460px;">
                        <i class="bi bi-check-circle-fill"></i>
                        <span>Submitted on: ${not empty subObj.submittedAt ? fn:replace(subObj.submittedAt, 'T', ' at ') : 'Just now'}</span>
                    </div>
                    <c:if test="${subObj.status == 'LATE'}">
                        <div class="mt-2">
                            <span class="gc-status-pill gc-status-pastdue">Marked as LATE</span>
                        </div>
                    </c:if>
                </div>

                <div class="d-grid gap-2 mx-auto" style="max-width: 460px;">
                    <a href="${pageContext.request.contextPath}/submission/list" class="btn btn-outline-primary fw-semibold py-2">
                        <i class="bi bi-eye me-1"></i> View Submission
                    </a>
                    <c:if test="${not isLockedByGrade and not isLateBlocked}">
                        <a href="${pageContext.request.contextPath}/submission/submit/${assignment.id}" class="btn btn-sm btn-light border text-secondary py-2">
                            <i class="bi bi-arrow-repeat me-1"></i> Edit / Resubmit Work
                        </a>
                    </c:if>
                </div>

                <div class="mt-4">
                    <a href="${pageContext.request.contextPath}${not empty assignment.classroomId ? '/classroom/classwork/' += assignment.classroomId : '/assignment/list'}" class="text-primary small fw-semibold text-decoration-none">
                        <i class="bi bi-arrow-left me-1"></i> Back to Classwork
                    </a>
                </div>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
