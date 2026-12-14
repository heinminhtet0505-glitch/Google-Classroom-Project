<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>${classroom.className} - Classwork - Classroom</title>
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

            <!-- Classwork Gradient Hero Banner -->
            <div class="gc-hero-banner-purple">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
                    <div class="d-flex align-items-center gap-3">
                        <div class="gc-hero-icon-box">
                            <i class="bi bi-clipboard-check"></i>
                        </div>
                        <div>
                            <h3 class="fw-bold mb-1 text-white">Classwork</h3>
                            <div class="text-white-50 small">
                                ${classroom.className} &bull; Manage assignments and materials
                            </div>
                        </div>
                    </div>

                    <c:if test="${sessionScope.userRole == 'TEACHER'}">
                        <div class="d-flex flex-wrap gap-2">
                            <a href="${pageContext.request.contextPath}/assignment/create?classroomId=${classroom.id}" class="btn gc-btn-primary">
                                <i class="bi bi-plus-lg me-1"></i> Create Assignment
                            </a>
                            <a href="${pageContext.request.contextPath}/material/create?classroomId=${classroom.id}" class="btn btn-light fw-semibold">
                                <i class="bi bi-folder-plus me-1"></i> Upload Material
                            </a>
                        </div>
                    </c:if>
                </div>
            </div>

            <!-- Classroom Navigation Tabs -->
            <div class="gc-tabs mb-3">
                <a href="${pageContext.request.contextPath}/classroom/stream/${classroom.id}" class="gc-tab">
                    <i class="bi bi-chat-square-text me-1"></i> Stream
                </a>
                <a href="${pageContext.request.contextPath}/classroom/classwork/${classroom.id}" class="gc-tab active">
                    <i class="bi bi-journal-bookmark me-1"></i> Classwork
                </a>
                <a href="${pageContext.request.contextPath}/classroom/people/${classroom.id}" class="gc-tab">
                    <i class="bi bi-people me-1"></i> People
                </a>
                <a href="${pageContext.request.contextPath}/grade/list?classroomId=${classroom.id}" class="gc-tab">
                    <i class="bi bi-award me-1"></i> Grades
                </a>
            </div>

            <!-- Classwork Sub-Tabs: Assignments & Materials -->
            <ul class="nav nav-underline mb-4 border-bottom" id="classworkSubTabs" role="tablist">
                <li class="nav-item" role="presentation">
                    <button class="nav-link active fw-semibold text-dark px-3" id="assignments-tab" data-bs-toggle="tab" data-bs-target="#assignments-pane" type="button" role="tab">
                        Assignments
                        <span class="badge rounded-pill bg-success bg-opacity-10 text-success ms-1">${fn:length(assignments)}</span>
                    </button>
                </li>
                <li class="nav-item" role="presentation">
                    <button class="nav-link fw-semibold text-secondary px-3" id="materials-tab" data-bs-toggle="tab" data-bs-target="#materials-pane" type="button" role="tab">
                        Materials
                        <span class="badge rounded-pill bg-secondary bg-opacity-10 text-secondary ms-1">${fn:length(materials)}</span>
                    </button>
                </li>
            </ul>

            <div class="tab-content">
                <!-- Assignments Tab Pane -->
                <div class="tab-pane fade show active" id="assignments-pane" role="tabpanel">
                    <c:choose>
                        <c:when test="${not empty assignments}">
                            <c:forEach var="a" items="${assignments}" varStatus="loop">
                                <div class="gc-list-row">
                                    <div class="d-flex align-items-center gap-3 min-w-0">
                                        <div class="rounded-3 d-flex align-items-center justify-content-center flex-shrink-0"
                                             style="width: 46px; height: 46px; background: ${loop.index % 3 == 0 ? '#f3e8ff' : (loop.index % 3 == 1 ? '#dbeafe' : '#dcfce7')}; color: ${loop.index % 3 == 0 ? '#9333ea' : (loop.index % 3 == 1 ? '#2563eb' : '#16a34a')};">
                                            <i class="bi bi-file-earmark-text fs-5"></i>
                                        </div>
                                        <div class="min-w-0">
                                            <c:choose>
                                                <c:when test="${sessionScope.userRole == 'STUDENT'}">
                                                    <a href="${pageContext.request.contextPath}/submission/submit/${a.id}" class="fw-bold text-dark text-decoration-none d-block text-truncate">${a.title}</a>
                                                </c:when>
                                                <c:otherwise>
                                                    <a href="${pageContext.request.contextPath}/submission/list?assignmentId=${a.id}" class="fw-bold text-dark text-decoration-none d-block text-truncate">${a.title}</a>
                                                </c:otherwise>
                                            </c:choose>
                                            <div class="text-muted small">
                                                <c:if test="${not empty a.dueDate}">Due: ${a.dueDate} &bull; </c:if>
                                                ${a.points} points
                                                <c:if test="${not empty a.topic}">
                                                    &bull; <span class="badge bg-light text-secondary border">${a.topic}</span>
                                                </c:if>
                                                <c:if test="${not empty a.attachmentUrl}">
                                                    &bull; <a href="${a.attachmentUrl}" data-download="true" class="text-success text-decoration-none fw-medium"><i class="bi bi-download"></i> Attachment</a>
                                                </c:if>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="d-flex align-items-center gap-2 flex-shrink-0">
                                        <c:if test="${sessionScope.userRole == 'STUDENT'}">
                                            <c:set var="st" value="${assignmentStatusMap[a.id]}" />
                                            <span class="gc-status-pill ${st == 'Graded' ? 'gc-status-graded' : (st == 'Submitted' ? 'gc-status-submitted' : (st == 'Past Due' or st == 'Closed' or st == 'Late' ? 'gc-status-pastdue' : 'gc-status-upcoming'))}">
                                                ${not empty st ? st : 'Upcoming'}
                                            </span>
                                            <a href="${pageContext.request.contextPath}/submission/submit/${a.id}" class="btn btn-sm ${st == 'Submitted' or st == 'Late' or st == 'Graded' or st == 'Closed' ? 'gc-btn-outline' : 'gc-btn-blue'}">
                                                ${st == 'Graded' ? 'View Grade' : (st == 'Closed' ? 'Closed' : (st == 'Submitted' or st == 'Late' ? 'Resubmit' : 'Submit'))}
                                            </a>
                                        </c:if>

                                        <c:if test="${sessionScope.userRole == 'TEACHER' and sessionScope.userId == classroom.teacherId}">
                                            <c:set var="isDraft" value="${a.status == 'DRAFT'}" />
                                            <span class="gc-status-pill ${isDraft ? 'gc-status-draft' : 'gc-status-posted'}">
                                                <i class="bi bi-circle-fill me-1" style="font-size: 0.45rem; vertical-align: middle;"></i>
                                                ${isDraft ? 'Draft' : 'Posted'}
                                            </span>
                                            <a href="${pageContext.request.contextPath}/submission/list?assignmentId=${a.id}" class="btn btn-sm gc-btn-outline">
                                                Submissions (${submissionCountMap[a.id] != null ? submissionCountMap[a.id] : 0})
                                            </a>
                                            <a href="${pageContext.request.contextPath}/assignment/getbyid/${a.id}" class="btn btn-sm btn-light border" title="Edit">
                                                <i class="bi bi-pencil me-1"></i>Edit
                                            </a>
                                            <a href="${pageContext.request.contextPath}/assignment/delete/${a.id}?classroomId=${classroom.id}"
                                               class="btn btn-sm btn-light border text-danger"
                                               title="Delete"
                                               data-confirm="Delete assignment '${a.title}'? All submissions linked to it will also be removed.">
                                                <i class="bi bi-trash me-1"></i>Delete
                                            </a>
                                            <a href="${pageContext.request.contextPath}/submission/list?assignmentId=${a.id}" class="text-muted ms-1" title="Open Submissions">
                                                <i class="bi bi-chevron-right"></i>
                                            </a>
                                        </c:if>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <div class="gc-card p-5 text-center">
                                <i class="bi bi-journal-text text-success" style="font-size: 2.5rem;"></i>
                                <h6 class="fw-bold mt-3 mb-1">No assignments posted in this class yet</h6>
                                <p class="text-muted small mb-3">Assignments created for this classroom will appear here.</p>
                                <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                    <a href="${pageContext.request.contextPath}/assignment/create?classroomId=${classroom.id}" class="btn btn-sm gc-btn-primary">
                                        <i class="bi bi-plus-lg me-1"></i> Create Assignment
                                    </a>
                                </c:if>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Materials Tab Pane -->
                <div class="tab-pane fade" id="materials-pane" role="tabpanel">
                    <c:choose>
                        <c:when test="${not empty materials}">
                            <c:forEach var="m" items="${materials}">
                                <div class="gc-list-row">
                                    <div class="d-flex align-items-center gap-3">
                                        <span class="gc-file-badge gc-file-doc">DOC</span>
                                        <div>
                                            <div class="fw-bold text-dark">${m.title}</div>
                                            <div class="text-muted small">Uploaded: ${m.uploadedAt}</div>
                                        </div>
                                    </div>
                                    <div class="d-flex align-items-center gap-2">
                                        <c:if test="${not empty m.fileUrl}">
                                            <a href="${m.fileUrl}" target="_blank" class="btn btn-sm btn-light border">
                                                <i class="bi bi-box-arrow-up-right me-1"></i> Open
                                            </a>
                                            <a href="${m.fileUrl}" data-download="true" class="btn btn-sm gc-btn-outline">
                                                <i class="bi bi-download me-1"></i> Download
                                            </a>
                                        </c:if>
                                        <c:if test="${sessionScope.userRole == 'TEACHER' and sessionScope.userId == classroom.teacherId}">
                                            <a href="${pageContext.request.contextPath}/material/getbyid/${m.id}" class="btn btn-sm btn-light border" title="Edit">
                                                <i class="bi bi-pencil"></i>
                                            </a>
                                            <a href="${pageContext.request.contextPath}/material/delete/${m.id}?classroomId=${classroom.id}&redirectTo=classwork"
                                               class="btn btn-sm btn-light border text-danger"
                                               title="Delete"
                                               data-confirm="Delete learning material '${m.title}'?">
                                                <i class="bi bi-trash"></i>
                                            </a>
                                        </c:if>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <div class="gc-card p-5 text-center">
                                <i class="bi bi-folder2-open text-success" style="font-size: 2.5rem;"></i>
                                <h6 class="fw-bold mt-3 mb-1">No learning materials uploaded yet</h6>
                                <p class="text-muted small mb-0">Reference slides and files shared by your teacher will appear here.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
