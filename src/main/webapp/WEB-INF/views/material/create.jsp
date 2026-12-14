<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Upload Material - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="/material/list" />
        <c:set var="topBackLabel" value="Back to Materials" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <div class="row justify-content-center">
                <div class="col-lg-8">
                    <div class="gc-card p-4">
                        <h4 class="fw-bold text-dark mb-1"><i class="bi bi-cloud-upload-fill text-success me-2"></i>Upload Learning Material</h4>
                        <p class="text-muted small mb-4">Upload a PDF, document, slide deck, or attach a resource link.</p>

                        <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

                        <form:form modelAttribute="materialObj" action="${pageContext.request.contextPath}/material/create" method="post" enctype="multipart/form-data" id="createMaterialForm" cssClass="needs-validation" novalidate="true">
                            <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-secondary">Classroom <span class="text-danger">*</span></label>
                                <form:select path="classroomId" class="form-select" required="required">
                                    <form:option value="" label="-- Select Classroom --" />
                                    <c:forEach var="c" items="${classrooms}">
                                        <form:option value="${c.id}" label="${c.className} (${c.classCode})" />
                                    </c:forEach>
                                </form:select>
                                <div class="invalid-feedback">Please select a classroom.</div>
                                <form:errors path="classroomId" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-secondary">Material Title <span class="text-danger">*</span></label>
                                <form:input path="title" class="form-control" placeholder="Enter your title hear..." minlength="2" maxlength="150" required="required" />
                                <div class="invalid-feedback">Material title must be 2–150 characters.</div>
                                <form:errors path="title" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <div class="mb-3">
                                <div class="d-flex justify-content-between align-items-center mb-1">
                                    <label class="form-label fw-semibold small text-secondary mb-0">Upload File</label>
                                    <button type="button" id="clearMaterialFileBtn" class="btn btn-link btn-sm text-danger text-decoration-none p-0 d-none">
                                        <i class="bi bi-x-circle me-1"></i>Clear
                                    </button>
                                </div>
                                <div class="gc-dropzone" data-input-id="materialFileInput" data-label-id="materialFileLabel" data-clear-id="clearMaterialFileBtn">
                                    <i class="bi bi-file-earmark-arrow-up fs-1 text-success d-block mb-2"></i>
                                    <div class="fw-semibold text-dark small" id="materialFileLabel">
                                        Drag &amp; Drop material file here<br>
                                        <span class="text-muted fw-normal">or click to browse</span>
                                    </div>
                                    <div class="text-muted mt-2" style="font-size: 0.74rem;">
                                        Supported: PDF, DOC, DOCX, PPT, PPTX, ZIP, JPG, PNG (Max 50MB)
                                    </div>
                                    <input type="file" name="materialFile" id="materialFileInput" class="d-none" />
                                </div>
                            </div>

                            <div class="mb-4">
                                <label class="form-label fw-semibold small text-secondary">Or Resource URL (Optional)</label>
                                <form:input path="fileUrl" id="materialUrlInput" class="form-control" placeholder="Paste your reference URL here..." />
                                <div id="materialSourceError" class="text-danger small mt-1 d-none">Please upload a file or provide a resource URL.</div>
                            </div>

                            <div class="d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/material/list" class="btn gc-btn-outline">Cancel</a>
                                <button type="submit" class="btn gc-btn-primary px-4">Upload Material</button>
                            </div>
                        </form:form>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
<script>
(function () {
    const form = document.getElementById('createMaterialForm');
    if (!form) return;
    form.addEventListener('submit', function (e) {
        const fileIn = document.getElementById('materialFileInput');
        const urlIn = document.getElementById('materialUrlInput');
        const err = document.getElementById('materialSourceError');
        const hasFile = fileIn && fileIn.files && fileIn.files.length > 0;
        const hasUrl = urlIn && urlIn.value && urlIn.value.trim().length > 0;
        if (!hasFile && !hasUrl) {
            e.preventDefault();
            e.stopPropagation();
            if (err) err.classList.remove('d-none');
        } else if (err) {
            err.classList.add('d-none');
        }
    });
})();
</script>
</body>
</html>
