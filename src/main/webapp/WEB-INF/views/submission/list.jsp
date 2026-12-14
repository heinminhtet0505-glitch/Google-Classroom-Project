<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Submissions - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="/assignment/list" />
        <c:set var="topBackLabel" value="Back to Assignments" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                <div>
                    <h3 class="fw-bold text-dark mb-1">
                        <c:choose>
                            <c:when test="${not empty assignment}">Submissions: ${assignment.title}</c:when>
                            <c:when test="${sessionScope.userRole == 'STUDENT'}">My Submissions</c:when>
                            <c:otherwise>Assignment Submissions</c:otherwise>
                        </c:choose>
                    </h3>
                    <p class="text-muted small mb-0">Review submitted files, links, and grading status</p>
                </div>

                <div class="d-flex align-items-center gap-2">
                    <form action="${pageContext.request.contextPath}/submission/list" method="get">
                        <select name="assignmentId" class="form-select form-select-sm rounded-pill" onchange="this.form.submit()">
                            <option value="">All Assignments</option>
                            <c:forEach var="a" items="${assignments}">
                                <option value="${a.id}" ${a.id == selectedAssignmentId ? 'selected' : ''}>${a.title}</option>
                            </c:forEach>
                        </select>
                    </form>

                    <c:if test="${sessionScope.userRole == 'STUDENT'}">
                        <a href="${pageContext.request.contextPath}/submission/submit" class="btn btn-sm gc-btn-primary">
                            <i class="bi bi-plus-lg me-1"></i> Submit Assignment
                        </a>
                    </c:if>
                </div>
            </div>

            <div class="gc-card overflow-hidden">
                <c:choose>
                    <c:when test="${not empty subList}">
                        <div class="table-responsive">
                            <table class="table table-hover align-middle mb-0">
                                <thead class="table-light text-secondary small text-uppercase">
                                    <tr>
                                        <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                            <th class="ps-4">Student</th>
                                        </c:if>
                                        <th class="${sessionScope.userRole == 'STUDENT' ? 'ps-4' : ''}">Assignment</th>
                                        <th>Work</th>
                                        <th>Status</th>
                                        <th>Score</th>
                                        <th>Submitted At</th>
                                        <th class="text-end pe-4">Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="s" items="${subList}">
                                        <c:set var="gr" value="${gradeMap[s.id]}" />
                                        <tr>
                                            <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                                <td class="ps-4 fw-semibold text-dark">${not empty s.studentName ? s.studentName : 'Student'}</td>
                                            </c:if>
                                            <td class="${sessionScope.userRole == 'STUDENT' ? 'ps-4' : ''}">
                                                <c:choose>
                                                    <c:when test="${sessionScope.userRole == 'STUDENT'}">
                                                        <a href="${pageContext.request.contextPath}/submission/submit/${s.assignmentId}" class="fw-semibold text-dark text-decoration-none">
                                                            ${not empty s.assignmentTitle ? s.assignmentTitle : 'Assignment'}
                                                        </a>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div class="fw-semibold text-dark">${not empty s.assignmentTitle ? s.assignmentTitle : 'Assignment'}</div>
                                                    </c:otherwise>
                                                </c:choose>
                                                <c:if test="${not empty s.className}">
                                                    <div class="text-muted" style="font-size: 0.76rem;">
                                                        ${s.className}
                                                        <c:if test="${sessionScope.userRole == 'STUDENT' and not empty s.teacherName}"> &bull; Teacher: ${s.teacherName}</c:if>
                                                    </div>
                                                </c:if>
                                            </td>
                                            <td>
                                                <c:if test="${not empty s.fileUrl}">
                                                    <div class="d-inline-flex flex-wrap gap-1">
                                                        <a href="${s.fileUrl}" target="_blank" class="btn btn-sm gc-btn-outline">
                                                            <i class="bi bi-box-arrow-up-right me-1"></i> Open
                                                        </a>
                                                        <a href="${s.fileUrl}" data-download="true" class="btn btn-sm btn-outline-success" title="Download">
                                                            <i class="bi bi-download"></i>
                                                        </a>
                                                    </div>
                                                </c:if>
                                                <c:if test="${not empty s.notes}">
                                                    <div class="text-muted small mt-1 text-truncate" style="max-width: 240px;" title="${s.notes}">
                                                        <i class="bi bi-chat-left-text me-1"></i>${s.notes}
                                                    </div>
                                                </c:if>
                                            </td>
                                            <td>
                                                <span class="gc-status-pill ${not empty gr ? 'gc-status-graded' : (s.status == 'LATE' ? 'gc-status-pastdue' : 'gc-status-submitted')}">
                                                    ${not empty gr ? 'GRADED' : (not empty s.status ? s.status : 'SUBMITTED')}
                                                </span>
                                            </td>
                                            <td class="fw-semibold">
                                                <c:choose>
                                                    <c:when test="${not empty gr}">${gr.score} / ${not empty s.points ? s.points : 100}</c:when>
                                                    <c:otherwise><span class="text-muted">Pending</span></c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td class="text-muted small">${s.submittedAt}</td>
                                            <td class="text-end pe-4">
                                                <c:choose>
                                                    <c:when test="${sessionScope.userRole == 'TEACHER'}">
                                                        <div class="d-inline-flex align-items-center gap-1">
                                                            <a href="${pageContext.request.contextPath}/grade/create?submissionId=${s.id}" class="btn btn-sm gc-btn-primary">
                                                                ${not empty gr ? 'Edit Grade' : 'Grade'}
                                                            </a>
                                                            <c:if test="${empty gr}">
                                                                <a href="${pageContext.request.contextPath}/submission/delete/${s.id}"
                                                                   class="btn btn-sm btn-light border text-danger"
                                                                   title="Delete Submission"
                                                                   data-confirm="Delete this ungraded submission?">
                                                                    <i class="bi bi-trash"></i>
                                                                </a>
                                                            </c:if>
                                                        </div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div class="d-inline-flex align-items-center gap-1">
                                                            <a href="${pageContext.request.contextPath}/submission/submit/${s.assignmentId}" class="btn btn-sm gc-btn-outline">
                                                                ${not empty gr ? 'View' : 'Resubmit'}
                                                            </a>
                                                            <c:if test="${empty gr}">
                                                                <a href="${pageContext.request.contextPath}/submission/delete/${s.id}"
                                                                   class="btn btn-sm btn-light border text-danger"
                                                                   title="Unsubmit"
                                                                   data-confirm="Remove your submission?">
                                                                    <i class="bi bi-trash"></i>
                                                                </a>
                                                            </c:if>
                                                        </div>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="p-5 text-center">
                            <i class="bi bi-cloud-arrow-up text-success" style="font-size: 3rem;"></i>
                            <h5 class="fw-bold mt-3">No submissions yet</h5>
                            <p class="text-muted small mb-3">Submitted homework will appear here.</p>
                            <c:if test="${sessionScope.userRole == 'STUDENT'}">
                                <a href="${pageContext.request.contextPath}/assignment/list" class="btn gc-btn-primary">
                                    <i class="bi bi-journal-check me-1"></i> View Assignments
                                </a>
                            </c:if>
                        </div>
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
