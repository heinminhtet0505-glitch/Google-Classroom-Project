<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>${not empty assignment ? assignment.title : 'Submit Assignment'} - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="${not empty assignment and not empty assignment.classroomId ? '/classroom/classwork/' += assignment.classroomId : '/assignment/list'}" />
        <c:set var="topBackLabel" value="${not empty assignment and not empty assignment.classroomId ? 'Back to Class' : 'Back to Assignments'}" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <!-- Gradient Hero Banner -->
            <div class="gc-hero-banner-purple">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
                    <div class="d-flex align-items-center gap-3">
                        <div class="gc-hero-icon-box">
                            <i class="bi bi-clipboard-check"></i>
                        </div>
                        <div>
                            <h3 class="fw-bold mb-1 text-white">
                                <c:choose>
                                    <c:when test="${not empty assignment}">${assignment.title}</c:when>
                                    <c:otherwise>Submit Assignment</c:otherwise>
                                </c:choose>
                            </h3>
                            <div class="text-white-50 small">
                                <c:if test="${not empty assignment}">
                                    <c:if test="${not empty assignment.className}">${assignment.className}</c:if>
                                    <c:if test="${not empty assignment.teacherName}"> &bull; Teacher: ${assignment.teacherName}</c:if>
                                    <c:if test="${not empty assignment.topic}"> &bull; ${assignment.topic}</c:if>
                                </c:if>
                                <c:if test="${empty assignment}">Select an assignment below and turn in your work</c:if>
                            </div>
                        </div>
                    </div>

                    <div>
                        <c:choose>
                            <c:when test="${not empty grade}">
                                <span class="badge bg-white text-success rounded-pill px-3 py-2 fw-semibold">
                                    <i class="bi bi-award-fill me-1"></i> GRADED
                                </span>
                            </c:when>
                            <c:when test="${not empty subObj.status}">
                                <span class="badge bg-white text-primary rounded-pill px-3 py-2 fw-semibold">
                                    <i class="bi bi-check-circle-fill me-1"></i> ${subObj.status}
                                </span>
                            </c:when>
                            <c:when test="${isPastDue}">
                                <span class="badge bg-danger text-white rounded-pill px-3 py-2 fw-semibold">
                                    PAST DUE
                                </span>
                            </c:when>
                            <c:otherwise>
                                <span class="badge bg-white bg-opacity-25 text-white rounded-pill px-3 py-2 fw-semibold">
                                    ASSIGNED
                                </span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <c:if test="${not empty success or not empty error or not empty message}">
                <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>
            </c:if>

            <div class="row g-4 align-items-start">
                <!-- Left Column: Instructions & Attached Files -->
                <div class="col-lg-7">
                    <div class="gc-card p-4">
                        <h5 class="fw-bold text-dark mb-3 d-flex align-items-center gap-2">
                            <i class="bi bi-info-circle-fill text-success"></i>
                            <span>Instructions</span>
                        </h5>

                        <c:if test="${not empty grade}">
                            <div class="alert alert-success rounded-3 mb-3">
                                <div class="fw-bold"><i class="bi bi-award-fill me-1"></i> Graded: ${grade.score} / ${not empty assignment ? assignment.points : 100}</div>
                                <c:if test="${not empty grade.feedback}">
                                    <div class="small mt-1">Feedback: ${grade.feedback}</div>
                                </c:if>
                            </div>
                        </c:if>

                        <p class="text-secondary mb-4" style="white-space: pre-line;">
                            <c:choose>
                                <c:when test="${not empty assignment and not empty assignment.description}">${assignment.description}</c:when>
                                <c:otherwise>Complete the assignment requirements and upload your work file, link, or written answer on the right.</c:otherwise>
                            </c:choose>
                        </p>

                        <c:if test="${not empty assignment}">
                            <div class="row g-3 py-3 border-top border-bottom mb-4">
                                <div class="col-sm-6 d-flex align-items-center gap-3">
                                    <div class="rounded-3 bg-primary bg-opacity-10 text-primary d-flex align-items-center justify-content-center flex-shrink-0" style="width: 40px; height: 40px;">
                                        <i class="bi bi-calendar-event fs-5"></i>
                                    </div>
                                    <div>
                                        <div class="fw-bold text-dark small">Due Date</div>
                                        <div class="text-muted small">
                                            ${not empty assignment.dueDate ? fn:replace(assignment.dueDate, 'T', ' • ') : 'No due date'}
                                        </div>
                                    </div>
                                </div>
                                <div class="col-sm-6 d-flex align-items-center gap-3">
                                    <div class="rounded-3 bg-warning bg-opacity-10 text-warning d-flex align-items-center justify-content-center flex-shrink-0" style="width: 40px; height: 40px;">
                                        <i class="bi bi-trophy-fill fs-5"></i>
                                    </div>
                                    <div>
                                        <div class="fw-bold text-dark small">Total Points</div>
                                        <div class="text-muted small">${assignment.points}</div>
                                    </div>
                                </div>
                            </div>
                            <div class="small text-muted mb-4">
                                <i class="bi bi-shield-check text-success me-1"></i>
                                <strong>Submission Policy:</strong>
                                <c:choose>
                                    <c:when test="${assignment.latePolicy == 'BLOCK_LATE'}">Strict deadline (no submissions accepted after due date)</c:when>
                                    <c:otherwise>Late submissions accepted after due date (marked as Late)</c:otherwise>
                                </c:choose>
                            </div>

                            <c:if test="${not empty assignment.attachmentUrl}">
                                <div>
                                    <h6 class="fw-bold text-dark mb-2">Attached Files</h6>
                                    <div class="border rounded-3 p-2 px-3 bg-light d-flex align-items-center justify-content-between gap-2">
                                        <div class="d-flex align-items-center gap-2 min-w-0">
                                            <i class="bi bi-file-earmark-pdf-fill text-danger fs-5 flex-shrink-0"></i>
                                            <span class="small fw-semibold text-dark text-truncate">Reference File</span>
                                        </div>
                                        <div class="d-flex gap-1 flex-shrink-0">
                                            <a href="${assignment.attachmentUrl}" target="_blank" class="btn btn-sm btn-outline-secondary rounded-pill px-3">
                                                <i class="bi bi-box-arrow-up-right me-1"></i> Open
                                            </a>
                                            <a href="${assignment.attachmentUrl}" data-download="true" class="btn btn-sm btn-outline-primary rounded-pill px-3">
                                                <i class="bi bi-download me-1"></i> Download
                                            </a>
                                        </div>
                                    </div>
                                </div>
                            </c:if>
                        </c:if>
                    </div>
                </div>

                <!-- Right Column: Your Work -->
                <div class="col-lg-5">
                    <div class="gc-card p-4">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h5 class="fw-bold text-dark mb-0">Your Work</h5>
                            <c:if test="${not empty subObj.submittedAt}">
                                <span class="small ${subObj.status == 'LATE' ? 'text-danger' : 'text-success'} fw-semibold">
                                    <i class="bi bi-check-circle-fill me-1"></i>${not empty grade ? 'Graded' : (subObj.status == 'LATE' ? 'Submitted Late' : 'Submitted')}
                                </span>
                            </c:if>
                        </div>

                        <c:choose>
                            <c:when test="${isLockedByGrade or not empty grade}">
                                <div class="alert alert-success small rounded-3 mb-3">
                                    <i class="bi bi-lock-fill me-1"></i>
                                    <strong>Locked after Grading:</strong> Your teacher has already graded this submission, so it can no longer be modified or resubmitted.
                                </div>
                                <c:if test="${not empty subObj.fileUrl}">
                                    <div class="mb-3">
                                        <div class="small fw-semibold text-secondary mb-1">Submitted File / Link</div>
                                        <a href="${subObj.fileUrl}" target="_blank" class="btn btn-sm gc-btn-outline w-100">
                                            <i class="bi bi-box-arrow-up-right me-1"></i> View Submitted Work
                                        </a>
                                    </div>
                                </c:if>
                                <c:if test="${not empty subObj.notes}">
                                    <div class="mb-3">
                                        <div class="small fw-semibold text-secondary mb-1">Your Note</div>
                                        <div class="p-2 bg-light border rounded small text-secondary" style="white-space: pre-line;">${subObj.notes}</div>
                                    </div>
                                </c:if>
                                <c:if test="${not empty subObj.submittedAt}">
                                    <div class="small text-muted mb-3">
                                        <i class="bi bi-clock me-1"></i> Submitted: ${fn:replace(subObj.submittedAt, 'T', ' ')}
                                    </div>
                                </c:if>
                                <a href="${pageContext.request.contextPath}/submission/list" class="btn gc-btn-outline w-100 py-2">
                                    <i class="bi bi-list-check me-1"></i> Back to My Submissions
                                </a>
                            </c:when>

                            <c:when test="${isLateBlocked}">
                                <div class="alert alert-danger small rounded-3 mb-3">
                                    <i class="bi bi-clock-history me-1"></i>
                                    <strong>Deadline Passed — Submissions Closed:</strong> Late submissions are not accepted for this assignment.
                                </div>
                                <c:if test="${not empty subObj.fileUrl}">
                                    <div class="mb-3">
                                        <div class="small fw-semibold text-secondary mb-1">Previously Submitted Work</div>
                                        <a href="${subObj.fileUrl}" target="_blank" class="btn btn-sm gc-btn-outline w-100">
                                            <i class="bi bi-box-arrow-up-right me-1"></i> View Submitted Work
                                        </a>
                                    </div>
                                </c:if>
                                <a href="${pageContext.request.contextPath}/assignment/list" class="btn gc-btn-outline w-100 py-2">
                                    Back to Assignments
                                </a>
                            </c:when>

                            <c:otherwise>
                                <c:if test="${isPastDue}">
                                    <div class="alert alert-warning small rounded-3 mb-3">
                                        <i class="bi bi-exclamation-circle-fill me-1"></i>
                                        Deadline has passed. Submitting now will mark your work as <strong>LATE</strong>.
                                    </div>
                                </c:if>

                                <form:form modelAttribute="subObj" action="${pageContext.request.contextPath}/submission/submit" method="post" enctype="multipart/form-data" id="studentSubmitForm" cssClass="needs-validation" novalidate="true">
                                    <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                    <c:choose>
                                        <c:when test="${not empty assignment}">
                                            <form:hidden path="assignmentId" value="${assignment.id}" />
                                        </c:when>
                                        <c:otherwise>
                                            <div class="mb-3">
                                                <label class="form-label fw-semibold small text-secondary">Select Assignment <span class="text-danger">*</span></label>
                                                <form:select path="assignmentId" class="form-select" required="required">
                                                    <form:option value="" label="-- Choose Assignment --" />
                                                    <c:forEach var="a" items="${assignments}">
                                                        <form:option value="${a.id}" label="${not empty a.className ? a.className.concat(' - ').concat(a.title) : a.title}" />
                                                    </c:forEach>
                                                </form:select>
                                                <c:if test="${empty assignments}">
                                                    <div class="form-text text-warning">
                                                        No assignments found in your enrolled classes yet. <a href="${pageContext.request.contextPath}/classroom/join" class="text-success fw-semibold">Join a class</a> first.
                                                    </div>
                                                </c:if>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>

                                    <!-- Drag & Drop Zone -->
                                    <div class="mb-3">
                                        <div class="d-flex justify-content-end mb-1">
                                            <button type="button" id="clearSubmissionFileBtn" class="btn btn-link btn-sm text-danger text-decoration-none p-0 d-none">
                                                <i class="bi bi-x-circle me-1"></i>Clear file
                                            </button>
                                        </div>
                                        <div class="gc-dropzone py-4" data-input-id="submissionFileInput" data-label-id="submissionFileLabel" data-clear-id="clearSubmissionFileBtn">
                                            <i class="bi bi-cloud-arrow-up fs-1 text-primary d-block mb-2"></i>
                                            <div class="fw-semibold text-dark small mb-2" id="submissionFileLabel">
                                                Drag &amp; drop your file here<br>
                                                <span class="text-muted fw-normal">or</span>
                                            </div>
                                            <span class="btn btn-sm btn-light border px-3 fw-semibold">Choose File</span>
                                            <div class="text-muted mt-3" style="font-size: 0.72rem;">
                                                PDF, DOC, DOCX, ZIP, JPG, PNG (Max 50MB)
                                            </div>
                                            <input type="file" name="submissionFile" id="submissionFileInput" class="d-none" />
                                        </div>
                                    </div>

                                    <!-- Work Link URL -->
                                    <div class="mb-3">
                                        <label class="form-label fw-semibold small text-secondary">Or Work Link / URL</label>
                                        <div class="input-group input-group-sm">
                                            <span class="input-group-text bg-light"><i class="bi bi-link-45deg"></i></span>
                                            <form:input path="fileUrl" class="form-control" placeholder="https://github.com/... or Google Drive link" />
                                        </div>
                                    </div>

                                     <!-- Answer / Note to Teacher -->
                                    <div class="mb-3">
                                        <label class="form-label fw-semibold small text-secondary">Answer / Note to Teacher (Optional)</label>
                                        <form:textarea path="notes" id="submissionNotesInput" class="form-control form-control-sm" rows="2" placeholder="Write your answer or message to teacher..." />
                                        <div id="submitWorkClientError" class="text-danger small mt-1 d-none">
                                            Please upload a file, enter a work link URL, or write an answer/note before submitting.
                                        </div>
                                    </div>

                                    <c:if test="${not empty subObj.submittedAt}">
                                        <div class="alert alert-light border small text-muted py-2 px-3 mb-3 d-flex flex-wrap justify-content-between align-items-center gap-2">
                                            <div>
                                                <i class="bi bi-clock-history me-1 text-success"></i>
                                                Last: ${fn:replace(subObj.submittedAt, 'T', ' ')}
                                                <c:if test="${not empty subObj.fileUrl}">
                                                    &bull; <a href="${subObj.fileUrl}" target="_blank" class="text-primary fw-semibold">Open</a>
                                                    &bull; <a href="${subObj.fileUrl}" data-download="true" class="text-success fw-semibold">Download</a>
                                                </c:if>
                                            </div>
                                            <c:if test="${empty grade and not empty subObj.id}">
                                                <a href="${pageContext.request.contextPath}/submission/delete/${subObj.id}"
                                                   class="btn btn-sm btn-outline-danger rounded-pill py-0 px-2"
                                                   data-confirm="Unsubmit your assignment? You will need to submit again before the deadline.">
                                                    Unsubmit
                                                </a>
                                            </c:if>
                                        </div>
                                    </c:if>

                                    <button type="submit" class="btn gc-btn-blue w-100 py-2">
                                        <i class="bi bi-send-fill me-1"></i>
                                        ${not empty subObj.id ? 'Resubmit' : 'Turn In'}
                                    </button>
                                </form:form>
                            </c:otherwise>
                        </c:choose>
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
    const form = document.getElementById('studentSubmitForm');
    if (!form) return;
    form.addEventListener('submit', function (e) {
        const fileIn = document.getElementById('submissionFileInput');
        const urlIn = document.getElementById('fileUrl');
        const notesIn = document.getElementById('submissionNotesInput');
        const err = document.getElementById('submitWorkClientError');
        const hasFile = fileIn && fileIn.files && fileIn.files.length > 0;
        const hasUrl = urlIn && urlIn.value && urlIn.value.trim().length > 0;
        const hasNotes = notesIn && notesIn.value && notesIn.value.trim().length > 0;
        if (!hasFile && !hasUrl && !hasNotes) {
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
