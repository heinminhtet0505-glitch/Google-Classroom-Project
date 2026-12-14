<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Join Class - Classroom System</title>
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
        .join-card {
            border: 1px solid #dadce0;
            border-radius: 0.75rem;
            background: #ffffff;
            margin-bottom: 1.5rem;
            padding: 1.5rem;
        }
        .btn-join {
            background-color: #1a73e8;
            border-color: #1a73e8;
            color: #ffffff;
            font-weight: 600;
            border-radius: 0.5rem;
            padding: 0.6rem 1.5rem;
        }
        .btn-join:hover {
            background-color: #1557b0;
            border-color: #1557b0;
            color: #ffffff;
        }
    </style>
</head>
<body>

    <!-- Simple Navbar -->
    <nav class="navbar navbar-dark bg-dark px-3 mb-4 shadow-sm">
        <div class="container">
            <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">
                <i class="bi bi-mortarboard-fill text-warning me-2"></i> Classroom
            </a>
            <div class="d-flex align-items-center">
                <a href="${pageContext.request.contextPath}/classroom/list" class="btn btn-outline-light btn-sm rounded-pill px-3">
                    <i class="bi bi-arrow-left me-1"></i> Back to Classes
                </a>
            </div>
        </div>
    </nav>

    <div class="container py-4">
        <div class="row justify-content-center">
            <div class="col-lg-6 col-md-8">

                <!-- Title Header -->
                <div class="d-flex align-items-center justify-content-between mb-3">
                    <h3 class="fw-bold text-dark mb-0">
                        <i class="bi bi-box-arrow-in-right text-primary me-2"></i>Join class
                    </h3>
                </div>

                <!-- Error Message Alert -->
                <c:if test="${not empty error}">
                    <div class="alert alert-danger alert-dismissible fade show mb-3" role="alert">
                        <i class="bi bi-exclamation-triangle-fill me-1"></i> ${error}
                        <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                    </div>
                </c:if>

                <!-- 1. Account Info Card -->
                <div class="join-card">
                    <p class="text-muted small mb-2">You are currently signed in as</p>
                    <div class="d-flex align-items-center">
                        <div class="rounded-circle bg-primary text-white d-flex align-items-center justify-content-center fs-4 me-3" style="width: 48px; height: 48px;">
                            <i class="bi bi-person-fill"></i>
                        </div>
                        <div>
                            <h6 class="mb-0 fw-bold">${sessionScope.userName != null ? sessionScope.userName : sessionScope.currentUser.name}</h6>
                            <p class="mb-0 text-muted small">${sessionScope.currentUser.email}</p>
                        </div>
                    </div>
                </div>

                <!-- 2. Class Code Form Card -->
                <div class="join-card">
                    <h5 class="fw-bold mb-1">Class code</h5>
                    <p class="text-muted small mb-3">Ask your teacher for the class code, then enter it here. Teacher approval is required before entering.</p>

                    <form:form modelAttribute="joinObj" action="${pageContext.request.contextPath}/classroom/join" method="post">
                        <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                        <div class="mb-3">
                            <form:input path="classCode" class="form-control form-control-lg" placeholder="Class code (e.g. 7-character code)" required="required" autocomplete="off" />
                            <form:errors path="classCode" cssClass="text-danger small d-block mt-1" />
                        </div>

                        <div class="d-flex justify-content-end gap-2 pt-2">
                            <a href="${pageContext.request.contextPath}/classroom/list" class="btn btn-light px-4 border rounded-pill">
                                Cancel
                            </a>
                            <button type="submit" class="btn btn-join rounded-pill">
                                <i class="bi bi-check-circle me-1"></i> Request to Join
                            </button>
                        </div>
                    </form:form>
                </div>

                <!-- 3. Tips Card -->
                <div class="card border-0 bg-transparent text-secondary small px-2">
                    <h6 class="fw-bold text-dark mb-2">To sign in with a class code:</h6>
                    <ul class="mb-0 ps-3">
                        <li>Use an authorized account</li>
                        <li>Use a class code with 5-7 letters or numbers, and no spaces or symbols</li>
                    </ul>
                </div>

            </div>
        </div>
    </div>

    <!-- Bootstrap 5 JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
