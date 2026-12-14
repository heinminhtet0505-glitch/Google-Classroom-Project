<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Share Learning Material - Classroom System</title>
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
            background: linear-gradient(135deg, #10b981 0%, #059669 100%);
            color: #ffffff;
            padding: 2rem;
        }
        .btn-upload {
            background-color: #10b981;
            border-color: #10b981;
            color: #ffffff;
            font-weight: 600;
            border-radius: 0.5rem;
            padding: 0.75rem 1.5rem;
        }
        .btn-upload:hover {
            background-color: #059669;
            border-color: #059669;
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
                <a href="${pageContext.request.contextPath}/material/list" class="btn btn-outline-light btn-sm rounded-pill px-3">
                    <i class="bi bi-arrow-left me-1"></i> Back to Materials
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
                            <i class="bi bi-folder-plus fs-2 me-2"></i>
                            <h3 class="fw-bold mb-0">Share Learning Material</h3>
                        </div>
                        <p class="mb-0 text-white-50">Upload lecture slides, syllabus, reference links or reading files.</p>
                    </div>

                    <div class="card-body p-4">
                        <!-- Error Alert -->
                        <c:if test="${not empty error}">
                            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                                <i class="bi bi-exclamation-triangle-fill me-1"></i> ${error}
                                <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                            </div>
                        </c:if>

                        <form:form modelAttribute="materialObj" action="${pageContext.request.contextPath}/material/create" method="post">
                            
                            <!-- Target Classroom -->
                            <div class="mb-3">
                                <label class="form-label fw-semibold text-secondary">Target Classroom <span class="text-danger">*</span></label>
                                <form:select path="classroomId" class="form-select" required="required">
                                    <form:option value="" label="-- Select Classroom --" />
                                    <c:forEach var="c" items="${classrooms}">
                                        <form:option value="${c.id}" label="${c.className} (${c.section})" />
                                    </c:forEach>
                                </form:select>
                            </div>

                            <!-- Title -->
                            <div class="mb-3">
                                <label class="form-label fw-semibold text-secondary">Material Title <span class="text-danger">*</span></label>
                                <form:input path="title" class="form-control" placeholder="e.g. Chapter 1: Introduction to Spring Framework PDF" required="required" />
                            </div>

                            <!-- File URL -->
                            <div class="mb-4">
                                <label class="form-label fw-semibold text-secondary">File / Document URL</label>
                                <div class="input-group">
                                    <span class="input-group-text"><i class="bi bi-link-45deg"></i></span>
                                    <form:input path="fileUrl" class="form-control" placeholder="https://drive.google.com/... or /resources/files/..." />
                                </div>
                                <div class="form-text small text-muted">Provide a cloud storage link (Google Drive, Dropbox) or direct file link.</div>
                            </div>

                            <!-- Form Actions -->
                            <div class="d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/material/list" class="btn btn-light px-4 py-2 border rounded-pill">
                                    Cancel
                                </a>
                                <button type="submit" class="btn btn-upload rounded-pill px-4">
                                    <i class="bi bi-cloud-arrow-up-fill me-1"></i> Share Material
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
