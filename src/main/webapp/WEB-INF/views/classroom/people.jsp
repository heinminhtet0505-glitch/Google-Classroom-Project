<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>${classroom.className} - People - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="/classroom/list" />
        <c:set var="topBackLabel" value="Back to My Classes" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <%@ include file="/WEB-INF/views/fragments/classroom-banner.jspf" %>

            <!-- Teachers -->
            <div class="gc-card p-4 mb-4">
                <h5 class="fw-bold text-success border-bottom pb-2 mb-3">Teacher</h5>
                <div class="d-flex align-items-center gap-3">
                    <div class="gc-avatar" style="width: 44px; height: 44px;">
                        ${not empty classroom.teacherName ? fn:toUpperCase(fn:substring(classroom.teacherName, 0, 1)) : 'T'}
                    </div>
                    <div>
                        <div class="fw-bold text-dark">${not empty classroom.teacherName ? classroom.teacherName : 'Instructor'}</div>
                        <div class="text-muted small">Class Instructor</div>
                    </div>
                </div>
            </div>

            <!-- Pending Join Requests (Classroom Teacher Only) -->
            <c:if test="${sessionScope.userRole == 'TEACHER' and sessionScope.userId == classroom.teacherId}">
                <div class="gc-card p-4 mb-4">
                    <div class="d-flex justify-content-between align-items-center border-bottom pb-2 mb-3">
                        <h5 class="fw-bold text-dark mb-0">
                            <i class="bi bi-hourglass-split text-warning me-2"></i>Pending Join Requests
                        </h5>
                        <span class="badge bg-warning bg-opacity-10 text-warning rounded-pill px-3 py-1">
                            ${not empty pendingEnrollments ? fn:length(pendingEnrollments) : 0} pending
                        </span>
                    </div>

                    <c:choose>
                        <c:when test="${not empty pendingEnrollments}">
                            <div class="list-group list-group-flush">
                                <c:forEach var="pe" items="${pendingEnrollments}">
                                    <div class="list-group-item px-0 py-3 d-flex flex-wrap justify-content-between align-items-center gap-3">
                                        <div class="d-flex align-items-center gap-3">
                                            <div class="gc-avatar" style="background: #f59e0b;">
                                                ${not empty pe.studentName ? fn:toUpperCase(fn:substring(pe.studentName, 0, 1)) : 'S'}
                                            </div>
                                            <div>
                                                <div class="fw-semibold text-dark">${not empty pe.studentName ? pe.studentName : 'Student'}</div>
                                                <c:if test="${not empty pe.studentEmail}">
                                                    <div class="text-muted small">${pe.studentEmail}</div>
                                                </c:if>
                                                <div class="text-muted" style="font-size: 0.76rem;">Requested: ${pe.joinedAt}</div>
                                            </div>
                                        </div>
                                        <div class="d-flex align-items-center gap-2">
                                            <form action="${pageContext.request.contextPath}/enrollment/approve/${pe.id}" method="post" class="d-inline">
                                                <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                                <button type="submit" class="btn btn-sm gc-btn-primary rounded-pill px-3">
                                                    <i class="bi bi-check-lg me-1"></i>Approve
                                                </button>
                                            </form>
                                            <form action="${pageContext.request.contextPath}/enrollment/reject/${pe.id}" method="post" class="d-inline" data-confirm="Decline join request from '${pe.studentName}'?">
                                                <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                                <button type="submit" class="btn btn-sm btn-outline-danger rounded-pill px-3">
                                                    Decline
                                                </button>
                                            </form>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <p class="text-muted small mb-0 text-center py-2">
                                No pending join requests right now. Students entering class code <strong>${classroom.classCode}</strong> will appear here for your approval.
                            </p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>

            <!-- Classmates / Enrolled Students -->
            <div class="gc-card p-4">
                <div class="d-flex justify-content-between align-items-center border-bottom pb-2 mb-3">
                    <h5 class="fw-bold text-success mb-0">Students</h5>
                    <span class="badge bg-success bg-opacity-10 text-success rounded-pill px-3 py-1">
                        ${not empty enrollments ? enrollments.size() : 0} students
                    </span>
                </div>

                <!-- Manual Enroll Student (Classroom Teacher Only) -->
                <c:if test="${sessionScope.userRole == 'TEACHER' and sessionScope.userId == classroom.teacherId}">
                    <form action="${pageContext.request.contextPath}/enrollment/create" method="post" id="manualEnrollForm" class="bg-light border rounded-3 p-3 mb-4">
                        <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                        <input type="hidden" name="classroomId" value="${classroom.id}" />
                        <div class="fw-semibold small text-dark mb-2">
                            <i class="bi bi-person-plus-fill text-success me-1"></i> Enroll Student Manually
                        </div>
                        <div class="row g-2 align-items-center">
                            <c:if test="${not empty availableStudents}">
                                <div class="col-md-5">
                                    <select name="studentId" class="form-select form-select-sm" id="manualEnrollStudentSelect">
                                        <option value="">-- Select Registered Student --</option>
                                        <c:forEach var="st" items="${availableStudents}">
                                            <option value="${st.id}">${st.name} (${st.email})</option>
                                        </c:forEach>
                                    </select>
                                </div>
                            </c:if>
                            <div class="${not empty availableStudents ? 'col-md-5' : 'col-md-9'}">
                                <input type="email" name="studentEmail" class="form-control form-control-sm" id="manualEnrollEmailInput" placeholder="Or enter student email..." />
                            </div>
                            <div class="col-md-2 d-grid">
                                <button type="submit" class="btn btn-sm gc-btn-primary">
                                    <i class="bi bi-plus-lg me-1"></i>Enroll
                                </button>
                            </div>
                        </div>
                        <div id="manualEnrollClientError" class="text-danger small mt-2 d-none">
                            Please select a registered student or enter a student email address.
                        </div>
                    </form>
                    <script>
                    (function () {
                        const f = document.getElementById('manualEnrollForm');
                        if (!f) return;
                        f.addEventListener('submit', function (e) {
                            const sel = document.getElementById('manualEnrollStudentSelect');
                            const email = document.getElementById('manualEnrollEmailInput');
                            const err = document.getElementById('manualEnrollClientError');
                            const hasSel = sel && sel.value && sel.value.trim() !== '';
                            const hasEmail = email && email.value && email.value.trim() !== '';
                            if (!hasSel && !hasEmail) {
                                e.preventDefault();
                                if (err) err.classList.remove('d-none');
                            } else if (err) {
                                err.classList.add('d-none');
                            }
                        });
                    })();
                    </script>
                </c:if>

                <c:choose>
                    <c:when test="${not empty enrollments}">
                        <div class="list-group list-group-flush">
                            <c:forEach var="e" items="${enrollments}">
                                <div class="list-group-item px-0 py-3 d-flex justify-content-between align-items-center">
                                    <div class="d-flex align-items-center gap-3">
                                        <div class="gc-avatar" style="background: #3b82f6;">
                                            ${not empty e.studentName ? fn:toUpperCase(fn:substring(e.studentName, 0, 1)) : 'S'}
                                        </div>
                                        <div>
                                            <div class="fw-semibold text-dark">${not empty e.studentName ? e.studentName : 'Student'}</div>
                                            <c:if test="${not empty e.studentEmail}">
                                                <div class="text-muted small">${e.studentEmail}</div>
                                            </c:if>
                                        </div>
                                    </div>
                                    <div class="d-flex align-items-center gap-2">
                                        <span class="text-muted small d-none d-sm-inline">Joined: ${e.joinedAt}</span>
                                        <c:if test="${sessionScope.userRole == 'TEACHER' and sessionScope.userId == classroom.teacherId}">
                                            <a href="${pageContext.request.contextPath}/enrollment/delete/${e.id}" class="btn btn-sm btn-outline-danger rounded-pill px-3" data-confirm="Remove '${e.studentName}' from this classroom?">
                                                Remove
                                            </a>
                                        </c:if>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <p class="text-muted small mb-0 text-center py-3">
                            No approved students yet. Share class code <strong>${classroom.classCode}</strong> and approve join requests above.
                        </p>
                    </c:otherwise>
                </c:choose>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
