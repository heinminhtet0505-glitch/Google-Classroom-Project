<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Learning Materials - Classroom System</title>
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
        .material-item {
            border: 1px solid #e0e0e0;
            border-radius: 0.75rem;
            background: #ffffff;
            transition: all 0.2s ease-in-out;
            padding: 1.25rem 1.5rem;
            margin-bottom: 1rem;
        }
        .material-item:hover {
            box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
            border-color: #10b981;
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
                <a href="${pageContext.request.contextPath}/material/create" class="btn btn-success btn-sm rounded-pill px-3 fw-semibold">
                    <i class="bi bi-plus-lg me-1"></i> Add Material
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
                    <i class="bi bi-folder-fill text-success me-2"></i>Course Materials
                </h3>
                <p class="text-muted small mb-0">Access lecture notes, slides, reference guides, and shared links</p>
            </div>

            <!-- Filter Dropdown -->
            <form action="${pageContext.request.contextPath}/material/list" method="get" class="d-flex align-items-center gap-2 mt-2 mt-md-0">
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
                    <c:when test="${not empty materialList}">
                        <c:forEach var="m" items="${materialList}">
                            <div class="material-item d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3">
                                <div class="d-flex align-items-center">
                                    <div class="rounded-circle bg-success bg-opacity-10 text-success d-flex align-items-center justify-content-center me-3 flex-shrink-0" style="width: 50px; height: 50px;">
                                        <i class="bi bi-file-earmark-arrow-down-fill fs-4"></i>
                                    </div>
                                    <div>
                                        <h5 class="fw-bold text-dark mb-1">${m.title}</h5>
                                        <div class="d-flex flex-wrap gap-2 align-items-center text-muted small">
                                            <span class="badge bg-light text-primary border rounded-pill px-2 py-1">
                                                <i class="bi bi-mortarboard me-1"></i>${not empty m.className ? m.className : 'Class ID: ' += m.classroomId}
                                            </span>
                                            <span><i class="bi bi-person me-1"></i>${not empty m.teacherName ? m.teacherName : 'Teacher'}</span>
                                            <span>•</span>
                                            <span><i class="bi bi-clock me-1"></i>${m.uploadedAt}</span>
                                        </div>
                                    </div>
                                </div>

                                <div class="d-flex align-items-center gap-2 flex-shrink-0">
                                    <c:choose>
                                        <c:when test="${not empty m.fileUrl}">
                                            <a href="${m.fileUrl}" target="_blank" class="btn btn-outline-success btn-sm rounded-pill px-3">
                                                <i class="bi bi-box-arrow-up-right me-1"></i> Open Resource
                                            </a>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary text-white rounded-pill px-3 py-2">No Link Attached</span>
                                        </c:otherwise>
                                    </c:choose>

                                    <c:if test="${sessionScope.userId == m.teacherId or sessionScope.userRole == 'TEACHER'}">
                                        <a href="${pageContext.request.contextPath}/material/delete/${m.id}" class="btn btn-outline-danger btn-sm rounded-circle p-2" title="Delete" onclick="return confirm('Delete this material?');">
                                            <i class="bi bi-trash"></i>
                                        </a>
                                    </c:if>
                                </div>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="card text-center p-5 border-0 shadow-sm rounded-4">
                            <i class="bi bi-folder-x text-muted" style="font-size: 3.5rem;"></i>
                            <h5 class="fw-bold text-dark mt-3">No learning materials shared</h5>
                            <p class="text-muted small mb-3">Upload lecture slides, reading materials or reference files for your students.</p>
                            <a href="${pageContext.request.contextPath}/material/create" class="btn btn-success btn-sm rounded-pill px-4 fw-semibold mx-auto">
                                <i class="bi bi-plus-lg me-1"></i> Add Material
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
