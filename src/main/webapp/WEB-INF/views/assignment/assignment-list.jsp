<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Assignments - Classroom System</title>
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
        .assignment-card {
            border: 1px solid #e0e0e0;
            border-radius: 0.75rem;
            background: #ffffff;
            transition: all 0.2s ease-in-out;
            padding: 1.5rem;
            margin-bottom: 1.25rem;
        }
        .assignment-card:hover {
            box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
            border-color: #ef4444;
        }
    </style>
</head>
<body>

    <!-- Top Navigation Bar -->
    <nav class="navbar navbar-dark bg-dark px-3 mb-4 shadow-sm">
        <div class="container-fluid">
            <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">
                <i class="bi bi-mortarboard-fill text-warning me-2"></i> Classroom
            </a>
            <div class="d-flex align-items-center gap-2">
                <a href="${pageContext.request.contextPath}/assignment/create" class="btn btn-danger btn-sm rounded-pill px-3 fw-semibold">
                    <i class="bi bi-plus-lg me-1"></i> Create Assignment
                </a>
                <a href="${pageContext.request.contextPath}/submission/list" class="btn btn-outline-info btn-sm rounded-pill px-3">
                    <i class="bi bi-cloud-arrow-up me-1"></i> Submissions
                </a>
                <a href="${pageContext.request.contextPath}/classroom/list" class="btn btn-outline-light btn-sm rounded-pill px-3">
                    <i class="bi bi-grid-3x3-gap me-1"></i> Classrooms
                </a>
                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-light btn-sm rounded-pill px-3">
                    <i class="bi bi-house-door me-1"></i> Dashboard
                </a>
            </div>
        </div>
    </nav>

    <div class="container py-3">

        <!-- Header & Classroom Filter -->
        <div class="d-flex flex-wrap align-items-center justify-content-between mb-4">
            <div>
                <h3 class="fw-bold text-dark mb-1">
                    <i class="bi bi-file-earmark-text-fill text-danger me-2"></i>Assignments
                </h3>
                <p class="text-muted small mb-0">Review homework tasks, lab exercises, due dates and submissions</p>
            </div>

            <!-- Filter Dropdown -->
            <form action="${pageContext.request.contextPath}/assignment/list" method="get" class="d-flex align-items-center gap-2 mt-2 mt-md-0">
                <select name="classroomId" class="form-select form-select-sm rounded-pill" onchange="this.form.submit()">
                    <option value="">All Classrooms</option>
                    <c:forEach var="c" items="${classrooms}">
                        <option value="${c.id}" ${c.id == selectedClassroomId ? 'selected' : ''}>
                            ${c.className}
                        </option>
                    </c:forEach>
                </select>
            </form>
        </div>

        <div class="row justify-content-center">
            <div class="col-lg-10">

                <c:choose>
                    <c:when test="${not empty assignList}">
                        <c:forEach var="a" items="${assignList}">
                            <div class="assignment-card">
                                <div class="d-flex flex-column flex-md-row justify-content-between align-items-start gap-3">
                                    <div class="d-flex align-items-start">
                                        <div class="rounded-circle bg-danger bg-opacity-10 text-danger d-flex align-items-center justify-content-center me-3 flex-shrink-0" style="width: 50px; height: 50px;">
                                            <i class="bi bi-journal-code fs-4"></i>
                                        </div>
                                        <div>
                                            <div class="d-flex flex-wrap align-items-center gap-2 mb-1">
                                                <h5 class="fw-bold text-dark mb-0">${a.title}</h5>
                                                <span class="badge bg-light text-primary border rounded-pill px-2 py-1">
                                                    <i class="bi bi-mortarboard me-1"></i>${not empty a.className ? a.className : 'Class ID: ' += a.classroomId}
                                                </span>
                                                <c:if test="${not empty a.points}">
                                                    <span class="badge bg-warning text-dark rounded-pill px-2 py-1">
                                                        ${a.points} Points
                                                    </span>
                                                </c:if>
                                            </div>

                                            <c:if test="${not empty a.dueDate}">
                                                <div class="text-danger small mb-2 fw-semibold">
                                                    <i class="bi bi-alarm me-1"></i> Due: ${a.dueDate}
                                                </div>
                                            </c:if>

                                            <c:if test="${not empty a.description}">
                                                <p class="text-secondary small mb-0" style="white-space: pre-line;">${a.description}</p>
                                            </c:if>
                                        </div>
                                    </div>

                                    <!-- Action Buttons -->
                                    <div class="d-flex flex-wrap gap-2 flex-shrink-0 align-self-end align-self-md-center">
                                        <!-- Submit Button (For Student) -->
                                        <a href="${pageContext.request.contextPath}/submission/submit/${a.id}" class="btn btn-outline-danger btn-sm rounded-pill px-3">
                                            <i class="bi bi-cloud-arrow-up me-1"></i> Turn In / Submit
                                        </a>

                                        <!-- View Submissions (For Teacher) -->
                                        <a href="${pageContext.request.contextPath}/submission/list?assignmentId=${a.id}" class="btn btn-outline-info btn-sm rounded-pill px-3">
                                            <i class="bi bi-list-check me-1"></i> Submissions
                                        </a>

                                        <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                            <a href="${pageContext.request.contextPath}/assignment/delete/${a.id}" class="btn btn-outline-secondary btn-sm rounded-circle p-2" title="Delete" onclick="return confirm('Delete this assignment?');">
                                                <i class="bi bi-trash"></i>
                                            </a>
                                        </c:if>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="card text-center p-5 border-0 shadow-sm rounded-4">
                            <i class="bi bi-journal-x text-muted" style="font-size: 3.5rem;"></i>
                            <h5 class="fw-bold text-dark mt-3">No assignments created</h5>
                            <p class="text-muted small mb-3">Create homework or lab assignments with points and deadlines.</p>
                            <a href="${pageContext.request.contextPath}/assignment/create" class="btn btn-danger btn-sm rounded-pill px-4 fw-semibold mx-auto">
                                <i class="bi bi-plus-lg me-1"></i> Create Assignment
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
