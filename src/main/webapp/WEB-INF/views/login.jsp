<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Classroom System</title>
    <!-- Bootstrap 5 CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Bootstrap Icons -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <style>
        body {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
        }
        .card {
            border: none;
            border-radius: 1rem;
            box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
            overflow: hidden;
            width: 100%;
            max-width: 420px;
        }
        .card-header {
            background: #ffffff;
            border-bottom: none;
            padding-top: 2rem;
            padding-bottom: 0.5rem;
            text-align: center;
        }
        .btn-primary {
            background-color: #667eea;
            border-color: #667eea;
            border-radius: 0.5rem;
            padding: 0.75rem;
            font-weight: 600;
        }
        .btn-primary:hover {
            background-color: #5a67d8;
            border-color: #5a67d8;
        }
        .form-control {
            border-radius: 0.5rem;
            padding: 0.75rem 1rem;
        }
        .input-group-text {
            border-radius: 0.5rem 0 0 0.5rem;
            background-color: #f8f9fa;
        }
    </style>
</head>
<body>

<div class="container p-3">
    <div class="card mx-auto">
        <div class="card-header">
            <div class="mb-2 text-primary">
                <i class="bi bi-mortarboard-fill fs-1"></i>
            </div>
            <h4 class="fw-bold text-dark">Classroom Login</h4>
            <p class="text-muted small">Enter your credentials to access your account</p>
        </div>
        <div class="card-body px-4 py-3">

            <!-- Success Message (e.g. Registered) -->
            <c:if test="${not empty success}">
                <div class="alert alert-success alert-dismissible fade show small" role="alert">
                    <i class="bi bi-check-circle-fill me-1"></i> ${success}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <!-- Logout Message -->
            <c:if test="${not empty message}">
                <div class="alert alert-info alert-dismissible fade show small" role="alert">
                    <i class="bi bi-info-circle-fill me-1"></i> ${message}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <!-- Error Message -->
            <c:if test="${not empty error}">
                <div class="alert alert-danger alert-dismissible fade show small" role="alert">
                    <i class="bi bi-exclamation-triangle-fill me-1"></i> ${error}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <!-- Spring Form -->
            <form:form modelAttribute="loginObj" action="${pageContext.request.contextPath}/login" method="post">
                <div class="mb-3">
                    <label class="form-label small fw-semibold text-secondary">Email Address</label>
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-envelope"></i></span>
                        <form:input path="email" type="email" class="form-control" placeholder="example@domain.com" required="required" />
                    </div>
                    <form:errors path="email" cssClass="text-danger small d-block mt-1" />
                </div>

                <div class="mb-4">
                    <label class="form-label small fw-semibold text-secondary">Password</label>
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-lock"></i></span>
                        <form:password path="password" class="form-control" placeholder="••••••••" required="required" />
                    </div>
                    <form:errors path="password" cssClass="text-danger small d-block mt-1" />
                </div>

                <div class="d-grid mb-3">
                    <button type="submit" class="btn btn-primary">
                        <i class="bi bi-box-arrow-in-right me-1"></i> Login
                    </button>
                </div>
            </form:form>

            <div class="text-center mt-3">
                <p class="small text-muted mb-0">Don't have an account? 
                    <a href="${pageContext.request.contextPath}/register" class="text-decoration-none fw-semibold">Sign Up</a>
                </p>
            </div>
        </div>
    </div>
</div>

<!-- Bootstrap 5 JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
