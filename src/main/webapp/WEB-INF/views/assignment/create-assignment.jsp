<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Create Assignment - Classroom System</title>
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
            background: #ffffff;
            overflow: hidden;
        }
        .card-header-custom {
            background: linear-gradient(135deg, #ef4444 0%, #b91c1c 100%);
            color: #ffffff;
            padding: 2rem;
        }
        .btn-assign {
            background-color: #ef4444;
            border-color: #ef4444;
            color: #ffffff;
            font-weight: 600;
            border-radius: 0.5rem;
            padding: 0.75rem 1.5rem;
        }
        .btn-assign:hover {
            background-color: #dc2626;
            border-color: #dc2626;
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
                <a href="${pageContext.request.contextPath}/assignment/list" class="btn btn-outline-light btn-sm rounded-pill px-3">
                    <i class="bi bi-arrow-left me-1"></i> Back to Assignments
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
                            <i class="bi bi-file-earmark-plus-fill fs-2 me-2"></i>
                            <h3 class="fw-bold mb-0">Create Assignment</h3>
                        </div>
                        <p class="mb-0 text-white-50">Set up tasks, guidelines, points, and deadlines for students.</p>
                    </div>

                    <div class="card-body p-4">
                        <!-- Error Alert -->
                        <c:if test="${not empty error}">
                            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                <i class="bi bi-exclamation-triangle-fill me-1"></i> ${error}
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <form:form modelAttribute="assignObj" action="${pageContext.request.contextPath}/assignment/create" method="post">
                            
                            <!-- Target Classroom -->
                            <div class="mb-3">
                                <label class="form-label fw-semibold text-secondary">Target Classroom <span class="text-danger">*</span></label>
                                <form:select path="classroomId" class="form-select" required="required">
                                    <form:option value="" label="Select Classroom" />
                                    <c:forEach var="c" items="${classrooms}">
                                        <form:option value="${c.id}" label="${c.className} (${c.section})" />
                                    </c:forEach>
                                </form:select>
                                <form:errors path="classroomId" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <!-- Title -->
                            <div class="mb-3">
                                <label class="form-label fw-semibold text-secondary">Assignment Title <span class="text-danger">*</span></label>
                                <form:input path="title" class="form-control" placeholder="----------" required="required" />
                                <form:errors path="title" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <!-- Points & Due Date -->
                            <div class="row g-3 mb-3">
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold text-secondary">Total Points</label>
                                    <form:input path="points" type="number" min="0" max="1000" class="form-control" placeholder="100" />
                                    <form:errors path="points" cssClass="text-danger small d-block mt-1" />
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold text-secondary">Due Date & Time</label>
                                    <form:input path="dueDate" type="datetime-local" class="form-control" />
                                </div>
                            </div>

                            <!-- Description / Instructions -->
                            <div class="mb-4">
                                <label class="form-label fw-semibold text-secondary">Instructions / Requirements</label>
                                <form:textarea path="description" class="form-control" rows="4" placeholder="Detail ..." />
                            </div>

                            <!-- Form Actions -->
                            <div class="d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/assignment/list" class="btn btn-light px-4 py-2 border rounded-pill">
                                    Cancel
                                </a>
                                <button type="submit" class="btn btn-assign rounded-pill px-4">
                                    <i class="bi bi-file-earmark-check-fill me-1"></i> Assign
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
