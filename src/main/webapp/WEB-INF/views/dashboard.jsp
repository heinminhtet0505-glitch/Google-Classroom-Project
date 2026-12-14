<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - Classroom System</title>
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        body {
            background-color: #f4f6f9;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            min-height: 100vh;
        }
        .navbar {
            box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
        }
        .hero-banner {
            background: linear-gradient(135deg, #4f46e5 0%, #7c3aed 100%);
            color: #ffffff;
            border-radius: 1rem;
            padding: 2.5rem 2rem;
            box-shadow: 0 10px 20px rgba(79, 70, 229, 0.2);
        }
        .module-card {
            border: none;
            border-radius: 1rem;
            transition: all 0.25s ease-in-out;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
            background: #ffffff;
            height: 100%;
        }
        .module-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 12px 24px rgba(0, 0, 0, 0.12);
        }
        .icon-circle {
            width: 54px;
            height: 54px;
            border-radius: 12px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.5rem;
            margin-bottom: 1rem;
        }
    </style>
</head>
<body>

    <!-- Navigation Bar -->
    <nav class="navbar navbar-expand-lg navbar-dark bg-dark sticky-top px-3">
        <div class="container-fluid">
            <a class="navbar-brand d-flex align-items-center fw-bold fs-4" href="${pageContext.request.contextPath}/dashboard">
                <i class="bi bi-mortarboard-fill text-warning me-2"></i> Classroom
            </a>
            
            <button class="navbar-toggler" type="button" data-bs-dismiss="collapse" data-bs-target="#navContent">
                <span class="navbar-toggler-icon"></span>
            </button>

            <div class="collapse navbar-collapse" id="navContent">
                <ul class="navbar-nav me-auto mb-2 mb-lg-0">
                    <li class="nav-item">
                        <a class="nav-link active" href="${pageContext.request.contextPath}/dashboard">
                            <i class="bi bi-house-door me-1"></i> Dashboard
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/classroom/list">
                            <i class="bi bi-grid-3x3-gap me-1"></i> Classrooms
                        </a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/assignment/list">
                            <i class="bi bi-journal-text me-1"></i> Assignments
                        </a>
                    </li>
                </ul>

                <div class="d-flex align-items-center text-white">
                    <div class="me-3 text-end d-none d-md-block">
                        <div class="fw-semibold">${sessionScope.userName != null ? sessionScope.userName : user.name}</div>
                        <span class="badge ${sessionScope.userRole == 'TEACHER' ? 'bg-primary' : 'bg-success'} text-uppercase" style="font-size: 0.7rem;">
                            ${sessionScope.userRole != null ? sessionScope.userRole : user.role}
                        </span>
                    </div>
                    <a href="${pageContext.request.contextPath}/logout" class="btn btn-outline-danger btn-sm rounded-pill px-3">
                        <i class="bi bi-box-arrow-right me-1"></i> Logout
                    </a>
                </div>
            </div>
        </div>
    </nav>

    <!-- Main Container -->
    <div class="container py-4">

        <!-- Welcome Hero Banner -->
        <div class="hero-banner mb-4">
            <div class="row align-items-center">
                <div class="col-md-8">
                    <h2 class="fw-bold mb-2">Welcome back, ${sessionScope.userName != null ? sessionScope.userName : user.name}! 👋</h2>
                    <p class="mb-0 text-white-50 fs-5">
                        Role: <strong class="text-white">${sessionScope.userRole != null ? sessionScope.userRole : user.role}</strong> | 
                        Email: <strong class="text-white">${sessionScope.currentUser.email != null ? sessionScope.currentUser.email : user.email}</strong>
                    </p>
                </div>
                <div class="col-md-4 text-md-end mt-3 mt-md-0">
                    <c:choose>
                        <c:when test="${sessionScope.userRole == 'TEACHER'}">
                            <a href="${pageContext.request.contextPath}/classroom/form" class="btn btn-light text-primary fw-semibold px-4 py-2 rounded-pill shadow-sm">
                                <i class="bi bi-plus-circle me-1"></i> Create Class
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/classroom/join" class="btn btn-light text-primary fw-semibold px-4 py-2 rounded-pill shadow-sm">
                                <i class="bi bi-box-arrow-in-right me-1"></i> Join Class
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </div>

        <!-- Management Modules Grid -->
        <h4 class="fw-bold text-dark mb-3"><i class="bi bi-grid me-2 text-primary"></i>Management Modules</h4>
        <div class="row g-4 mb-4">
            
            <!-- Classrooms -->
            <div class="col-sm-6 col-lg-3">
                <div class="card module-card p-3">
                    <div class="icon-circle bg-primary bg-opacity-10 text-primary">
                        <i class="bi bi-door-open-fill"></i>
                    </div>
                    <h5 class="fw-bold">Classrooms</h5>
                    <p class="text-muted small">Manage classes, sections, and room assignments.</p>
                    <div class="mt-auto pt-2">
                        <a href="${pageContext.request.contextPath}/classroom/list" class="btn btn-outline-primary btn-sm w-100 rounded-pill">View All</a>
                    </div>
                </div>
            </div>

            <!-- Announcements -->
            <div class="col-sm-6 col-lg-3">
                <div class="card module-card p-3">
                    <div class="icon-circle bg-warning bg-opacity-10 text-warning">
                        <i class="bi bi-megaphone-fill"></i>
                    </div>
                    <h5 class="fw-bold">Announcements</h5>
                    <p class="text-muted small">Post updates and share news with classrooms.</p>
                    <div class="mt-auto pt-2">
                        <a href="${pageContext.request.contextPath}/announcement/list" class="btn btn-outline-warning btn-sm w-100 rounded-pill">View Posts</a>
                    </div>
                </div>
            </div>

            <!-- Assignments -->
            <div class="col-sm-6 col-lg-3">
                <div class="card module-card p-3">
                    <div class="icon-circle bg-danger bg-opacity-10 text-danger">
                        <i class="bi bi-file-earmark-text-fill"></i>
                    </div>
                    <h5 class="fw-bold">Assignments</h5>
                    <p class="text-muted small">Create homework, set due dates and points.</p>
                    <div class="mt-auto pt-2">
                        <a href="${pageContext.request.contextPath}/assignment/list" class="btn btn-outline-danger btn-sm w-100 rounded-pill">View Tasks</a>
                    </div>
                </div>
            </div>

            <!-- Materials -->
            <div class="col-sm-6 col-lg-3">
                <div class="card module-card p-3">
                    <div class="icon-circle bg-success bg-opacity-10 text-success">
                        <i class="bi bi-folder-fill"></i>
                    </div>
                    <h5 class="fw-bold">Materials</h5>
                    <p class="text-muted small">Share syllabus, lecture slides and reference docs.</p>
                    <div class="mt-auto pt-2">
                        <a href="${pageContext.request.contextPath}/material/list" class="btn btn-outline-success btn-sm w-100 rounded-pill">View Files</a>
                    </div>
                </div>
            </div>

            <!-- Submissions -->
            <div class="col-sm-6 col-lg-3">
                <div class="card module-card p-3">
                    <div class="icon-circle bg-info bg-opacity-10 text-info">
                        <i class="bi bi-cloud-arrow-up-fill"></i>
                    </div>
                    <h5 class="fw-bold">Submissions</h5>
                    <p class="text-muted small">Review student homework uploads and statuses.</p>
                    <div class="mt-auto pt-2">
                        <a href="${pageContext.request.contextPath}/submission/list" class="btn btn-outline-info btn-sm w-100 rounded-pill">Submissions</a>
                    </div>
                </div>
            </div>

            <!-- Grades -->
            <div class="col-sm-6 col-lg-3">
                <div class="card module-card p-3">
                    <div class="icon-circle bg-secondary bg-opacity-10 text-secondary">
                        <i class="bi bi-award-fill text-warning"></i>
                    </div>
                    <h5 class="fw-bold">Grades</h5>
                    <p class="text-muted small">Grade assignments and provide feedback scores.</p>
                    <div class="mt-auto pt-2">
                        <a href="${pageContext.request.contextPath}/grade/list" class="btn btn-outline-secondary btn-sm w-100 rounded-pill">Gradebook</a>
                    </div>
                </div>
            </div>

            <!-- Enrollments -->
            <div class="col-sm-6 col-lg-3">
                <div class="card module-card p-3">
                    <div class="icon-circle bg-dark bg-opacity-10 text-dark">
                        <i class="bi bi-people-fill"></i>
                    </div>
                    <h5 class="fw-bold">Enrollments</h5>
                    <p class="text-muted small">Track student memberships across classrooms.</p>
                    <div class="mt-auto pt-2">
                        <a href="${pageContext.request.contextPath}/enrollment/list" class="btn btn-outline-dark btn-sm w-100 rounded-pill">Enrollments</a>
                    </div>
                </div>
            </div>

            <!-- Notifications -->
            <div class="col-sm-6 col-lg-3">
                <div class="card module-card p-3">
                    <div class="icon-circle bg-primary bg-opacity-10 text-primary">
                        <i class="bi bi-bell-fill"></i>
                    </div>
                    <h5 class="fw-bold">Notifications</h5>
                    <p class="text-muted small">View alert messages and system notifications.</p>
                    <div class="mt-auto pt-2">
                        <a href="${pageContext.request.contextPath}/notification/list" class="btn btn-outline-primary btn-sm w-100 rounded-pill">Alerts</a>
                    </div>
                </div>
            </div>

        </div>

    </div>

    <!-- Bootstrap 5 JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
