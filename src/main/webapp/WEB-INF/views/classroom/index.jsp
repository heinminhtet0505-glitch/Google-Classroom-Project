<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>${sessionScope.userRole == 'TEACHER' ? 'Teaching Classes' : 'Enrolled Classes'} - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
                <div>
                    <h3 class="fw-bold text-dark mb-1">
                        <c:choose>
                            <c:when test="${sessionScope.userRole == 'TEACHER'}">Teaching Classes</c:when>
                            <c:otherwise>My Enrolled Classes</c:otherwise>
                        </c:choose>
                    </h3>
                    <p class="text-muted small mb-0">
                        <c:choose>
                            <c:when test="${sessionScope.userRole == 'TEACHER'}">Create classes, share class codes, post classwork, and manage enrolled students</c:when>
                            <c:otherwise>Access your enrolled courses, stream posts, classwork, and grades</c:otherwise>
                        </c:choose>
                    </p>
                </div>
                <div class="d-flex gap-2">
                    <c:choose>
                        <c:when test="${sessionScope.userRole == 'TEACHER'}">
                            <a href="${pageContext.request.contextPath}/classroom/create" class="btn gc-btn-primary">
                                <i class="bi bi-plus-lg me-1"></i> Create Class
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/classroom/join" class="btn gc-btn-primary">
                                <i class="bi bi-box-arrow-in-right me-1"></i> Join Class
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <c:choose>
                <c:when test="${sessionScope.userRole == 'TEACHER'}">
                    <c:if test="${totalPendingJoinRequests != null and totalPendingJoinRequests > 0}">
                        <div class="alert alert-warning d-flex align-items-center justify-content-between rounded-3 mb-4 small" role="alert">
                            <div>
                                <i class="bi bi-hourglass-split me-2"></i>
                                You have <strong>${totalPendingJoinRequests}</strong> pending student join request${totalPendingJoinRequests > 1 ? 's' : ''} awaiting your approval. Open a classroom's <strong>People</strong> tab to approve or decline.
                            </div>
                        </div>
                    </c:if>
                    <c:choose>
                        <c:when test="${not empty teachingClasses}">
                            <div class="d-flex align-items-center justify-content-between mb-3">
                                <h5 class="fw-bold text-dark mb-0">
                                    <i class="bi bi-easel2-fill text-success me-2"></i>Your Classrooms
                                </h5>
                                <span class="badge bg-success bg-opacity-10 text-success rounded-pill px-3 py-2">${teachingClasses.size()} Classes</span>
                            </div>

                            <div class="row g-4 mb-5">
                                <c:forEach var="c" items="${teachingClasses}">
                                    <c:set var="pendingCnt" value="${pendingCountByClass[c.id]}" />
                                    <div class="col-12 col-md-6 col-lg-4">
                                        <div class="gc-class-card">
                                            <div class="gc-class-banner" style="background: linear-gradient(135deg, ${not empty c.themeColor ? c.themeColor : '#16a34a'} 0%, #34d399 140%);">
                                                <div class="d-flex justify-content-between align-items-center">
                                                    <span class="badge bg-white bg-opacity-25 text-white rounded-pill px-2 py-1 small">
                                                        Code: ${c.classCode}
                                                    </span>
                                                    <div class="d-flex gap-1">
                                                        <a href="${pageContext.request.contextPath}/classroom/getbyid/${c.id}" class="btn btn-sm btn-light border-0 text-dark rounded-circle" title="Edit Class">
                                                            <i class="bi bi-pencil"></i>
                                                        </a>
                                                        <a href="${pageContext.request.contextPath}/classroom/delete/${c.id}" class="btn btn-sm btn-light border-0 text-danger rounded-circle" title="Delete Class" data-confirm="Delete classroom '${c.className}'? All classwork and enrollments inside it will be removed.">
                                                            <i class="bi bi-trash"></i>
                                                        </a>
                                                    </div>
                                                </div>
                                                <i class="bi bi-book-half gc-class-banner-icon"></i>
                                            </div>
                                            <div class="gc-class-body">
                                                <h5 class="fw-bold text-dark mb-1 text-truncate">${c.className}</h5>
                                                <p class="text-muted small mb-2 text-truncate">
                                                    ${not empty c.section ? c.section : 'Active Section'}
                                                    <c:if test="${not empty c.subject}"> &bull; ${c.subject}</c:if>
                                                </p>
                                                <c:if test="${not empty c.room}">
                                                    <p class="text-secondary small mb-3"><i class="bi bi-geo-alt me-1"></i>${c.room}</p>
                                                </c:if>
                                                <c:if test="${pendingCnt != null and pendingCnt > 0}">
                                                    <div class="mb-2">
                                                        <a href="${pageContext.request.contextPath}/classroom/people/${c.id}" class="badge bg-warning bg-opacity-25 text-dark text-decoration-none rounded-pill px-2 py-1">
                                                            <i class="bi bi-hourglass-split me-1"></i>${pendingCnt} pending approval
                                                        </a>
                                                    </div>
                                                </c:if>
                                                <div class="d-flex gap-2 mt-auto pt-2">
                                                    <a href="${pageContext.request.contextPath}/classroom/stream/${c.id}" class="gc-go-btn flex-grow-1">
                                                        Manage Class <i class="bi bi-arrow-right"></i>
                                                    </a>
                                                    <a href="${pageContext.request.contextPath}/classroom/people/${c.id}" class="btn btn-light border rounded-3 position-relative" title="Students &amp; Enrollment">
                                                        <i class="bi bi-people"></i>
                                                        <c:if test="${pendingCnt != null and pendingCnt > 0}">
                                                            <span class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-warning text-dark">${pendingCnt}</span>
                                                        </c:if>
                                                    </a>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="gc-card p-5 text-center my-4">
                                <i class="bi bi-easel2 text-success" style="font-size: 3.5rem;"></i>
                                <h4 class="fw-bold mt-3">No teaching classrooms yet</h4>
                                <p class="text-muted mx-auto mb-4" style="max-width: 440px;">
                                    Create your first classroom to post announcements, assignments, and invite students with a class code.
                                </p>
                                <a href="${pageContext.request.contextPath}/classroom/create" class="btn gc-btn-primary">
                                    <i class="bi bi-plus-lg me-1"></i> Create Class
                                </a>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </c:when>

                <c:otherwise>
                    <c:choose>
                        <c:when test="${not empty enrolledClasses}">
                            <div class="d-flex align-items-center justify-content-between mb-3">
                                <h5 class="fw-bold text-dark mb-0">
                                    <i class="bi bi-backpack-fill text-primary me-2"></i>Enrolled Courses
                                </h5>
                                <span class="badge bg-primary bg-opacity-10 text-primary rounded-pill px-3 py-2">${enrolledClasses.size()} Classes</span>
                            </div>

                            <div class="row g-4 mb-5">
                                <c:forEach var="c" items="${enrolledClasses}" varStatus="loop">
                                    <div class="col-12 col-md-6 col-lg-4">
                                        <div class="gc-class-card">
                                            <div class="gc-class-banner" style="background: linear-gradient(135deg, ${not empty c.themeColor ? c.themeColor : (loop.index % 2 == 0 ? '#16a34a' : '#6366f1')} 0%, #34d399 140%);">
                                                <span class="badge bg-white bg-opacity-25 text-white align-self-start rounded-pill px-2 py-1 small">
                                                    ${c.classCode}
                                                </span>
                                                <i class="bi bi-mortarboard gc-class-banner-icon"></i>
                                            </div>
                                            <div class="gc-class-body">
                                                <h5 class="fw-bold text-dark mb-1 text-truncate">${c.className}</h5>
                                                <p class="text-muted small mb-2 text-truncate">
                                                    ${not empty c.subject ? c.subject : c.section}
                                                </p>
                                                <p class="text-secondary small mb-3">
                                                    <i class="bi bi-person me-1"></i> Teacher: ${not empty c.teacherName ? c.teacherName : 'Instructor'}
                                                </p>
                                                <a href="${pageContext.request.contextPath}/classroom/stream/${c.id}" class="gc-go-btn mt-auto">
                                                    Open Classroom <i class="bi bi-arrow-right"></i>
                                                </a>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="gc-card p-5 text-center my-4">
                                <i class="bi bi-journal-bookmark text-success" style="font-size: 3.5rem;"></i>
                                <h4 class="fw-bold mt-3">No enrolled classrooms yet</h4>
                                <p class="text-muted mx-auto mb-4" style="max-width: 440px;">
                                    Enter the class code shared by your teacher to send a join request. Once your teacher approves it, the class will appear here.
                                </p>
                                <a href="${pageContext.request.contextPath}/classroom/join" class="btn gc-btn-primary">
                                    <i class="bi bi-box-arrow-in-right me-1"></i> Join Class
                                </a>
                            </div>
                        </c:otherwise>
                    </c:choose>

                    <c:if test="${not empty pendingJoinRequests}">
                        <div class="gc-card p-4 mt-2">
                            <div class="d-flex align-items-center justify-content-between border-bottom pb-2 mb-3">
                                <h5 class="fw-bold text-dark mb-0">
                                    <i class="bi bi-hourglass-split text-warning me-2"></i>Join Requests
                                </h5>
                                <span class="badge bg-warning bg-opacity-10 text-warning rounded-pill px-3 py-1">
                                    ${pendingJoinRequests.size()} request${pendingJoinRequests.size() > 1 ? 's' : ''}
                                </span>
                            </div>
                            <div class="list-group list-group-flush">
                                <c:forEach var="req" items="${pendingJoinRequests}">
                                    <div class="list-group-item px-0 py-3 d-flex flex-wrap justify-content-between align-items-center gap-2">
                                        <div>
                                            <div class="fw-semibold text-dark">${not empty req.className ? req.className : 'Classroom'}</div>
                                            <div class="text-muted small">
                                                Code: <code>${req.classCode}</code> &bull; Requested: ${req.joinedAt}
                                            </div>
                                        </div>
                                        <div class="d-flex align-items-center gap-2">
                                            <c:choose>
                                                <c:when test="${req.status == 'REJECTED'}">
                                                    <span class="badge bg-danger bg-opacity-10 text-danger rounded-pill px-3 py-2">Declined by Teacher</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-warning bg-opacity-10 text-warning rounded-pill px-3 py-2">Pending Teacher Approval</span>
                                                </c:otherwise>
                                            </c:choose>
                                            <form action="${pageContext.request.contextPath}/enrollment/cancel/${req.id}" method="post" class="d-inline" data-confirm="${req.status == 'REJECTED' ? 'Dismiss this declined request?' : 'Cancel your join request for this classroom?'}">
                                                <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                                <button type="submit" class="btn btn-sm btn-outline-secondary rounded-pill px-3">
                                                    ${req.status == 'REJECTED' ? 'Dismiss' : 'Cancel'}
                                                </button>
                                            </form>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
