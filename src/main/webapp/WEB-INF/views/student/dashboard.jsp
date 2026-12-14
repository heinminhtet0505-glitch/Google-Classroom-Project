<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Student Dashboard - Classroom</title>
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
                    <h2 class="fw-bold text-dark mb-1">Hello, ${user.name}!</h2>
                    <p class="text-secondary mb-3">Keep learning and achieve more.</p>
                    <div class="d-flex flex-wrap gap-2">
                        <a href="${pageContext.request.contextPath}/classroom/join" class="btn gc-btn-primary">
                            <i class="bi bi-plus-circle me-1"></i> Join Class
                        </a>
                        <a href="${pageContext.request.contextPath}/assignment/list" class="btn gc-btn-outline">
                            <i class="bi bi-journal-check me-1"></i> View Assignments
                        </a>
                        <a href="${pageContext.request.contextPath}/classroom/calendar" class="btn gc-btn-outline">
                            <i class="bi bi-calendar3 me-1"></i> View Calendar
                        </a>
                    </div>
                </div>
                <div class="d-none d-md-block">
                    <svg width="160" height="110" viewBox="0 0 160 110" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                        <circle cx="80" cy="30" r="18" fill="#16a34a" fill-opacity="0.18"/>
                        <circle cx="80" cy="28" r="12" fill="#334155"/>
                        <path d="M54 78C54 62 65 52 80 52C95 52 106 62 106 78H54Z" fill="#16a34a"/>
                        <rect x="44" y="76" width="72" height="22" rx="6" fill="#cbd5e1"/>
                        <rect x="52" y="64" width="56" height="30" rx="4" fill="#1e293b"/>
                        <circle cx="80" cy="79" r="3" fill="#22c55e"/>
                    </svg>
                </div>
            </div>

            <!-- My Classes Grid -->
            <div class="d-flex align-items-center justify-content-between mb-3">
                <h4 class="fw-bold text-dark mb-0">My Classes</h4>
                <a href="${pageContext.request.contextPath}/classroom/list" class="text-success fw-semibold text-decoration-none small">
                    View All <i class="bi bi-arrow-right ms-1"></i>
                </a>
            </div>

            <c:choose>
                <c:when test="${not empty enrolledClasses}">
                    <div class="row g-4 mb-4">
                        <c:forEach var="c" items="${enrolledClasses}" varStatus="loop">
                            <div class="col-md-6 col-lg-4">
                                <div class="gc-class-card">
                                    <div class="gc-class-banner" style="background: linear-gradient(135deg, ${not empty c.themeColor ? c.themeColor : (loop.index % 3 == 0 ? '#16a34a' : (loop.index % 3 == 1 ? '#6366f1' : '#0ea5e9'))} 0%, #34d399 130%);">
                                        <span class="badge bg-white bg-opacity-25 text-white align-self-start rounded-pill px-2 py-1 small">
                                            ${c.classCode}
                                        </span>
                                        <i class="bi bi-book-half gc-class-banner-icon"></i>
                                    </div>
                                    <div class="gc-class-body">
                                        <h5 class="fw-bold text-dark mb-1 text-truncate">${c.className}</h5>
                                        <p class="text-muted small mb-2 text-truncate">
                                            <c:choose>
                                                <c:when test="${not empty c.subject}">${c.subject}</c:when>
                                                <c:when test="${not empty c.section}">${c.section}</c:when>
                                                <c:otherwise>Active Course</c:otherwise>
                                            </c:choose>
                                        </p>
                                        <p class="text-secondary small mb-3">
                                            <i class="bi bi-person me-1"></i> Teacher: ${not empty c.teacherName ? c.teacherName : 'Instructor'}
                                        </p>
                                        <a href="${pageContext.request.contextPath}/classroom/stream/${c.id}" class="gc-go-btn mt-auto">
                                            Go to Class <i class="bi bi-arrow-right"></i>
                                        </a>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="gc-card p-5 text-center mb-4">
                        <i class="bi bi-journal-plus text-success" style="font-size: 3rem;"></i>
                        <h5 class="fw-bold mt-3">No enrolled classes yet</h5>
                        <p class="text-muted small mb-3">Enter a class code provided by your teacher to request to join. Teacher approval is required before entering.</p>
                        <a href="${pageContext.request.contextPath}/classroom/join" class="btn gc-btn-primary">
                            <i class="bi bi-box-arrow-in-right me-1"></i> Join a Classroom
                        </a>
                    </div>
                </c:otherwise>
            </c:choose>

            <c:if test="${not empty pendingJoinRequests}">
                <div class="gc-card p-4 mb-4">
                    <div class="d-flex align-items-center justify-content-between mb-2">
                        <h6 class="fw-bold text-dark mb-0">
                            <i class="bi bi-hourglass-split text-warning me-2"></i>Pending Join Requests
                        </h6>
                        <a href="${pageContext.request.contextPath}/classroom/list" class="small text-success fw-semibold text-decoration-none">Manage</a>
                    </div>
                    <c:forEach var="req" items="${pendingJoinRequests}">
                        <div class="border rounded-3 px-3 py-2 mb-2 bg-light d-flex flex-wrap justify-content-between align-items-center gap-2">
                            <div>
                                <div class="fw-semibold small text-dark">${not empty req.className ? req.className : 'Classroom'}</div>
                                <div class="text-muted" style="font-size: 0.76rem;">Code: <code>${req.classCode}</code></div>
                            </div>
                            <div class="d-flex align-items-center gap-2">
                                <span class="badge ${req.status == 'REJECTED' ? 'bg-danger bg-opacity-10 text-danger' : 'bg-warning bg-opacity-10 text-warning'} rounded-pill px-2 py-1">
                                    ${req.status == 'REJECTED' ? 'Declined' : 'Awaiting Teacher Approval'}
                                </span>
                                <form action="${pageContext.request.contextPath}/enrollment/cancel/${req.id}" method="post" class="d-inline">
                                    <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                    <button type="submit" class="btn btn-sm btn-outline-secondary rounded-pill px-2 py-0" style="font-size: 0.75rem;">
                                        ${req.status == 'REJECTED' ? 'Dismiss' : 'Cancel'}
                                    </button>
                                </form>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </c:if>

            <!-- Upcoming Assignments Summary -->
            <c:if test="${not empty upcomingAssignments}">
                <div class="d-flex align-items-center justify-content-between mb-3 mt-4">
                    <h5 class="fw-bold text-dark mb-0">Upcoming Assignments</h5>
                    <a href="${pageContext.request.contextPath}/assignment/list" class="text-success fw-semibold text-decoration-none small">
                        All Assignments <i class="bi bi-arrow-right ms-1"></i>
                    </a>
                </div>
                <c:forEach var="a" items="${upcomingAssignments}" begin="0" end="2">
                    <c:set var="st" value="${assignmentStatusMap[a.id]}" />
                    <div class="gc-list-row">
                        <div class="d-flex align-items-center gap-3">
                            <div class="rounded-3 bg-warning bg-opacity-10 text-warning d-flex align-items-center justify-content-center" style="width: 44px; height: 44px;">
                                <i class="bi bi-file-earmark-text fs-5"></i>
                            </div>
                            <div>
                                <a href="${pageContext.request.contextPath}/submission/submit/${a.id}" class="fw-bold text-dark text-decoration-none">${a.title}</a>
                                <div class="text-muted small">
                                    ${not empty a.className ? a.className : 'Class'} &bull;
                                    <c:choose>
                                        <c:when test="${not empty a.dueDate}">Due: ${a.dueDate}</c:when>
                                        <c:otherwise>No due date</c:otherwise>
                                    </c:choose>
                                    &bull; ${a.points} points
                                </div>
                            </div>
                        </div>
                        <div class="d-flex align-items-center gap-2 flex-shrink-0">
                            <span class="gc-status-pill ${st == 'Graded' ? 'gc-status-graded' : (st == 'Submitted' ? 'gc-status-submitted' : (st == 'Past Due' or st == 'Closed' or st == 'Late' ? 'gc-status-pastdue' : 'gc-status-upcoming'))}">
                                ${not empty st ? st : 'Upcoming'}
                            </span>
                            <a href="${pageContext.request.contextPath}/submission/submit/${a.id}" class="btn btn-sm ${st == 'Submitted' or st == 'Late' or st == 'Graded' or st == 'Closed' ? 'gc-btn-outline' : 'gc-btn-primary'}">
                                ${st == 'Graded' ? 'View Grade' : (st == 'Closed' ? 'Closed' : (st == 'Submitted' or st == 'Late' ? 'Resubmit' : 'Submit'))}
                            </a>
                        </div>
                    </div>
                </c:forEach>
            </c:if>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
