<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Submissions - Classroom System</title>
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
                <a href="${pageContext.request.contextPath}/assignment/list" class="btn btn-outline-light btn-sm rounded-pill px-3">
                    <i class="bi bi-journal-text me-1"></i> Assignments
                </a>
                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-light btn-sm rounded-pill px-3">
                    <i class="bi bi-house-door me-1"></i> Dashboard
                </a>
            </div>
        </div>
    </nav>

    <div class="container py-3">

        <!-- Header & Assignment Filter -->
        <div class="d-flex flex-wrap align-items-center justify-content-between mb-4">
            <div>
                <h3 class="fw-bold text-dark mb-1">
                    <i class="bi bi-cloud-check-fill text-info me-2"></i>
                    <c:choose>
                        <c:when test="${not empty assignment}">
                            Submissions for "${assignment.title}"
                        </c:when>
                        <c:otherwise>
                            Assignment Submissions
                        </c:otherwise>
                    </c:choose>
                </h3>
                <p class="text-muted small mb-0">Track and review student submitted assignments and links</p>
            </div>

            <!-- Filter Dropdown -->
            <form action="${pageContext.request.contextPath}/submission/list" method="get" class="d-flex align-items-center gap-2 mt-2 mt-md-0">
                <select name="assignmentId" class="form-select form-select-sm rounded-pill" onchange="this.form.submit()">
                    <option value="">All Assignments</option>
                    <c:forEach var="a" items="${assignments}">
                        <option value="${a.id}" ${a.id == selectedAssignmentId ? 'selected' : ''}>
                            ${a.title}
                        </option>
                    </c:forEach>
                </select>
            </form>
        </div>

        <!-- Success Alert -->
        <c:if test="${not empty success}">
            <div class="alert alert-success alert-dismissible fade show mb-4" role="alert">
                <i class="bi bi-check-circle-fill me-2"></i> ${success}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>

        <!-- Submissions Table Card -->
        <div class="card table-card">
            <div class="card-body p-0">
                <c:choose>
                    <c:when test="${not empty subList}">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light text-secondary small text-uppercase">
                                    <tr>
                                        <th style="width: 60px;" class="ps-4">#</th>
                                        <th>Student</th>
                                        <th>Assignment</th>
                                        <th>Submitted Work Link</th>
                                        <th>Status</th>
                                        <th>Submitted At</th>
                                        <th class="text-end pe-4">Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="s" items="${subList}" varStatus="status">
                                        <tr>
                                            <td class="ps-4 text-muted fw-semibold">${status.count}</td>
                                            <td>
                                                <div class="d-flex align-items-center">
                                                    <div class="rounded-circle bg-info bg-opacity-10 text-info d-flex align-items-center justify-content-center me-3" style="width: 38px; height: 38px;">
                                                        <i class="bi bi-person-fill fs-5"></i>
                                                    </div>
                                                    <span class="fw-bold text-dark">${not empty s.studentName ? s.studentName : 'Student ID: ' += s.studentId}</span>
                                                </div>
                                            </td>
                                            <td>
                                                <span class="fw-semibold text-secondary">
                                                    ${not empty s.assignmentTitle ? s.assignmentTitle : 'Assignment ID: ' += s.assignmentId}
                                                </span>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${not empty s.fileUrl}">
                                                        <a href="${s.fileUrl}" target="_blank" class="btn btn-outline-primary btn-sm rounded-pill px-3">
                                                            <i class="bi bi-box-arrow-up-right me-1"></i> View Work
                                                        </a>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="text-muted small">No Link</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <span class="badge ${s.status == 'RESUBMITTED' ? 'bg-warning text-dark' : 'bg-success'} rounded-pill px-3 py-1">
                                                    ${not empty s.status ? s.status : 'SUBMITTED'}
                                                </span>
                                            </td>
                                            <td class="text-muted small">
                                                <i class="bi bi-clock me-1"></i> ${s.submittedAt}
                                            </td>
                                            <td class="text-end pe-4">
                                                <a href="${pageContext.request.contextPath}/submission/delete/${s.id}" class="btn btn-outline-danger btn-sm rounded-pill px-3" onclick="return confirm('Delete this submission?');">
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
                            <i class="bi bi-cloud-arrow-up text-muted" style="font-size: 3.5rem;"></i>
                            <h5 class="fw-bold text-dark mt-3">No submissions found</h5>
                            <p class="text-muted small mb-3">No students have submitted work for this selection yet.</p>
                            <a href="${pageContext.request.contextPath}/assignment/list" class="btn btn-outline-primary btn-sm rounded-pill px-3">
                                Back to Assignments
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
