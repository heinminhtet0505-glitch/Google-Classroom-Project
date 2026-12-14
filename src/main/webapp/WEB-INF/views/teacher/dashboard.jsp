<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Teacher Dashboard - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <!-- Welcome Hero Card -->
            <div class="gc-hero-card">
                <div>
                    <h2 class="fw-bold text-dark mb-1">Welcome, ${user.name}!</h2>
                    <p class="text-secondary mb-0">Manage your classes, assignments, and student grading activities.</p>
                </div>
                <div class="d-none d-md-block">
                    <svg width="160" height="110" viewBox="0 0 160 110" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                        <circle cx="80" cy="28" r="14" fill="#1e293b"/>
                        <path d="M52 78C52 61 64 50 80 50C96 50 108 61 108 78H52Z" fill="#16a34a"/>
                        <rect x="44" y="76" width="72" height="22" rx="6" fill="#cbd5e1"/>
                        <rect x="52" y="64" width="56" height="30" rx="4" fill="#0f172a"/>
                        <circle cx="80" cy="79" r="3" fill="#22c55e"/>
                    </svg>
                </div>
            </div>

            <!-- 3 KPI Stat Cards -->
            <div class="row g-4 mb-4">
                <div class="col-md-4">
                    <div class="gc-stat-card">
                        <div class="gc-stat-icon bg-success bg-opacity-10 text-success">
                            <i class="bi bi-people-fill"></i>
                        </div>
                        <div class="text-muted small fw-semibold mb-1">My Classes</div>
                        <div class="gc-stat-value">${totalClassesCount != null ? totalClassesCount : 0}</div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="gc-stat-card">
                        <div class="gc-stat-icon bg-primary bg-opacity-10 text-primary">
                            <i class="bi bi-file-earmark-text-fill"></i>
                        </div>
                        <div class="text-muted small fw-semibold mb-1">Assignments</div>
                        <div class="gc-stat-value">${totalAssignmentsCount != null ? totalAssignmentsCount : 0}</div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="gc-stat-card">
                        <div class="gc-stat-icon" style="background: #f3e8ff; color: #9333ea;">
                            <i class="bi bi-check-circle-fill"></i>
                        </div>
                        <div class="text-muted small fw-semibold mb-1">Pending Grading</div>
                        <div class="gc-stat-value">${pendingGradingCount != null ? pendingGradingCount : 0}</div>
                    </div>
                </div>
            </div>

            <!-- Quick Actions -->
            <h5 class="fw-bold text-dark mb-3">Quick Actions</h5>
            <div class="row g-3 mb-4">
                <div class="col-md-6">
                    <a href="${pageContext.request.contextPath}/classroom/create" class="btn gc-btn-primary w-100 py-3 d-flex align-items-center justify-content-center gap-2">
                        <i class="bi bi-plus-circle fs-5"></i>
                        <span>Create Class</span>
                    </a>
                </div>
                <div class="col-md-6">
                    <a href="${pageContext.request.contextPath}/classroom/calendar" class="btn gc-btn-outline w-100 py-3 d-flex align-items-center justify-content-center gap-2">
                        <i class="bi bi-calendar3 fs-5 text-secondary"></i>
                        <span>View Calendar</span>
                    </a>
                </div>
            </div>

            <!-- Teaching Classes Grid -->
            <c:if test="${totalPendingJoinRequests != null and totalPendingJoinRequests > 0}">
                <div class="alert alert-warning d-flex align-items-center justify-content-between rounded-3 mb-4 small" role="alert">
                    <div>
                        <i class="bi bi-hourglass-split me-2"></i>
                        <strong>${totalPendingJoinRequests}</strong> student join request${totalPendingJoinRequests > 1 ? 's' : ''} waiting for your approval.
                    </div>
                    <a href="${pageContext.request.contextPath}/enrollment/list" class="btn btn-sm btn-warning rounded-pill px-3 fw-semibold">Review Requests</a>
                </div>
            </c:if>
            <div class="d-flex align-items-center justify-content-between mb-3">
                <h5 class="fw-bold text-dark mb-0">Teaching Classes</h5>
                <a href="${pageContext.request.contextPath}/classroom/list" class="text-success fw-semibold text-decoration-none small">
                    Manage All <i class="bi bi-arrow-right ms-1"></i>
                </a>
            </div>

            <c:choose>
                <c:when test="${not empty teachingClasses}">
                    <div class="row g-4">
                        <c:forEach var="c" items="${teachingClasses}" varStatus="loop">
                            <c:set var="pendingCnt" value="${pendingCountByClass[c.id]}" />
                            <div class="col-md-6 col-lg-4">
                                <div class="gc-class-card">
                                    <div class="gc-class-banner" style="background: linear-gradient(135deg, ${not empty c.themeColor ? c.themeColor : '#16a34a'} 0%, #34d399 130%);">
                                        <span class="badge bg-white bg-opacity-25 text-white align-self-start rounded-pill px-2 py-1 small">
                                            Code: ${c.classCode}
                                        </span>
                                        <i class="bi bi-easel2 gc-class-banner-icon"></i>
                                    </div>
                                    <div class="gc-class-body">
                                        <h5 class="fw-bold text-dark mb-1 text-truncate">${c.className}</h5>
                                        <p class="text-muted small mb-3 text-truncate">
                                            ${not empty c.section ? c.section : 'Active Section'}
                                            <c:if test="${not empty c.subject}"> &bull; ${c.subject}</c:if>
                                        </p>
                                        <c:if test="${pendingCnt != null and pendingCnt > 0}">
                                            <div class="mb-2">
                                                <a href="${pageContext.request.contextPath}/classroom/people/${c.id}" class="badge bg-warning bg-opacity-25 text-dark text-decoration-none rounded-pill px-2 py-1">
                                                    <i class="bi bi-hourglass-split me-1"></i>${pendingCnt} pending approval
                                                </a>
                                            </div>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/classroom/stream/${c.id}" class="gc-go-btn mt-auto">
                                            Open Stream <i class="bi bi-arrow-right"></i>
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="gc-card p-5 text-center">
                        <i class="bi bi-easel2 text-success" style="font-size: 3rem;"></i>
                        <h5 class="fw-bold mt-3">No classes created yet</h5>
                        <p class="text-muted small mb-3">Create your first classroom to invite students and share assignments.</p>
                        <a href="${pageContext.request.contextPath}/classroom/create" class="btn gc-btn-primary">
                            <i class="bi bi-plus-lg me-1"></i> Create Class
                        </a>
                    </div>
                </c:otherwise>
            </c:choose>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
