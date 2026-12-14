<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Enrollment List - Classroom System</title>
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        body {
            background-color: #f8f9fa;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            min-height: 100vh;
        }
        .table-card {
            border: none;
            border-radius: 1rem;
            box-shadow: 0 4px 16px rgba(0, 0, 0, 0.05);
            background: #ffffff;
            overflow: hidden;
        }
        .table > :not(caption) > * > * {
            padding: 1rem 1rem;
            vertical-align: middle;
        }
        .code-badge {
            font-family: monospace;
            background: #e8f0fe;
            color: #1a73e8;
            padding: 0.25rem 0.5rem;
            border-radius: 0.25rem;
            font-weight: 600;
        }
    </style>
</head>
<body>

    <!-- Simple Navbar -->
    <nav class="navbar navbar-dark bg-dark px-3 mb-4 shadow-sm">
        <div class="container-fluid">
            <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">
                <i class="bi bi-mortarboard-fill text-warning me-2"></i> Classroom
            </a>
            <div class="d-flex align-items-center gap-2">
                <a href="${pageContext.request.contextPath}/classroom/list" class="btn btn-outline-light btn-sm rounded-pill px-3">
                    <i class="bi bi-grid-3x3-gap me-1"></i> Class List
                </a>
                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-light btn-sm rounded-pill px-3">
                    <i class="bi bi-house-door me-1"></i> Dashboard
                </a>
            </div>
        </div>
    </nav>

    <div class="container py-4">

        <!-- Page Header -->
        <div class="d-flex flex-wrap align-items-center justify-content-between mb-4">
            <div>
                <h3 class="fw-bold text-dark mb-1">
                    <i class="bi bi-people-fill text-primary me-2"></i>
                    <c:choose>
                        <c:when test="${not empty classroom}">
                            Students Enrolled in "${classroom.className}"
                        </c:when>
                        <c:otherwise>
                            Class Enrollment List
                        </c:otherwise>
                    </c:choose>
                </h3>
                <c:if test="${not empty classroom}">
                    <p class="text-muted mb-0">Class Code: <span class="code-badge">${classroom.classCode}</span> | Section: ${classroom.section}</p>
                </c:if>
            </div>
            <div class="mt-2 mt-sm-0">
                <c:if test="${not empty classroom}">
                    <a href="${pageContext.request.contextPath}/enrollment/list" class="btn btn-outline-secondary btn-sm rounded-pill px-3">
                        <i class="bi bi-list-ul me-1"></i> View All Enrollments
                    </a>
                </c:if>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

        <c:if test="${sessionScope.userRole == 'TEACHER' and not empty pendingList}">
            <div class="card table-card mb-4">
                <div class="card-header bg-warning bg-opacity-10 border-0 py-3 px-4 d-flex justify-content-between align-items-center">
                    <h5 class="fw-bold text-dark mb-0">
                        <i class="bi bi-hourglass-split text-warning me-2"></i>Pending Join Requests
                    </h5>
                    <span class="badge bg-warning text-dark rounded-pill px-3">${pendingList.size()} pending</span>
                </div>
                <div class="card-body p-0">
                    <div class="table-responsive">
                        <table class="table table-hover align-middle mb-0">
                            <thead class="table-light text-secondary small text-uppercase">
                                <tr>
                                    <th class="ps-4">Student</th>
                                    <th>Classroom</th>
                                    <th>Class Code</th>
                                    <th>Requested</th>
                                    <th class="text-end pe-4">Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="pe" items="${pendingList}">
                                    <tr>
                                        <td class="ps-4">
                                            <div class="fw-bold text-dark">${not empty pe.studentName ? pe.studentName : 'Student ID: ' += pe.studentId}</div>
                                            <c:if test="${not empty pe.studentEmail}">
                                                <div class="small text-muted">${pe.studentEmail}</div>
                                            </c:if>
                                        </td>
                                        <td><span class="fw-semibold text-secondary">${pe.className}</span></td>
                                        <td><span class="code-badge">${pe.classCode}</span></td>
                                        <td class="text-muted small">${pe.joinedAt}</td>
                                        <td class="text-end pe-4">
                                            <form action="${pageContext.request.contextPath}/enrollment/approve/${pe.id}" method="post" class="d-inline">
                                                <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                                <input type="hidden" name="redirectTo" value="list" />
                                                <button type="submit" class="btn btn-success btn-sm rounded-pill px-3">
                                                    <i class="bi bi-check-lg me-1"></i> Approve
                                                </button>
                                            </form>
                                            <form action="${pageContext.request.contextPath}/enrollment/reject/${pe.id}" method="post" class="d-inline" onsubmit="return confirm('Decline join request from this student?');">
                                                <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                                <input type="hidden" name="redirectTo" value="list" />
                                                <button type="submit" class="btn btn-outline-danger btn-sm rounded-pill px-3">
                                                    Decline
                                                </button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </c:if>

        <!-- Enrollment Table Card -->
        <div class="card table-card">
            <div class="card-body p-0">
                <c:choose>
                    <c:when test="${not empty enrollList}">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light text-secondary small text-uppercase">
                                    <tr>
                                        <th style="width: 60px;" class="ps-4">#</th>
                                        <th>Student</th>
                                        <th>Classroom</th>
                                        <th>Class Code</th>
                                        <th>Status</th>
                                        <th>Joined Date</th>
                                        <th class="text-end pe-4">Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="e" items="${enrollList}" varStatus="status">
                                        <tr>
                                            <td class="ps-4 text-muted fw-semibold">${status.count}</td>
                                            <td>
                                                <div class="d-flex align-items-center">
                                                    <div class="rounded-circle bg-primary bg-opacity-10 text-primary d-flex align-items-center justify-content-center me-3" style="width: 40px; height: 40px;">
                                                        <i class="bi bi-person-fill fs-5"></i>
                                                    </div>
                                                    <div>
                                                        <div class="fw-bold text-dark">${not empty e.studentName ? e.studentName : 'Student ID: ' += e.studentId}</div>
                                                        <c:if test="${not empty e.studentEmail}">
                                                            <div class="small text-muted">${e.studentEmail}</div>
                                                        </c:if>
                                                    </div>
                                                </div>
                                            </td>
                                            <td>
                                                <span class="fw-semibold text-secondary">
                                                    ${not empty e.className ? e.className : 'Class ID: ' += e.classroomId}
                                                </span>
                                            </td>
                                            <td>
                                                <c:if test="${not empty e.classCode}">
                                                    <span class="code-badge">${e.classCode}</span>
                                                </c:if>
                                            </td>
                                            <td>
                                                <span class="badge ${e.status == 'PENDING' ? 'bg-warning text-dark' : (e.status == 'REJECTED' ? 'bg-danger' : 'bg-success')} rounded-pill">
                                                    ${not empty e.status ? e.status : 'APPROVED'}
                                                </span>
                                            </td>
                                            <td class="text-muted small">
                                                <i class="bi bi-clock me-1"></i> ${e.joinedAt}
                                            </td>
                                            <td class="text-end pe-4">
                                                <a href="${pageContext.request.contextPath}/enrollment/delete/${e.id}" class="btn btn-outline-danger btn-sm rounded-pill px-3" onclick="return confirm('Remove this student from class?');">
                                                    <i class="bi bi-trash me-1"></i> Remove
                                                </a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="text-center p-5">
                            <i class="bi bi-people text-muted" style="font-size: 3.5rem;"></i>
                            <h5 class="fw-bold text-dark mt-3">No enrollments yet</h5>
                            <p class="text-muted small mb-3">No students have joined this classroom yet. Share the class code with students.</p>
                            <a href="${pageContext.request.contextPath}/classroom/list" class="btn btn-outline-primary btn-sm rounded-pill px-3">
                                Back to Classrooms
                            </a>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

    </div>

    <!-- Bootstrap 5 JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
