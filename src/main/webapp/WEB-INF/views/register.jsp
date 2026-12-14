<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - Classroom System</title>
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
            padding: 2rem 0;
        }
        .card {
            border: none;
            border-radius: 1rem;
            box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
            overflow: hidden;
            width: 100%;
            max-width: 480px;
        }
        .card-header {
            background: #ffffff;
            border-bottom: none;
            padding-top: 2rem;
            padding-bottom: 0.5rem;
            text-align: center;
        }
        .btn-success {
            background-color: #48bb78;
            border-color: #48bb78;
            border-radius: 0.5rem;
            padding: 0.75rem;
            font-weight: 600;
        }
        .btn-success:hover {
            background-color: #38a169;
            border-color: #38a169;
        }
        .form-control, .form-select {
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
            <div class="mb-2 text-success">
                <i class="bi bi-person-plus-fill fs-1"></i>
            </div>
            <h4 class="fw-bold text-dark">Create Account</h4>
            <p class="text-muted small">Join your classroom today</p>
        </div>
        <div class="card-body px-4 py-3">

            <!-- Error Alert -->
            <c:if test="${not empty error}">
                <div class="alert alert-danger alert-dismissible fade show small" role="alert">
                    <i class="bi bi-exclamation-triangle-fill me-1"></i> ${error}
                    <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <!-- Spring Form -->
            <form:form modelAttribute="userObj" action="${pageContext.request.contextPath}/register" method="post">
                
                <!-- Full Name -->
                <div class="mb-3">
                    <label class="form-label small fw-semibold text-secondary">Full Name</label>
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-person"></i></span>
                        <form:input path="name" class="form-control" placeholder="John Doe" required="required" />
                    </div>
                    <form:errors path="name" cssClass="text-danger small d-block mt-1" />
                </div>

                <!-- Email -->
                <div class="mb-3">
                    <label class="form-label small fw-semibold text-secondary">Email Address</label>
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-envelope"></i></span>
                        <form:input path="email" type="email" class="form-control" placeholder="example@domain.com" required="required" />
                    </div>
                    <form:errors path="email" cssClass="text-danger small d-block mt-1" />
                </div>

                <!-- Password -->
                <div class="mb-3">
                    <label class="form-label small fw-semibold text-secondary">Password</label>
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-lock"></i></span>
                        <form:password path="password" class="form-control" placeholder="Create a strong password" required="required" />
                    </div>
                    <form:errors path="password" cssClass="text-danger small d-block mt-1" />
                </div>

                <!-- Role Selection -->
                <div class="mb-3">
                    <label class="form-label small fw-semibold text-secondary">Select Role</label>
                    <div class="input-group">
                        <span class="input-group-text"><i class="bi bi-briefcase"></i></span>
                        <form:select path="role" class="form-select">
                            <form:option value="STUDENT">Student</form:option>
                            <form:option value="TEACHER">Teacher</form:option>
                        </form:select>
                    </div>
                    <form:errors path="role" cssClass="text-danger small d-block mt-1" />
                </div>

                <!-- Bio / Description (Optional) -->
                <div class="mb-4">
                    <label class="form-label small fw-semibold text-secondary">Bio / Headline <span class="text-muted fw-normal">(Optional)</span></label>
                    <form:textarea path="bio" class="form-control" rows="2" placeholder="Tell something about yourself..." />
                </div>

                <!-- Submit Button -->
                <div class="d-grid mb-3">
                    <button type="submit" class="btn btn-success">
                        <i class="bi bi-check2-circle me-1"></i> Register Account
                    </button>
                </div>
            </form:form>

            <div class="text-center mt-3">
                <p class="small text-muted mb-0">Already have an account? 
                    <a href="${pageContext.request.contextPath}/login" class="text-decoration-none fw-semibold">Login</a>
                </p>
            </div>
        </div>
    </div>
</div>

<!-- Bootstrap 5 JS -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
