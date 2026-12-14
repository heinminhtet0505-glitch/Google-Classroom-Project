<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Submit Assignment - Classroom System</title>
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
        .content-card {
            border: 1px solid #e0e0e0;
            border-radius: 0.75rem;
            background: #ffffff;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
            padding: 2rem;
            margin-bottom: 1.5rem;
        }
        .btn-submit {
            background-color: #1a73e8;
            border-color: #1a73e8;
            color: #ffffff;
            font-weight: 600;
            border-radius: 0.5rem;
            padding: 0.75rem 1.5rem;
        }
        .btn-submit:hover {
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
                <a href="${pageContext.request.contextPath}/assignment/list" class="btn btn-outline-light btn-sm rounded-pill px-3">
                    <i class="bi bi-arrow-left me-1"></i> Back to Assignments
                </a>
            </div>
        </div>
    </nav>

    <div class="container py-4">
        <div class="row justify-content-center">
            
            <!-- Left Column: Assignment Details -->
            <div class="col-lg-7 col-md-12">
                <div class="content-card">
                    <c:choose>
                        <c:when test="${not empty assignment}">
                            <div class="d-flex align-items-center gap-2 mb-2">
                                <span class="badge bg-danger rounded-pill px-3 py-1">Assignment</span>
                                <c:if test="${not empty assignment.points}">
                                    <span class="badge bg-warning text-dark rounded-pill px-2 py-1">${assignment.points} Points</span>
                                </c:if>
                            </div>
                            <h3 class="fw-bold text-dark mb-2">${assignment.title}</h3>
                            <c:if test="${not empty assignment.dueDate}">
                                <p class="text-danger small fw-semibold mb-3">
                                    <i class="bi bi-clock me-1"></i> Due: ${assignment.dueDate}
                                </p>
                            </c:if>
                            <hr>
                            <h6 class="fw-bold text-secondary mb-2">Instructions:</h6>
                            <p class="text-secondary" style="white-space: pre-line;">${not empty assignment.description ? assignment.description : 'No detailed instructions provided.'}</p>
                        </c:when>
                        <c:otherwise>
                            <h4 class="fw-bold text-dark">Submit Homework / Task</h4>
                            <p class="text-muted small">Select an assignment and attach your submission link.</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <!-- Right Column: Submission Form (Your Work) -->
            <div class="col-lg-5 col-md-12">
                <div class="content-card">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <h5 class="fw-bold mb-0"><i class="bi bi-cloud-arrow-up text-primary me-2"></i>Your work</h5>
                        <c:if test="${not empty subObj.status}">
                            <span class="badge bg-success rounded-pill px-3 py-1">${subObj.status}</span>
                        </c:if>
                    </div>

                    <!-- Error Alert -->
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger alert-dismissible fade show small" role="alert">
                            <i class="bi bi-exclamation-triangle-fill me-1"></i> ${error}
                            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
                        </div>
                    </c:if>

                    <form:form modelAttribute="subObj" action="${pageContext.request.contextPath}/submission/submit" method="post">
                        
                        <!-- Assignment ID -->
                        <c:choose>
                            <c:when test="${not empty assignment}">
                                <form:hidden path="assignmentId" value="${assignment.id}" />
                            </c:when>
                            <c:otherwise>
                                <div class="mb-3">
                                    <label class="form-label fw-semibold text-secondary small">Select Assignment</label>
                                    <form:select path="assignmentId" class="form-select" required="required">
                                        <form:option value="" label="-- Choose Assignment --" />
                                        <c:forEach var="a" items="${assignments}">
                                            <form:option value="${a.id}" label="${a.title}" />
                                        </c:forEach>
                                    </form:select>
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <!-- File / Work URL -->
                        <div class="mb-4">
                            <label class="form-label fw-semibold text-secondary small">Attach Link or File URL <span class="text-danger">*</span></label>
                            <div class="input-group">
                                <span class="input-group-text"><i class="bi bi-link-45deg"></i></span>
                                <form:input path="fileUrl" class="form-control" placeholder="https://github.com/... or Google Drive Link" required="required" />
                            </div>
                            <form:errors path="fileUrl" cssClass="text-danger small d-block mt-1" />
                            <div class="form-text small text-muted">Paste your project GitHub repository URL, Google Drive link, or work file URL.</div>
                        </div>

                        <!-- Previous submission notice -->
                        <c:if test="${not empty subObj.submittedAt}">
                            <div class="alert alert-light border small text-muted py-2 mb-3">
                                <i class="bi bi-check-circle text-success me-1"></i> Last submitted: ${subObj.submittedAt}
                            </div>
                        </c:if>

                        <div class="d-grid gap-2">
                            <button type="submit" class="btn btn-submit rounded-pill">
                                <i class="bi bi-send-check-fill me-1"></i> ${not empty subObj.id ? 'Resubmit / Turn In Again' : 'Turn In / Submit'}
                            </button>
                            <a href="${pageContext.request.contextPath}/assignment/list" class="btn btn-light border rounded-pill">
                                Cancel
                            </a>
                        </div>

                    </form:form>
                </div>
            </div>

        </div>
    </div>

    <!-- Bootstrap 5 JS -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
