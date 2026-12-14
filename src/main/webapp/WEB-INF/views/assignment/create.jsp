<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Create Assignment - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="${not empty selectedClassroomId ? '/classroom/classwork/' += selectedClassroomId : '/assignment/list'}" />
        <c:set var="topBackLabel" value="${not empty selectedClassroomId ? 'Back to Classwork' : 'Back to Assignments'}" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <!-- Gradient Hero Banner -->
            <div class="gc-hero-banner-purple">
                <div class="d-flex align-items-center gap-3">
                    <div class="gc-hero-icon-box">
                        <i class="bi bi-clipboard-check"></i>
                    </div>
                    <div>
                        <h3 class="fw-bold mb-1 text-white">Create Assignment</h3>
                        <div class="text-white-50 small">
                            <c:choose>
                                <c:when test="${not empty classroom}">
                                    ${classroom.className}
                                    <c:if test="${not empty classroom.subject}"> &bull; ${classroom.subject}</c:if>
                                </c:when>
                                <c:otherwise>Set instructions, points, due date, and optional reference files for your class</c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <div class="gc-card p-4">
                <form:form modelAttribute="assignObj" action="${pageContext.request.contextPath}/assignment/create" method="post" enctype="multipart/form-data" id="createAssignmentForm" cssClass="needs-validation" novalidate="true">
                    <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                    <div class="row g-4">
                        <!-- Left Column: Assignment Details -->
                        <div class="col-lg-7">
                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-dark">Classroom <span class="text-danger">*</span></label>
                                <form:select path="classroomId" class="form-select" required="required">
                                    <form:option value="" label="-- Select Classroom --" />
                                    <c:forEach var="c" items="${classrooms}">
                                        <form:option value="${c.id}" label="${c.className}${not empty c.subject ? ' • '.concat(c.subject) : ''} (${c.classCode})" />
                                    </c:forEach>
                                </form:select>
                                <form:errors path="classroomId" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-dark">Assignment Title <span class="text-danger">*</span></label>
                                <form:input path="title" class="form-control" placeholder="Enter your assignment title here..." minlength="2" maxlength="150" required="required" />
                                <div class="invalid-feedback">Assignment title must be 2–150 characters.</div>
                                <form:errors path="title" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-dark">Instructions <span class="text-danger">*</span></label>
                                <div class="gc-editor-wrap">
                                    <div class="gc-editor-toolbar">
                                        <button type="button" class="gc-toolbar-btn fw-bold" data-md-wrap="**" title="Bold">B</button>
                                        <button type="button" class="gc-toolbar-btn fst-italic" data-md-wrap="*" title="Italic">I</button>
                                        <button type="button" class="gc-toolbar-btn text-decoration-underline" data-md-wrap="__" title="Underline">U</button>
                                        <span class="vr mx-1"></span>
                                        <button type="button" class="gc-toolbar-btn" data-md-prefix="- " title="Bulleted List"><i class="bi bi-list-ul"></i></button>
                                        <button type="button" class="gc-toolbar-btn" data-md-prefix="1. " title="Numbered List"><i class="bi bi-list-ol"></i></button>
                                        <button type="button" class="gc-toolbar-btn" data-md-link="true" title="Insert Link"><i class="bi bi-link-45deg"></i></button>
                                    </div>
                                    <form:textarea path="description" id="instructionsTextarea" class="form-control gc-editor-textarea" rows="5" placeholder="Write your assignment instructions here..." />
                                </div>
                            </div>

                            <div class="row g-3 mb-3">
                                <div class="col-sm-4">
                                    <label class="form-label fw-semibold small text-dark">Points <span class="text-danger">*</span></label>
                                    <form:input path="points" type="number" min="1" class="form-control" required="required" />
                                    <form:errors path="points" cssClass="text-danger small d-block mt-1" />
                                </div>
                                <div class="col-sm-4">
                                    <label class="form-label fw-semibold small text-dark">Due Date</label>
                                    <input type="date" id="dueDatePart" class="form-control" />
                                </div>
                                <div class="col-sm-4">
                                    <label class="form-label fw-semibold small text-dark">Due Time</label>
                                    <input type="time" id="dueTimePart" class="form-control" value="23:59" />
                                </div>
                                <form:hidden path="dueDate" id="dueDateCombined" />
                            </div>

                            <div class="row g-3 mb-2">
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold small text-dark">Topic</label>
                                    <form:input path="topic" class="form-control" list="topicSuggestions" placeholder="Enter assignment topic..." />
                                    <datalist id="topicSuggestions">
                                        <option value="Spring MVC" />
                                        <option value="Hibernate" />
                                        <option value="Database" />
                                        <option value="Java Fundamentals" />
                                        <option value="Project Work" />
                                    </datalist>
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

                        <!-- Right Column: Attach Files (Optional) -->
                        <div class="col-lg-5">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <label class="form-label fw-semibold small text-dark mb-0">Attach Files (Optional)</label>
                                <button type="button" id="clearAssignFileBtn" class="btn btn-link btn-sm text-danger text-decoration-none p-0 d-none">
                                    <i class="bi bi-x-circle me-1"></i>Clear
                                </button>
                            </div>
                            <div class="gc-dropzone py-4 mb-3" data-input-id="assignAttachmentInput" data-label-id="assignAttachmentLabel" data-clear-id="clearAssignFileBtn">
                                <i class="bi bi-cloud-arrow-up fs-1 text-primary d-block mb-2"></i>
                                <div class="fw-semibold text-dark small mb-2" id="assignAttachmentLabel">
                                    Drag &amp; drop files here<br>
                                    <span class="text-muted fw-normal">or</span>
                                </div>
                                <span class="btn btn-sm btn-light border px-3 fw-semibold">Choose Files</span>
                                <div class="text-muted mt-3" style="font-size: 0.74rem;">
                                    Supported: PDF, DOC, DOCX, ZIP, JPG, PNG (Max 50MB)
                                </div>
                                <input type="file" name="attachmentFile" id="assignAttachmentInput" class="d-none" />
                            </div>

                            <div class="mb-2">
                                <label class="form-label fw-semibold small text-secondary">Or Reference Link URL (Optional)</label>
                                <div class="input-group input-group-sm">
                                    <span class="input-group-text bg-light"><i class="bi bi-link-45deg"></i></span>
                                    <form:input path="attachmentUrl" class="form-control" placeholder="Paste your reference URL here..." />
                                </div>
                            </div>
                        </div>
                    </div>

                    <hr class="my-4" />

                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                        <div class="d-flex align-items-center gap-2">
                            <button type="submit" name="action" value="draft" class="btn gc-btn-outline">
                                <i class="bi bi-save me-1"></i> Save Draft
                            </button>
                            <a href="${pageContext.request.contextPath}${not empty selectedClassroomId ? '/classroom/classwork/' += selectedClassroomId : '/assignment/list'}" class="btn btn-light border">
                                Cancel
                            </a>
                        </div>

                        <button type="submit" name="action" value="assign" class="btn gc-btn-primary px-4">
                            <i class="bi bi-send-fill me-1"></i> Assign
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
    const form = document.getElementById('createAssignmentForm');
    const dateInput = document.getElementById('dueDatePart');
    const timeInput = document.getElementById('dueTimePart');
    const combined = document.getElementById('dueDateCombined');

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

    // Formatting toolbar helpers for Instructions textarea
    const textarea = document.getElementById('instructionsTextarea');
    document.querySelectorAll('.gc-toolbar-btn').forEach(function (btn) {
        btn.addEventListener('click', function () {
            if (!textarea) return;
            const start = textarea.selectionStart;
            const end = textarea.selectionEnd;
            const selected = textarea.value.substring(start, end);
            let replacement = selected;
            const wrap = btn.getAttribute('data-md-wrap');
            const prefix = btn.getAttribute('data-md-prefix');
            if (wrap) {
                replacement = wrap + (selected || 'text') + wrap;
            } else if (prefix) {
                replacement = (start > 0 && textarea.value[start - 1] !== '\n' ? '\n' : '') + prefix + (selected || 'item');
            } else if (btn.getAttribute('data-md-link')) {
                replacement = '[' + (selected || 'link text') + '](https://)';
            }
            textarea.setRangeText(replacement, start, end, 'select');
            textarea.focus();
        });
    });
})();
</script>
</body>
</html>
