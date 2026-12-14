<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Announcements - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="${not empty classroom ? '/classroom/stream/' += classroom.id : '/classroom/list'}" />
        <c:set var="topBackLabel" value="${not empty classroom ? 'Back to Class' : 'Back to My Classes'}" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>
            <div class="row g-4">
                <div class="col-lg-8">
                    <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                        <div class="d-flex align-items-center gap-2">
                            <h3 class="fw-bold text-dark mb-0">
                                <c:choose>
                                    <c:when test="${not empty classroom}">${classroom.className}</c:when>
                                    <c:otherwise>Announcements</c:otherwise>
                                </c:choose>
                            </h3>
                        </div>

                        <div class="d-flex align-items-center gap-2">
                            <form action="${pageContext.request.contextPath}/announcement/list" method="get">
                                <select name="classroomId" class="form-select form-select-sm rounded-pill" onchange="this.form.submit()">
                                    <option value="">All Classes</option>
                                    <c:forEach var="c" items="${classrooms}">
                                        <option value="${c.id}" ${c.id == selectedClassroomId ? 'selected' : ''}>${c.className}</option>
                                    </c:forEach>
                                </select>
                            </form>
                            <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                <a href="${pageContext.request.contextPath}/announcement/create${not empty selectedClassroomId ? '?classroomId=' += selectedClassroomId : ''}" class="btn btn-sm gc-btn-primary">
                                    <i class="bi bi-plus-lg me-1"></i> Post Announcement
                                </a>
                            </c:if>
                        </div>
                    </div>

                    <c:choose>
                        <c:when test="${not empty announcementList}">
                            <c:forEach var="a" items="${announcementList}">
                                <c:set var="comments" value="${commentsMap[a.id]}" />
                                <div class="gc-card p-4 mb-3">
                                    <div class="d-flex justify-content-between align-items-start mb-3">
                                        <div class="d-flex align-items-center gap-3">
                                            <div class="gc-avatar">
                                                <c:choose>
                                                    <c:when test="${not empty a.teacherAvatarUrl}">
                                                        <img src="${fn:escapeXml(a.teacherAvatarUrl)}" alt="${fn:escapeXml(not empty a.teacherName ? a.teacherName : 'Instructor')}" />
                                                    </c:when>
                                                    <c:otherwise>
                                                        ${not empty a.teacherName ? fn:toUpperCase(fn:substring(a.teacherName, 0, 1)) : 'T'}
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                            <div>
                                                <div class="fw-bold text-dark">${not empty a.teacherName ? a.teacherName : 'Instructor'}</div>
                                                <div class="text-muted small">
                                                    ${a.createdAt} &bull;
                                                    <span class="text-success fw-medium">${not empty a.className ? a.className : 'Class'}</span>
                                                </div>
                                            </div>
                                        </div>

                                        <c:if test="${sessionScope.userRole == 'TEACHER'}">
                                            <div class="dropdown">
                                                <button class="btn btn-sm btn-light rounded-circle border-0" type="button" data-bs-toggle="dropdown">
                                                    <i class="bi bi-three-dots-vertical"></i>
                                                </button>
                                                <ul class="dropdown-menu dropdown-menu-end shadow-sm border-0">
                                                    <li>
                                                        <a class="dropdown-item small" href="${pageContext.request.contextPath}/announcement/getbyid/${a.id}">
                                                            <i class="bi bi-pencil me-2"></i> Edit
                                                        </a>
                                                    </li>
                                                    <li>
                                                        <a class="dropdown-item small text-danger" href="${pageContext.request.contextPath}/announcement/delete/${a.id}" data-confirm="Delete announcement '${a.title}'?">
                                                            <i class="bi bi-trash me-2"></i> Delete
                                                        </a>
                                                    </li>
                                                </ul>
                                            </div>
                                        </c:if>
                                    </div>

                                    <h6 class="fw-bold text-dark mb-1">${a.title}</h6>
                                    <p class="text-secondary mb-3" style="white-space: pre-line;">${a.content}</p>

                                    <c:if test="${not empty a.attachmentUrl}">
                                        <div class="border rounded-3 p-2 px-3 mb-3 bg-light d-flex flex-wrap align-items-center justify-content-between gap-2">
                                            <div class="d-flex align-items-center gap-2">
                                                <i class="bi bi-file-earmark-arrow-down text-success fs-5"></i>
                                                <span class="small fw-semibold text-dark">Attached Resource</span>
                                            </div>
                                            <div class="d-flex gap-1">
                                                <a href="${a.attachmentUrl}" target="_blank" class="btn btn-sm btn-outline-secondary rounded-pill px-3">
                                                    <i class="bi bi-box-arrow-up-right me-1"></i> Open
                                                </a>
                                                <a href="${a.attachmentUrl}" data-download="true" class="btn btn-sm btn-outline-success rounded-pill px-3">
                                                    <i class="bi bi-download me-1"></i> Download
                                                </a>
                                            </div>
                                        </div>
                                    </c:if>

                                    <div class="d-flex align-items-center gap-3 text-muted small pb-2 border-bottom">
                                        <span><i class="bi bi-chat-left-text me-1"></i> ${fn:length(comments)} comments</span>
                                    </div>

                                    <c:if test="${not empty comments}">
                                        <div class="mt-3">
                                            <c:forEach var="cm" items="${comments}">
                                                <div class="d-flex align-items-start gap-2 mb-2">
                                                    <div class="gc-avatar" style="width: 28px; height: 28px; font-size: 0.72rem;">
                                                        <c:choose>
                                                            <c:when test="${not empty cm.userAvatarUrl}">
                                                                <img src="${fn:escapeXml(cm.userAvatarUrl)}" alt="${fn:escapeXml(not empty cm.userName ? cm.userName : 'User')}" />
                                                            </c:when>
                                                            <c:otherwise>
                                                                ${not empty cm.userName ? fn:toUpperCase(fn:substring(cm.userName, 0, 1)) : 'U'}
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </div>
                                                    <div class="bg-light rounded-3 px-3 py-2 flex-grow-1">
                                                        <div class="fw-semibold small text-dark">${not empty cm.userName ? cm.userName : 'User'}</div>
                                                        <div class="small text-secondary">${cm.commentText}</div>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </c:if>

                                    <form action="${pageContext.request.contextPath}/comment/create" method="post" class="d-flex align-items-center gap-2 mt-3 needs-validation" novalidate>
                                        <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                        <input type="hidden" name="announcementId" value="${a.id}" />
                                        <input type="hidden" name="classroomId" value="${selectedClassroomId}" />
                                        <input type="text" name="commentText" class="form-control form-control-sm rounded-pill px-3" placeholder="Add a comment..." required />
                                        <button type="submit" class="btn btn-sm gc-btn-primary rounded-circle flex-shrink-0" style="width: 32px; height: 32px; padding: 0;">
                                            <i class="bi bi-send-fill"></i>
                                        </button>
                                    </form>
                                </div>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <div class="gc-card p-5 text-center">
                                <i class="bi bi-megaphone text-success" style="font-size: 3rem;"></i>
                                <h5 class="fw-bold mt-3">No announcements yet</h5>
                                <p class="text-muted small mb-0">Announcements from your classes will appear here.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Right Column: Class Info Card -->
                <div class="col-lg-4">
                    <div class="gc-card overflow-hidden">
                        <div class="p-4 text-white" style="background: linear-gradient(135deg, #15803d 0%, #10b981 100%);">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <span class="badge bg-white bg-opacity-25 text-white rounded-pill">Classroom</span>
                                <i class="bi bi-laptop fs-3 opacity-75"></i>
                            </div>
                            <h5 class="fw-bold mb-1">
                                <c:choose>
                                    <c:when test="${not empty classroom}">${classroom.className}</c:when>
                                    <c:otherwise>All Class Streams</c:otherwise>
                                </c:choose>
                            </h5>
                            <div class="small text-white-50">
                                <c:choose>
                                    <c:when test="${not empty classroom}">${classroom.subject}</c:when>
                                    <c:otherwise>Stay updated with course posts</c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                        <div class="p-4">
                            <h6 class="fw-bold text-dark mb-2">About this class</h6>
                            <p class="text-secondary small mb-0">
                                <c:choose>
                                    <c:when test="${not empty classroom and not empty classroom.description}">${classroom.description}</c:when>
                                    <c:otherwise>Follow class announcements, download attached guides, and collaborate with your teacher and classmates.</c:otherwise>
                                </c:choose>
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
