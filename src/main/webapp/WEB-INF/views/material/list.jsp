<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Learning Materials - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="${not empty classroom ? '/classroom/stream/' += classroom.id : '/dashboard'}" />
        <c:set var="topBackLabel" value="${not empty classroom ? 'Back to Class' : 'Back to Home'}" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                <div>
                    <h3 class="fw-bold text-dark mb-1">Learning Materials</h3>
                    <p class="text-muted small mb-0">Lecture notes, study guides, slides, and shared resources</p>
                </div>

                <div class="d-flex align-items-center gap-2">
                    <form action="${pageContext.request.contextPath}/material/list" method="get">
                        <select name="classroomId" class="form-select form-select-sm rounded-pill" onchange="this.form.submit()">
                            <option value="">All Classes</option>
                            <c:forEach var="c" items="${classrooms}">
                                <option value="${c.id}" ${c.id == selectedClassroomId ? 'selected' : ''}>${c.className}</option>
                            </c:forEach>
                        </select>
                    </form>

                    <c:if test="${sessionScope.userRole == 'TEACHER'}">
                        <a href="${pageContext.request.contextPath}/material/create${not empty selectedClassroomId ? '?classroomId=' += selectedClassroomId : ''}" class="btn btn-sm gc-btn-primary">
                            <i class="bi bi-plus-lg me-1"></i> Upload Material
                        </a>
                    </c:if>
                </div>
            </div>

            <c:choose>
                <c:when test="${not empty materialList}">
                    <c:forEach var="m" items="${materialList}">
                        <c:set var="lowerUrl" value="${fn:toLowerCase(m.fileUrl)}" />
                        <c:set var="lowerTitle" value="${fn:toLowerCase(m.title)}" />
                        <c:set var="isPdf" value="${fn:contains(lowerUrl, '.pdf') or fn:contains(lowerTitle, '.pdf')}" />
                        <c:set var="isPpt" value="${fn:contains(lowerUrl, '.ppt') or fn:contains(lowerTitle, '.ppt')}" />
                        <c:set var="isDoc" value="${fn:contains(lowerUrl, '.doc') or fn:contains(lowerTitle, '.doc')}" />

                        <div class="gc-list-row">
                            <div class="d-flex align-items-center gap-3 min-w-0">
                                <c:choose>
                                    <c:when test="${isPdf}">
                                        <span class="gc-file-badge gc-file-pdf">PDF</span>
                                    </c:when>
                                    <c:when test="${isPpt}">
                                        <span class="gc-file-badge gc-file-ppt">PPT</span>
                                    </c:when>
                                    <c:when test="${isDoc}">
                                        <span class="gc-file-badge gc-file-doc">DOC</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="gc-file-badge gc-file-link">FILE</span>
                                    </c:otherwise>
                                </c:choose>

                                <div class="min-w-0">
                                    <div class="fw-bold text-dark text-truncate">${m.title}</div>
                                    <div class="text-muted small">
                                        <span class="fw-medium text-success">${not empty m.className ? m.className : 'Class'}</span>
                                        &bull; ${not empty m.teacherName ? m.teacherName : 'Instructor'}
                                        <c:if test="${not empty m.uploadedAt}"> &bull; ${m.uploadedAt}</c:if>
                                    </div>
                                </div>
                            </div>

                            <div class="d-flex align-items-center gap-2 flex-shrink-0">
                                <c:if test="${not empty m.fileUrl}">
                                    <a href="${m.fileUrl}" target="_blank" class="btn btn-sm btn-light border rounded-circle text-secondary" title="Open">
                                        <i class="bi bi-box-arrow-up-right"></i>
                                    </a>
                                    <a href="${m.fileUrl}" data-download="true" class="btn btn-sm btn-light border rounded-circle text-primary" title="Download">
                                        <i class="bi bi-download"></i>
                                    </a>
                                </c:if>
                                <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                    <a href="${pageContext.request.contextPath}/material/getbyid/${m.id}" class="btn btn-sm btn-light border rounded-circle" title="Edit">
                                        <i class="bi bi-pencil"></i>
                                    </a>
                                    <a href="${pageContext.request.contextPath}/material/delete/${m.id}" class="btn btn-sm btn-light border rounded-circle text-danger" title="Delete" data-confirm="Delete learning material '${m.title}'?">
                                        <i class="bi bi-trash"></i>
                                    </a>
                                </c:if>
                            </div>
                        </div>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <div class="gc-card p-5 text-center">
                        <i class="bi bi-folder2-open text-success" style="font-size: 3rem;"></i>
                        <h5 class="fw-bold mt-3">No learning materials shared yet</h5>
                        <p class="text-muted small mb-3">Uploaded lecture slides, tutorials, and guides will appear here.</p>
                        <c:if test="${sessionScope.userRole == 'TEACHER'}">
                            <a href="${pageContext.request.contextPath}/material/create" class="btn gc-btn-primary">
                                <i class="bi bi-plus-lg me-1"></i> Upload Material
                            </a>
                        </c:if>
                    </div>
                </c:otherwise>
            </c:choose>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
