<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Class List - Classroom System</title>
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
        .class-card {
            border: 1px solid #e0e0e0;
            border-radius: 0.75rem;
            overflow: hidden;
            background: #ffffff;
            transition: all 0.25s ease-in-out;
            height: 100%;
            display: flex;
            flex-direction: column;
        }
        .class-card:hover {
            transform: translateY(-4px);
            box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
        }
        .card-banner {
            padding: 1.5rem;
            color: #ffffff;
            position: relative;
        }
        .class-title {
            font-weight: 700;
            font-size: 1.25rem;
            margin-bottom: 0.25rem;
            text-shadow: 0 1px 3px rgba(0,0,0,0.2);
            color: #ffffff;
            text-decoration: none;
        }
        .class-title:hover {
            color: #f1f3f4;
            text-decoration: underline;
        }
        .code-badge {
            font-family: monospace;
            background: #f1f3f4;
            color: #202124;
            padding: 0.35rem 0.65rem;
            border-radius: 0.35rem;
            font-size: 0.9rem;
            font-weight: 600;
        }
    </style>
</head>
<body>

    <!-- Top Navigation Bar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark sticky-top px-3 shadow-sm">
        <div class="container-fluid">
            <a class="navbar-brand d-flex align-items-center fw-bold fs-4" href="${pageContext.request.contextPath}/dashboard">
                <i class="bi bi-mortarboard-fill text-warning me-2"></i> Classroom
            </a>
            
            <div class="d-flex align-items-center gap-2 ms-auto">
                <c:if test="${sessionScope.userRole == 'STUDENT'}">
                    <a href="${pageContext.request.contextPath}/classroom/join" class="btn btn-outline-light btn-sm rounded-pill px-3">
                        <i class="bi bi-box-arrow-in-right me-1"></i> Join Class
                    </a>
                </c:if>
                <c:if test="${sessionScope.userRole == 'TEACHER'}">
                    <a href="${pageContext.request.contextPath}/classroom/create" class="btn btn-primary btn-sm rounded-pill px-3">
                        <i class="bi bi-plus-lg me-1"></i> Create Class
                    </a>
                </c:if>
                <a href="${pageContext.request.contextPath}/enrollment/list" class="btn btn-outline-info btn-sm rounded-pill px-3">
                    <i class="bi bi-people me-1"></i> Enrollments
                </a>
                <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger btn-sm rounded-pill px-3 ms-2">
                    <i class="bi bi-box-arrow-right"></i>
                </a>
            </div>
        </div>
    </nav>

    <div class="container py-4">

        <!-- Success Alert -->
        <c:if test="${not empty success}">
            <div class="alert alert-success alert-dismissible fade show mb-4" role="alert">
                <i class="bi bi-check-circle-fill me-2"></i> ${success}
                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
            </div>
        </c:if>

        <!-- 1. Teaching Classes (Created by User) -->
        <c:if test="${not empty teachingClasses}">
            <div class="d-flex align-items-center justify-content-between mb-3">
                <h4 class="fw-bold text-dark mb-0">
                    <i class="bi bi-briefcase-fill text-primary me-2"></i>Teaching
                </h4>
                <span class="badge bg-primary rounded-pill px-3 py-2">${teachingClasses.size()} Classes</span>
            </div>

            <div class="row g-4 mb-5">
                <c:forEach var="c" items="${teachingClasses}">
                    <div class="col-md-6 col-lg-4">
                        <div class="class-card">
                            <!-- Banner Header -->
                            <div class="card-banner" style="background: ${not empty c.themeColor ? c.themeColor : '#1a73e8'};">
                                <a href="${pageContext.request.contextPath}/enrollment/class/${c.id}" class="class-title d-block text-truncate">
                                    ${c.className}
                                </a>
                                <div class="small text-white-50 text-truncate">${c.section}</div>
                                <div class="small text-white-50 mt-2">
                                    <i class="bi bi-person me-1"></i> ${c.teacherName != null ? c.teacherName : user.name}
                                </div>
                            </div>

                            <!-- Card Body -->
                            <div class="card-body p-3 flex-grow-1">
                                <div class="mb-2">
                                    <span class="text-muted small">Class code:</span>
                                    <span class="code-badge ms-1">${c.classCode}</span>
                                </div>
                                <c:if test="${not empty c.subject}">
                                    <div class="text-secondary small mb-1">
                                        <i class="bi bi-book me-1"></i> ${c.subject}
                                    </div>
                                </c:if>
                                <c:if test="${not empty c.room}">
                                    <div class="text-secondary small mb-2">
                                        <i class="bi bi-geo-alt me-1"></i> ${c.room}
                                    </div>
                                </c:if>
                                <c:if test="${not empty c.description}">
                                    <p class="text-muted small mb-0 text-truncate">${c.description}</p>
                                </c:if>
                            </div>

                            <!-- Card Footer -->
                            <div class="card-footer bg-light border-0 p-3 pt-0 d-flex justify-content-between align-items-center">
                                <a href="${pageContext.request.contextPath}/enrollment/class/${c.id}" class="btn btn-outline-primary btn-sm rounded-pill px-3">
                                    <i class="bi bi-people me-1"></i> Students
                                </a>
                                <div class="d-flex gap-1">
                                    <a href="${pageContext.request.contextPath}/classroom/getbyid/${c.id}" class="btn btn-outline-secondary btn-sm rounded-circle p-2" title="Edit">
                                        <i class="bi bi-pencil"></i>
                                    </a>
                                    <a href="${pageContext.request.contextPath}/classroom/delete/${c.id}" class="btn btn-outline-danger btn-sm rounded-circle p-2" title="Delete" onclick="return confirm('Are you sure you want to delete this class?');">
                                        <i class="bi bi-trash"></i>
                                    </a>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:if>

        <!-- 2. Enrolled Classes -->
        <c:if test="${not empty enrolledClasses}">
            <div class="d-flex align-items-center justify-content-between mb-3">
                <h4 class="fw-bold text-dark mb-0">
                    <i class="bi bi-backpack-fill text-success me-2"></i>Enrolled Classes
                </h4>
                <span class="badge bg-success rounded-pill px-3 py-2">${enrolledClasses.size()} Classes</span>
            </div>

            <div class="row g-4 mb-5">
                <c:forEach var="c" items="${enrolledClasses}">
                    <div class="col-md-6 col-lg-4">
                        <div class="class-card">
                            <!-- Banner Header -->
                            <div class="card-banner" style="background: ${not empty c.themeColor ? c.themeColor : '#1e8e3e'};">
                                <div class="class-title text-truncate">${c.className}</div>
                                <div class="small text-white-50 text-truncate">${c.section}</div>
                                <div class="small text-white-50 mt-2">
                                    <i class="bi bi-person me-1"></i> Teacher: ${c.teacherName}
                                </div>
                            </div>

                            <!-- Card Body -->
                            <div class="card-body p-3 flex-grow-1">
                                <div class="mb-2">
                                    <span class="text-muted small">Class code:</span>
                                    <span class="code-badge ms-1">${c.classCode}</span>
                                </div>
                                <c:if test="${not empty c.subject}">
                                    <div class="text-secondary small mb-1">
                                        <i class="bi bi-book me-1"></i> ${c.subject}
                                    </div>
                                </c:if>
                                <c:if test="${not empty c.room}">
                                    <div class="text-secondary small">
                                        <i class="bi bi-geo-alt me-1"></i> ${c.room}
                                    </div>
                                </c:if>
                            </div>

                            <!-- Card Footer -->
                            <div class="card-footer bg-light border-0 p-3 pt-0 d-flex justify-content-between">
                                <a href="${pageContext.request.contextPath}/assignment/list" class="btn btn-outline-success btn-sm rounded-pill px-3">
                                    <i class="bi bi-journal-text me-1"></i> Assignments
                                </a>
                                <a href="${pageContext.request.contextPath}/material/list" class="btn btn-outline-secondary btn-sm rounded-pill px-3">
                                    <i class="bi bi-folder me-1"></i> Materials
                                </a>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:if>

        <!-- Empty State if no classes at all -->
        <c:if test="${empty teachingClasses and empty enrolledClasses}">
            <div class="card text-center p-5 border-0 shadow-sm rounded-4 my-4">
                <div class="text-primary mb-3">
                    <i class="bi bi-journal-bookmark fs-1" style="font-size: 4rem !important;"></i>
                </div>
                <h4 class="fw-bold">No classrooms found</h4>
                <p class="text-muted mx-auto mb-4" style="max-width: 450px;">
                    Get started by creating your own class or joining an existing one with a class code provided by your teacher.
                </p>
                <div class="d-flex justify-content-center gap-3">
                    <a href="${pageContext.request.contextPath}/classroom/join" class="btn btn-outline-primary rounded-pill px-4 py-2">
                        <i class="bi bi-box-arrow-in-right me-1"></i> Join Class
                    </a>
                    <a href="${pageContext.request.contextPath}/classroom/create" class="btn btn-primary rounded-pill px-4 py-2">
                        <i class="bi bi-plus-lg me-1"></i> Create Class
                    </a>
                </div>
            </div>
        </c:if>

    </div>

    <!-- Bootstrap 5 JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
