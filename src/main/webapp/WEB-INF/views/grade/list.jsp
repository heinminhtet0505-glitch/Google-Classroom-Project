<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Grades - Classroom</title>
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

            <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                <div>
                    <h3 class="fw-bold text-dark mb-1">Grades</h3>
                    <p class="text-muted small mb-0">
                        <c:choose>
                            <c:when test="${sessionScope.userRole == 'TEACHER'}">Evaluate student submissions and manage gradebook scores</c:when>
                            <c:otherwise>View your assignment scores and instructor feedback</c:otherwise>
                        </c:choose>
                    </p>
                </div>

                <div class="d-flex align-items-center gap-2">
                    <form action="${pageContext.request.contextPath}/grade/list" method="get">
                        <select name="classroomId" class="form-select form-select-sm rounded-pill" onchange="this.form.submit()">
                            <option value="">All Classes</option>
                            <c:forEach var="c" items="${classrooms}">
                                <option value="${c.id}" ${c.id == selectedClassroomId ? 'selected' : ''}>${c.className}</option>
                            </c:forEach>
                        </select>
                    </form>
                    <c:if test="${sessionScope.userRole == 'TEACHER'}">
                        <a href="${pageContext.request.contextPath}/grade/create" class="btn btn-sm gc-btn-primary">
                            <i class="bi bi-plus-lg me-1"></i> Grade Submission
                        </a>
                    </c:if>
                </div>
            </div>

            <!-- Main Grades Table (Screen #9) -->
            <div class="gc-card overflow-hidden mb-4">
                <c:choose>
                    <c:when test="${not empty gradeList or not empty pendingSubmissions}">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light text-secondary small text-uppercase">
                                    <tr>
                                        <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                            <th class="ps-4">Student</th>
                                        </c:if>
                                        <th class="${sessionScope.userRole == 'STUDENT' ? 'ps-4' : ''}">Assignment</th>
                                        <th>Score</th>
                                        <th>Feedback</th>
                                        <th>Graded Date</th>
                                        <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                            <th class="text-end pe-4">Action</th>
                                        </c:if>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="g" items="${gradeList}">
                                        <tr>
                                            <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                                <td class="ps-4 fw-semibold text-dark">${not empty g.studentName ? g.studentName : 'Student'}</td>
                                            </c:if>
                                            <td class="${sessionScope.userRole == 'STUDENT' ? 'ps-4' : ''}">
                                                <div class="fw-semibold text-dark">${not empty g.assignmentTitle ? g.assignmentTitle : 'Assignment'}</div>
                                                <c:if test="${not empty g.className}">
                                                    <div class="text-muted" style="font-size: 0.76rem;">${g.className}</div>
                                                </c:if>
                                            </td>
                                            <td class="fw-bold text-success">
                                                ${g.score} / ${not empty g.maxPoints ? g.maxPoints : 100}
                                            </td>
                                            <td class="text-secondary">${not empty g.feedback ? g.feedback : '—'}</td>
                                            <td class="text-muted small">${g.gradedAt}</td>
                                            <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                                <td class="text-end pe-4">
                                                    <div class="d-inline-flex gap-1">
                                                        <a href="${pageContext.request.contextPath}/grade/getbyid/${g.id}" class="btn btn-sm gc-btn-outline">Edit</a>
                                                        <a href="${pageContext.request.contextPath}/grade/delete/${g.id}" class="btn btn-sm btn-light border text-danger" title="Delete Grade" data-confirm="Delete grade for '${g.studentName}'?">
                                                            <i class="bi bi-trash"></i>
                                                        </a>
                                                    </div>
                                                </td>
                                            </c:if>
                                        </tr>
                                    </c:forEach>

                                    <!-- Pending Submissions Rows -->
                                    <c:forEach var="ps" items="${pendingSubmissions}">
                                        <tr>
                                            <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                                <td class="ps-4 fw-semibold text-dark">${not empty ps.studentName ? ps.studentName : 'Student'}</td>
                                            </c:if>
                                            <td class="${sessionScope.userRole == 'STUDENT' ? 'ps-4' : ''}">
                                                <div class="fw-semibold text-dark">${not empty ps.assignmentTitle ? ps.assignmentTitle : 'Assignment'}</div>
                                                <c:if test="${not empty ps.className}">
                                                    <div class="text-muted" style="font-size: 0.76rem;">${ps.className}</div>
                                                </c:if>
                                            </td>
                                            <td class="text-muted">&mdash;</td>
                                            <td class="text-muted fst-italic">Pending...</td>
                                            <td class="text-muted">&mdash;</td>
                                            <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                                <td class="text-end pe-4">
                                                    <a href="${pageContext.request.contextPath}/grade/create?submissionId=${ps.id}" class="btn btn-sm gc-btn-primary">
                                                        Grade Now
                                                    </a>
                                                </td>
                                            </c:if>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="p-5 text-center">
                            <i class="bi bi-bar-chart-line text-success" style="font-size: 3rem;"></i>
                            <h5 class="fw-bold mt-3">No grades recorded yet</h5>
                            <p class="text-muted small mb-0">Grades and feedback will appear here once assignments are submitted and evaluated.</p>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
