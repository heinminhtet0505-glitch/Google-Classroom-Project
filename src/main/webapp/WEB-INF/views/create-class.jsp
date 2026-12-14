<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Create Class - Classroom System</title>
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
        .form-card {
            border: none;
            border-radius: 1rem;
            box-shadow: 0 8px 24px rgba(0, 0, 0, 0.08);
            overflow: hidden;
            background: #ffffff;
        }
        .card-header-custom {
            background: linear-gradient(135deg, #1a73e8 0%, #0d47a1 100%);
            color: #ffffff;
            padding: 2rem;
        }
        .btn-create {
            background-color: #1a73e8;
            border-color: #1a73e8;
            color: #ffffff;
            font-weight: 600;
            border-radius: 0.5rem;
            padding: 0.75rem 1.5rem;
        }
        .btn-create:hover {
            background-color: #1557b0;
            border-color: #1557b0;
            color: #ffffff;
        }
        .form-control, .form-select {
            border-radius: 0.5rem;
            padding: 0.75rem 1rem;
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
            <div class="col-lg-7 col-md-9">

                <div class="card form-card">
                    <div class="card-header-custom">
                        <div class="d-flex align-items-center mb-2">
                            <i class="bi bi-plus-square-fill fs-2 me-2"></i>
                            <h3 class="fw-bold mb-0">Create New Class</h3>
                        </div>
                        <p class="mb-0 text-white-50">Set up your classroom details. Students can join using the generated class code.</p>
                    </div>

                    <div class="card-body p-4">
                        <!-- Error Alert -->
                        <c:if test="${not empty error}">
                            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                <i class="bi bi-exclamation-triangle-fill me-1"></i> ${error}
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <!-- Spring Form -->
                        <form:form modelAttribute="classObj" action="${pageContext.request.contextPath}/classroom/create" method="post">
                            
                            <!-- Class Name -->
                            <div class="mb-3">
                                <label class="form-label fw-semibold text-secondary">Class Name <span class="text-danger">*</span></label>
                                <form:input path="className" class="form-control" placeholder="General Classroom" required="required" />
                                <form:errors path="className" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <div class="row g-3 mb-3">
                                <!-- Section -->
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold text-secondary">Section</label>
                                    <form:input path="section" class="form-control" placeholder="Section A" />
                                </div>
                                <!-- Subject -->
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold text-secondary">Subject</label>
                                    <form:input path="subject" class="form-control" placeholder="General Studies" />
                                </div>
                            </div>

                            <div class="row g-3 mb-3">
                                <!-- Room -->
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold text-secondary">Room</label>
                                    <form:input path="room" class="form-control" placeholder="Online Classroom" />
                                </div>
                                <!-- Theme Color -->
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold text-secondary">Theme Color</label>
                                    <form:select path="themeColor" class="form-select">
                                        <form:option value="#1a73e8">Blue (Default)</form:option>
                                        <form:option value="#1e8e3e">Green</form:option>
                                        <form:option value="#d93025">Red</form:option>
                                        <form:option value="#f9ab00">Yellow/Amber</form:option>
                                        <form:option value="#9334e6">Purple</form:option>
                                        <form:option value="#e37400">Orange</form:option>
                                        <form:option value="#129eaf">Teal</form:option>
                                    </form:select>
                                </div>
                            </div>

                            <!-- Description -->
                            <div class="mb-4">
                                <label class="form-label fw-semibold text-secondary">Description</label>
                                <form:textarea path="description" class="form-control" rows="3" placeholder="Provide information about course objectives, announcements or guidelines..." />
                            </div>

                            <!-- Notice -->
                            <div class="alert alert-info py-2 px-3 small d-flex align-items-center mb-4">
                                <i class="bi bi-info-circle-fill me-2 fs-5"></i>
                                <span>A unique <strong>Class Code</strong> will be automatically generated upon creation.</span>
                            </div>

                            <!-- Form Actions -->
                            <div class="d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/classroom/list" class="btn btn-light px-4 py-2 border rounded-pill">
                                    Cancel
                                </a>
                                <button type="submit" class="btn btn-create rounded-pill px-4">
                                    <i class="bi bi-check-lg me-1"></i> Create Class
                                </button>
                            </div>

                        </form:form>
                    </div>
                </div>

            </div>
        </div>
    </div>

    <!-- Bootstrap 5 JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
