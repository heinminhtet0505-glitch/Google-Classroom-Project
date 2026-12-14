<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Assignments - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="${not empty classroom ? '/classroom/stream/' += classroom.id : '/dashboard'}" />
        <c:set var="topBackLabel" value="${not empty classroom ? 'Back to Class' : 'Back to Home'}" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <div class="d-flex flex-wrap align-items-center justify-content-between gap-3 mb-4">
                <div>
                    <h3 class="fw-bold text-dark mb-1">Assignments</h3>
                    <p class="text-muted small mb-0">Track deadlines, instructions, and submissions</p>
                </div>

                <div class="d-flex align-items-center gap-2">
                    <form action="${pageContext.request.contextPath}/assignment/list" method="get">
                        <select name="classroomId" class="form-select form-select-sm rounded-pill" onchange="this.form.submit()">
                            <option value="">All Classes</option>
                            <c:forEach var="c" items="${classrooms}">
                                <option value="${c.id}" ${c.id == selectedClassroomId ? 'selected' : ''}>${c.className}</option>
                            </c:forEach>
                        </select>
                    </form>

                    <c:if test="${sessionScope.userRole == 'STUDENT'}">
                        <a href="${pageContext.request.contextPath}/submission/list" class="btn btn-sm gc-btn-outline">
                            <i class="bi bi-cloud-check me-1"></i> My Submissions
                        </a>
                    </c:if>

                    <c:if test="${sessionScope.userRole == 'TEACHER'}">
                        <a href="${pageContext.request.contextPath}/assignment/create${not empty selectedClassroomId ? '?classroomId=' += selectedClassroomId : ''}" class="btn btn-sm gc-btn-primary">
                            <i class="bi bi-plus-lg me-1"></i> Create Assignment
                        </a>
                    </c:if>
                </div>
            </div>

            <c:choose>
                <c:when test="${not empty assignList}">
                    <c:forEach var="a" items="${assignList}" varStatus="loop">
                        <c:set var="st" value="${statusMap[a.id]}" />
                        <div class="gc-list-row">
                            <div class="d-flex align-items-center gap-3 min-w-0">
                                <div class="rounded-3 d-flex align-items-center justify-content-center flex-shrink-0"
                                     style="width: 48px; height: 48px; background: ${loop.index % 3 == 0 ? '#fef3c7' : (loop.index % 3 == 1 ? '#dbeafe' : '#f3e8ff')}; color: ${loop.index % 3 == 0 ? '#d97706' : (loop.index % 3 == 1 ? '#2563eb' : '#9333ea')};">
                                    <i class="bi bi-file-earmark-text fs-5"></i>
                                </div>
                                <div class="min-w-0">
                                    <c:choose>
                                        <c:when test="${sessionScope.userRole == 'STUDENT'}">
                                            <a href="${pageContext.request.contextPath}/submission/submit/${a.id}" class="fw-bold text-dark text-decoration-none d-block text-truncate">${a.title}</a>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="fw-bold text-dark">${a.title}</div>
                                        </c:otherwise>
                                    </c:choose>
                                    <div class="text-muted small">
                                        <span class="fw-medium text-success">${not empty a.className ? a.className : 'Class'}</span>
                                        <c:if test="${not empty a.dueDate}"> &bull; Due: ${a.dueDate}</c:if>
                                        <c:if test="${not empty a.points}"> &bull; ${a.points} points</c:if>
                                    </div>
                                </div>
                            </div>

                            <div class="d-flex align-items-center gap-2 flex-shrink-0">
                                <c:choose>
                                    <c:when test="${sessionScope.userRole == 'STUDENT'}">
                                        <span class="gc-status-pill ${st == 'Graded' ? 'gc-status-graded' : (st == 'Submitted' ? 'gc-status-submitted' : (st == 'Past Due' or st == 'Closed' or st == 'Late' ? 'gc-status-pastdue' : 'gc-status-upcoming'))}">
                                            ${not empty st ? st : 'Upcoming'}
                                        </span>
                                        <a href="${pageContext.request.contextPath}/submission/submit/${a.id}" class="btn btn-sm ${st == 'Submitted' or st == 'Late' or st == 'Graded' or st == 'Closed' ? 'gc-btn-outline' : 'gc-btn-primary'}">
                                            ${st == 'Graded' ? 'View Grade' : (st == 'Closed' ? 'Closed' : (st == 'Submitted' or st == 'Late' ? 'Resubmit' : 'Submit'))}
                                        </a>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="gc-status-pill ${a.status == 'DRAFT' ? 'gc-status-draft' : 'gc-status-posted'}">
                                            ${a.status == 'DRAFT' ? 'Draft' : 'Posted'}
                                        </span>
                                        <span class="gc-status-pill gc-status-upcoming">
                                            ${submissionCountMap[a.id]} Submitted
                                        </span>
                                        <a href="${pageContext.request.contextPath}/submission/list?assignmentId=${a.id}" class="btn btn-sm gc-btn-outline">
                                            Review
                                        </a>
                                        <a href="${pageContext.request.contextPath}/assignment/getbyid/${a.id}" class="btn btn-sm btn-light border rounded-circle" title="Edit">
                                            <i class="bi bi-pencil"></i>
                                        </a>
                                        <a href="${pageContext.request.contextPath}/assignment/delete/${a.id}" class="btn btn-sm btn-light border rounded-circle text-danger" title="Delete" data-confirm="Delete assignment '${a.title}'?">
                                            <i class="bi bi-trash"></i>
                                        </a>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <div class="gc-card p-5 text-center">
                        <i class="bi bi-journal-text text-success" style="font-size: 3rem;"></i>
                        <h5 class="fw-bold mt-3">No assignments found</h5>
                        <p class="text-muted small mb-3">Assignments posted for your classes will appear here.</p>
                        <c:if test="${sessionScope.userRole == 'TEACHER'}">
                            <a href="${pageContext.request.contextPath}/assignment/create" class="btn gc-btn-primary">
                                <i class="bi bi-plus-lg me-1"></i> Create Assignment
                            </a>
                        </c:if>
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
