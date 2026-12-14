<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Announcements - Classroom System</title>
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
        .feed-card {
            border: 1px solid #e0e0e0;
            border-radius: 0.75rem;
            background: #ffffff;
            transition: all 0.2s ease-in-out;
            margin-bottom: 1.5rem;
        }
        .feed-card:hover {
            box-shadow: 0 4px 14px rgba(0, 0, 0, 0.08);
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
                <a href="${pageContext.request.contextPath}/announcement/create" class="btn btn-warning btn-sm rounded-pill px-3 fw-semibold">
                    <i class="bi bi-plus-lg me-1"></i> Post Announcement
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
                    <i class="bi bi-megaphone-fill text-warning me-2"></i>Announcements Stream
                </h3>
                <p class="text-muted small mb-0">Stay updated with classroom updates, news, and notifications</p>
            </div>

            <!-- Filter Dropdown -->
            <form action="${pageContext.request.contextPath}/announcement/list" method="get" class="d-flex align-items-center gap-2 mt-2 mt-md-0">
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

        <!-- Announcements Stream Feed -->
        <div class="row justify-content-center">
            <div class="col-lg-9">

                <c:choose>
                    <c:when test="${not empty announcementList}">
                        <c:forEach var="a" items="${announcementList}">
                            <div class="card feed-card p-4">
                                <!-- Card Header -->
                                <div class="d-flex justify-content-between align-items-start mb-3">
                                    <div class="d-flex align-items-center">
                                        <div class="rounded-circle bg-warning bg-opacity-20 text-warning d-flex align-items-center justify-content-center me-3" style="width: 44px; height: 44px;">
                                            <i class="bi bi-person-fill fs-5 text-dark"></i>
                                        </div>
                                        <div>
                                            <h6 class="mb-0 fw-bold text-dark">${not empty a.teacherName ? a.teacherName : 'Teacher'}</h6>
                                            <span class="text-muted small"><i class="bi bi-clock me-1"></i>${a.createdAt}</span>
                                        </div>
                                    </div>
                                    <span class="badge bg-light text-primary border rounded-pill px-3 py-1">
                                        <i class="bi bi-mortarboard me-1"></i>${not empty a.className ? a.className : 'Class ID: ' += a.classroomId}
                                    </span>
                                </div>

                                <!-- Announcement Content -->
                                <h5 class="fw-bold text-dark mb-2">${a.title}</h5>
                                <p class="text-secondary mb-3" style="white-space: pre-line;">${a.content}</p>

                                <!-- Footer / Actions -->
                                <div class="border-top pt-2 d-flex justify-content-between align-items-center">
                                    <span class="small text-muted"><i class="bi bi-chat-left-text me-1"></i>Classroom Announcement</span>
                                    <c:if test="${sessionScope.userId == a.teacherId or sessionScope.userRole == 'TEACHER'}">
                                        <a href="${pageContext.request.contextPath}/announcement/delete/${a.id}" class="btn btn-outline-danger btn-sm rounded-pill px-3" onclick="return confirm('Delete this announcement?');">
                                            <i class="bi bi-trash me-1"></i> Delete
                                        </a>
                                    </c:if>
                                </div>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="card text-center p-5 border-0 shadow-sm rounded-4">
                            <i class="bi bi-megaphone text-muted" style="font-size: 3.5rem;"></i>
                            <h5 class="fw-bold text-dark mt-3">No announcements yet</h5>
                            <p class="text-muted small mb-3">There are no announcements posted for this classroom stream.</p>
                            <a href="${pageContext.request.contextPath}/announcement/create" class="btn btn-warning btn-sm rounded-pill px-4 fw-semibold mx-auto">
                                <i class="bi bi-plus-lg me-1"></i> Post Announcement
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
