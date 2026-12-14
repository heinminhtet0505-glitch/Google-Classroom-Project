<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Grade Submission - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="/grade/list" />
        <c:set var="topBackLabel" value="Back to Grades" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <div class="row justify-content-center">
                <div class="col-lg-7">
                    <div class="gc-card p-4">
                        <h4 class="fw-bold text-dark mb-1"><i class="bi bi-award-fill text-success me-2"></i>Grade Submission</h4>
                        <p class="text-muted small mb-4">Enter a numeric score and helpful feedback for the student.</p>

                        <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

                        <c:if test="${not empty submission}">
                            <div class="bg-light border rounded-3 p-3 mb-4 small">
                                <div class="fw-bold text-dark">${submission.assignmentTitle}</div>
                                <div class="text-muted">Student: <strong>${submission.studentName}</strong> &bull; Submitted: ${submission.submittedAt}</div>
                                <c:if test="${not empty submission.notes}">
                                    <div class="mt-2 p-2 bg-white border rounded text-secondary" style="white-space: pre-line;">
                                        <strong>Student Note:</strong> ${submission.notes}
                                    </div>
                                </c:if>
                                <c:if test="${not empty submission.fileUrl}">
                                    <div class="mt-2 d-flex flex-wrap gap-2">
                                        <a href="${submission.fileUrl}" target="_blank" class="btn btn-sm gc-btn-outline">
                                            <i class="bi bi-box-arrow-up-right me-1"></i> Open Submitted Work
                                        </a>
                                        <a href="${submission.fileUrl}" data-download="true" class="btn btn-sm btn-outline-success">
                                            <i class="bi bi-download me-1"></i> Download File
                                        </a>
                                    </div>
                                </c:if>
                            </div>
                        </c:if>

                        <form:form modelAttribute="gradeObj" action="${pageContext.request.contextPath}/grade/create" method="post" cssClass="needs-validation" novalidate="true">
                            <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                            <form:hidden path="id" />

                            <c:choose>
                                <c:when test="${not empty gradeObj.id and not empty gradeObj.submissionId}">
                                    <form:hidden path="submissionId" />
                                </c:when>
                                <c:when test="${not empty submission}">
                                    <form:hidden path="submissionId" value="${submission.id}" />
                                </c:when>
                                <c:otherwise>
                                    <div class="mb-3">
                                        <label class="form-label fw-semibold small text-secondary">Select Submission <span class="text-danger">*</span></label>
                                        <form:select path="submissionId" id="gradeSubmissionSelect" class="form-select" required="required">
                                            <form:option value="" label="-- Choose Student Submission --" />
                                            <c:forEach var="s" items="${submissions}">
                                                <option value="${s.id}" data-max-points="${not empty s.points ? s.points : 100}" ${s.id == gradeObj.submissionId ? 'selected' : ''}>
                                                    ${s.studentName} - ${s.assignmentTitle} (Max: ${not empty s.points ? s.points : 100} pts)
                                                </option>
                                            </c:forEach>
                                        </form:select>
                                    </div>
                                </c:otherwise>
                            </c:choose>

                            <c:set var="resolvedMaxPoints" value="${not empty submission and not empty submission.points ? submission.points : (not empty gradeObj.maxPoints ? gradeObj.maxPoints : 100)}" />
                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-secondary">
                                    Score <span id="maxPointsHint">(out of ${resolvedMaxPoints})</span> <span class="text-danger">*</span>
                                </label>
                                <form:input path="score" id="gradeScoreInput" type="number" step="0.01" min="0" max="${resolvedMaxPoints}" class="form-control" placeholder="No..." required="required" />
                            </div>

                            <div class="mb-4">
                                <label class="form-label fw-semibold small text-secondary">Feedback</label>
                                <form:textarea path="feedback" class="form-control" rows="3" placeholder="Write feedback for the student..." />
                            </div>

                            <div class="d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/grade/list" class="btn gc-btn-outline">Cancel</a>
                                <button type="submit" class="btn gc-btn-primary px-4">Save Grade</button>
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
    const sel = document.getElementById('gradeSubmissionSelect');
    const scoreInput = document.getElementById('gradeScoreInput');
    const hint = document.getElementById('maxPointsHint');
    if (sel && scoreInput && hint) {
        function syncMax() {
            const opt = sel.options[sel.selectedIndex];
            const maxPts = opt ? opt.getAttribute('data-max-points') : null;
            if (maxPts) {
                scoreInput.setAttribute('max', maxPts);
                hint.textContent = '(out of ' + maxPts + ')';
            }
        }
        sel.addEventListener('change', syncMax);
        syncMax();
    }
})();
</script>
</body>
</html>
