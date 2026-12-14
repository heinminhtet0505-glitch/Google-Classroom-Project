<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Edit Assignment - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="${not empty obj.classroomId ? '/classroom/classwork/' += obj.classroomId : '/assignment/list'}" />
        <c:set var="topBackLabel" value="${not empty obj.classroomId ? 'Back to Classwork' : 'Back to Assignments'}" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <div class="gc-hero-banner-purple">
                <div class="d-flex align-items-center gap-3">
                    <div class="gc-hero-icon-box">
                        <i class="bi bi-pencil-square"></i>
                    </div>
                    <div>
                        <h3 class="fw-bold mb-1 text-white">Edit Assignment</h3>
                        <div class="text-white-50 small">
                            <c:choose>
                                <c:when test="${not empty classroom}">${classroom.className} &bull; ${obj.title}</c:when>
                                <c:otherwise>${obj.title}</c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <div class="gc-card p-4">
                <form:form modelAttribute="obj" action="${pageContext.request.contextPath}/assignment/update" method="post" enctype="multipart/form-data" id="editAssignmentForm" cssClass="needs-validation" novalidate="true">
                    <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                    <form:hidden path="id" />

                    <div class="row g-4">
                        <div class="col-lg-7">
                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-dark">Classroom <span class="text-danger">*</span></label>
                                <form:select path="classroomId" class="form-select" required="required">
                                    <c:forEach var="c" items="${classrooms}">
                                        <form:option value="${c.id}" label="${c.className}" />
                                    </c:forEach>
                                </form:select>
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-dark">Assignment Title <span class="text-danger">*</span></label>
                                <form:input path="title" class="form-control" minlength="2" maxlength="150" required="required" />
                                <div class="invalid-feedback">Assignment title must be 2–150 characters.</div>
                                <form:errors path="title" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-dark">Instructions</label>
                                <form:textarea path="description" class="form-control" rows="5" />
                            </div>

                            <div class="row g-3 mb-3">
                                <div class="col-sm-4">
                                    <label class="form-label fw-semibold small text-dark">Points <span class="text-danger">*</span></label>
                                    <form:input path="points" type="number" min="1" class="form-control" required="required" />
                                </div>
                                <div class="col-sm-4">
                                    <label class="form-label fw-semibold small text-dark">Due Date</label>
                                    <input type="date" id="editDueDatePart" class="form-control" />
                                </div>
                                <div class="col-sm-4">
                                    <label class="form-label fw-semibold small text-dark">Due Time</label>
                                    <input type="time" id="editDueTimePart" class="form-control" />
                                </div>
                                <form:hidden path="dueDate" id="editDueDateCombined" />
                            </div>

                            <div class="row g-3 mb-2">
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold small text-dark">Topic</label>
                                    <form:input path="topic" class="form-control" placeholder="e.g. Spring MVC, Hibernate" />
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold small text-dark">After-Deadline Policy</label>
                                    <form:select path="latePolicy" class="form-select">
                                        <form:option value="ALLOW_LATE" label="Allow Late Submission (Mark as Late)" />
                                        <form:option value="BLOCK_LATE" label="Block Submission After Deadline" />
                                    </form:select>
                                </div>
                            </div>
                        </div>

                        <div class="col-lg-5">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <label class="form-label fw-semibold small text-dark mb-0">Replace Attachment (Optional)</label>
                                <button type="button" id="clearEditFileBtn" class="btn btn-link btn-sm text-danger text-decoration-none p-0 d-none">
                                    <i class="bi bi-x-circle me-1"></i>Clear
                                </button>
                            </div>
                            <div class="gc-dropzone py-4 mb-3" data-input-id="editAttachmentInput" data-label-id="editAttachmentLabel" data-clear-id="clearEditFileBtn">
                                <i class="bi bi-cloud-arrow-up fs-1 text-primary d-block mb-2"></i>
                                <div class="fw-semibold text-dark small mb-2" id="editAttachmentLabel">
                                    Drag &amp; drop files here<br>
                                    <span class="text-muted fw-normal">or</span>
                                </div>
                                <span class="btn btn-sm btn-light border px-3 fw-semibold">Choose Files</span>
                                <input type="file" name="attachmentFile" id="editAttachmentInput" class="d-none" />
                            </div>

                            <div class="mb-2">
                                <label class="form-label fw-semibold small text-secondary">Reference Link / Current File URL</label>
                                <form:input path="attachmentUrl" class="form-control form-control-sm" />
                            </div>
                        </div>
                    </div>

                    <hr class="my-4" />

                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <div class="d-flex align-items-center gap-2">
                            <button type="submit" name="action" value="draft" class="btn gc-btn-outline">
                                <i class="bi bi-save me-1"></i> Save as Draft
                            </button>
                            <a href="${pageContext.request.contextPath}${not empty obj.classroomId ? '/classroom/classwork/' += obj.classroomId : '/assignment/list'}" class="btn btn-light border">
                                Cancel
                            </a>
                        </div>
                        <button type="submit" name="action" value="assign" class="btn gc-btn-primary px-4">
                            <i class="bi bi-check2-circle me-1"></i> Save &amp; Post
                        </button>
                    </div>
                </form:form>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
<script>
(function () {
    const form = document.getElementById('editAssignmentForm');
    const dateInput = document.getElementById('editDueDatePart');
    const timeInput = document.getElementById('editDueTimePart');
    const combined = document.getElementById('editDueDateCombined');

    if (combined && combined.value) {
        const parts = combined.value.split('T');
        if (parts[0]) dateInput.value = parts[0];
        if (parts[1]) timeInput.value = parts[1].substring(0, 5);
    }

    function syncDueDate() {
        if (dateInput.value) {
            const t = timeInput.value ? timeInput.value : '23:59';
            combined.value = dateInput.value + 'T' + t;
        } else {
            combined.value = '';
        }
    }

    dateInput.addEventListener('change', syncDueDate);
    timeInput.addEventListener('change', syncDueDate);
    form.addEventListener('submit', syncDueDate);
})();
</script>
</body>
</html>
