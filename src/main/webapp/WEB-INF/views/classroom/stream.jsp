<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>${classroom.className} - Stream - Classroom</title>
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

            <div class="row g-4">
                <!-- Left Column: Stream Feed -->
                <div class="col-lg-8">
                    <!-- Quick Announcement Composer (Owning Teacher Only) -->
                    <c:if test="${sessionScope.userRole == 'TEACHER' and sessionScope.userId == classroom.teacherId}">
                        <div class="gc-card p-3 mb-4">
                            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-2">
                                <span class="fw-semibold text-dark small"><i class="bi bi-megaphone text-success me-1"></i> Post Announcement to ${classroom.className}</span>
                                <a href="${pageContext.request.contextPath}/announcement/create?classroomId=${classroom.id}" class="btn btn-sm gc-btn-primary">
                                    <i class="bi bi-plus-lg me-1"></i> Full Editor
                                </a>
                            </div>
                            <form action="${pageContext.request.contextPath}/announcement/create" method="post" enctype="multipart/form-data" class="needs-validation" novalidate>
                                <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                <input type="hidden" name="classroomId" value="${classroom.id}" />
                                <input type="hidden" name="redirectTo" value="stream" />
                                <div class="mb-2">
                                    <input type="text" name="title" class="form-control form-control-sm" placeholder="Announcement title..." minlength="2" maxlength="150" required />
                                    <div class="invalid-feedback">Please enter an announcement title (2–150 characters).</div>
                                </div>
                                <div class="mb-2">
                                    <textarea name="content" class="form-control form-control-sm" rows="2" placeholder="Share updates, reminders, or materials with your class..." required></textarea>
                                    <div class="invalid-feedback">Announcement content cannot be empty.</div>
                                </div>
                                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                                    <input type="file" name="attachmentFile" class="form-control form-control-sm" style="max-width: 260px;" />
                                    <button type="submit" class="btn btn-sm gc-btn-primary px-3">Post</button>
                                </div>
                            </form>
                        </div>
                    </c:if>

                    <!-- Class Assignments Quick Card (Student & Teacher) -->
                    <c:if test="${not empty upcomingAssignments}">
                        <div class="gc-card p-3 mb-4">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <span class="fw-bold text-dark small"><i class="bi bi-file-earmark-text text-success me-1"></i> Class Assignments</span>
                                <a href="${pageContext.request.contextPath}/classroom/classwork/${classroom.id}" class="small text-success fw-semibold text-decoration-none">Open Classwork</a>
                            </div>
                            <c:forEach var="ca" items="${upcomingAssignments}" begin="0" end="2">
                                <c:set var="cast" value="${assignmentStatusMap[ca.id]}" />
                                <div class="border rounded-3 px-3 py-2 mb-2 bg-light d-flex justify-content-between align-items-center gap-2">
                                    <div class="min-w-0">
                                        <div class="fw-semibold small text-dark text-truncate">${ca.title}</div>
                                        <div class="text-muted" style="font-size: 0.76rem;">
                                            <c:if test="${not empty ca.dueDate}">Due: ${ca.dueDate} &bull; </c:if>
                                            ${ca.points} points
                                        </div>
                                    </div>
                                    <div class="d-flex align-items-center gap-2 flex-shrink-0">
                                        <c:choose>
                                            <c:when test="${sessionScope.userRole == 'STUDENT'}">
                                                <span class="gc-status-pill ${cast == 'Graded' ? 'gc-status-graded' : (cast == 'Submitted' ? 'gc-status-submitted' : (cast == 'Past Due' or cast == 'Closed' or cast == 'Late' ? 'gc-status-pastdue' : 'gc-status-upcoming'))}">
                                                    ${not empty cast ? cast : 'Upcoming'}
                                                </span>
                                                <a href="${pageContext.request.contextPath}/submission/submit/${ca.id}" class="btn btn-sm ${cast == 'Submitted' or cast == 'Late' or cast == 'Graded' or cast == 'Closed' ? 'gc-btn-outline' : 'gc-btn-primary'}">
                                                    ${cast == 'Graded' ? 'View' : (cast == 'Closed' ? 'Closed' : (cast == 'Submitted' or cast == 'Late' ? 'Resubmit' : 'Submit'))}
                                                </a>
                                            </c:when>
                                            <c:otherwise>
                                                <a href="${pageContext.request.contextPath}/submission/list?assignmentId=${ca.id}" class="btn btn-sm gc-btn-outline">
                                                    Submissions
                                                </a>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>

                    <!-- Announcements List -->
                    <c:choose>
                        <c:when test="${not empty announcements}">
                            <c:forEach var="a" items="${announcements}">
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
                                                <div class="text-muted small">${a.createdAt}</div>
                                            </div>
                                        </div>

                                        <c:if test="${sessionScope.userRole == 'TEACHER' and sessionScope.userId == classroom.teacherId}">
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
                                                        <a class="dropdown-item small text-danger" href="${pageContext.request.contextPath}/announcement/delete/${a.id}?classroomId=${classroom.id}&redirectTo=stream" data-confirm="Delete announcement '${a.title}'?">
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
                                            <div class="d-flex align-items-center gap-2 text-truncate">
                                                <i class="bi bi-file-earmark-arrow-down text-success fs-5"></i>
                                                <span class="small fw-semibold text-dark text-truncate">Attached Resource</span>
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

                                    <!-- Comments Thread -->
                                    <c:if test="${not empty comments}">
                                        <div class="mt-3">
                                            <c:forEach var="cm" items="${comments}">
                                                <div class="d-flex align-items-start gap-2 mb-2">
                                                    <div class="gc-avatar" style="width: 30px; height: 30px; font-size: 0.75rem;">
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
                                                        <div class="d-flex justify-content-between align-items-center">
                                                            <span class="fw-semibold small text-dark">${not empty cm.userName ? cm.userName : 'User'}</span>
                                                            <span class="text-muted" style="font-size: 0.72rem;">${cm.createdAt}</span>
                                                        </div>
                                                        <div class="small text-secondary">${cm.commentText}</div>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </div>
                                    </c:if>

                                    <!-- Add Comment Form -->
                                    <form action="${pageContext.request.contextPath}/comment/create" method="post" class="d-flex align-items-center gap-2 mt-3 needs-validation" novalidate>
                                        <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                        <input type="hidden" name="announcementId" value="${a.id}" />
                                        <input type="hidden" name="classroomId" value="${classroom.id}" />
                                        <input type="hidden" name="redirectTo" value="stream" />
                                        <div class="gc-avatar" style="width: 32px; height: 32px; font-size: 0.78rem;">
                                            <c:choose>
                                                <c:when test="${not empty sessionScope.currentUser.avatarUrl}">
                                                    <img src="${fn:escapeXml(sessionScope.currentUser.avatarUrl)}" alt="${fn:escapeXml(not empty sessionScope.userName ? sessionScope.userName : 'User')}" />
                                                </c:when>
                                                <c:otherwise>
                                                    ${not empty sessionScope.userName ? fn:toUpperCase(fn:substring(sessionScope.userName, 0, 1)) : 'U'}
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                        <input type="text" name="commentText" class="form-control form-control-sm rounded-pill px-3" placeholder="Add a comment..." required />
                                        <button type="submit" class="btn btn-sm gc-btn-primary rounded-circle flex-shrink-0" style="width: 32px; height: 32px; padding: 0;" title="Send comment">
                                            <i class="bi bi-send-fill"></i>
                                        </button>
                                    </form>
                                </div>
                            </c:forEach>
                        </c:when>
                        <c:otherwise>
                            <div class="gc-card p-5 text-center">
                                <i class="bi bi-chat-square-dots text-success" style="font-size: 2.8rem;"></i>
                                <h5 class="fw-bold mt-3">No stream posts yet</h5>
                                <p class="text-muted small mb-0">Announcements and class discussions will appear here.</p>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Right Column: About Class & Upcoming -->
                <div class="col-lg-4">
                    <div class="gc-card p-4 mb-4">
                        <h6 class="fw-bold text-dark mb-2">About this class</h6>
                        <p class="text-secondary small mb-3">
                            <c:choose>
                                <c:when test="${not empty classroom.description}">${classroom.description}</c:when>
                                <c:otherwise>Welcome to ${classroom.className}. Stay tuned for announcements, assignments, and learning materials.</c:otherwise>
                            </c:choose>
                        </p>
                        <div class="small text-muted d-flex flex-column gap-2 border-top pt-3">
                            <div><i class="bi bi-person-badge me-2 text-success"></i> Teacher: <strong>${classroom.teacherName}</strong></div>
                            <div><i class="bi bi-people me-2 text-success"></i> Students: <strong>${studentCount}</strong></div>
                            <div><i class="bi bi-key me-2 text-success"></i> Code: <code>${classroom.classCode}</code></div>
                            <c:if test="${sessionScope.userRole == 'TEACHER' and sessionScope.userId == classroom.teacherId and pendingJoinCount != null and pendingJoinCount > 0}">
                                <div class="mt-1">
                                    <a href="${pageContext.request.contextPath}/classroom/people/${classroom.id}" class="btn btn-sm btn-warning bg-opacity-25 border-warning text-dark w-100 rounded-pill fw-semibold">
                                        <i class="bi bi-hourglass-split me-1"></i> ${pendingJoinCount} Pending Join Request${pendingJoinCount > 1 ? 's' : ''}
                                    </a>
                                </div>
                            </c:if>
                        </div>
                    </div>

                    <div class="gc-card p-4">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h6 class="fw-bold text-dark mb-0">Upcoming Work</h6>
                            <a href="${pageContext.request.contextPath}/classroom/classwork/${classroom.id}" class="small text-success fw-semibold text-decoration-none">View all</a>
                        </div>
                        <c:choose>
                            <c:when test="${not empty upcomingAssignments}">
                                <c:forEach var="ua" items="${upcomingAssignments}" begin="0" end="3">
                                    <c:set var="ust" value="${assignmentStatusMap[ua.id]}" />
                                    <div class="border-bottom pb-2 mb-2 d-flex justify-content-between align-items-center gap-2">
                                        <div class="min-w-0">
                                            <c:choose>
                                                <c:when test="${sessionScope.userRole == 'STUDENT'}">
                                                    <a href="${pageContext.request.contextPath}/submission/submit/${ua.id}" class="fw-semibold small text-dark text-decoration-none d-block text-truncate">
                                                        ${ua.title}
                                                    </a>
                                                </c:when>
                                                <c:otherwise>
                                                    <a href="${pageContext.request.contextPath}/submission/list?assignmentId=${ua.id}" class="fw-semibold small text-dark text-decoration-none d-block text-truncate">
                                                        ${ua.title}
                                                    </a>
                                                </c:otherwise>
                                            </c:choose>
                                            <div class="text-muted" style="font-size: 0.78rem;">
                                                <c:choose>
                                                    <c:when test="${not empty ua.dueDate}">Due: ${ua.dueDate}</c:when>
                                                    <c:otherwise>${ua.points} points</c:otherwise>
                                                </c:choose>
                                            </div>
                                        </div>
                                        <c:choose>
                                            <c:when test="${sessionScope.userRole == 'STUDENT'}">
                                                <a href="${pageContext.request.contextPath}/submission/submit/${ua.id}"
                                                   class="btn btn-sm ${ust == 'Submitted' or ust == 'Late' or ust == 'Graded' or ust == 'Closed' ? 'gc-btn-outline' : 'gc-btn-primary'} flex-shrink-0"
                                                   style="padding: 0.25rem 0.65rem; font-size: 0.75rem;">
                                                    ${ust == 'Graded' ? 'View' : (ust == 'Closed' ? 'Closed' : (ust == 'Submitted' or ust == 'Late' ? 'Resubmit' : 'Submit'))}
                                                </a>
                                            </c:when>
                                            <c:otherwise>
                                                <a href="${pageContext.request.contextPath}/submission/list?assignmentId=${ua.id}"
                                                   class="btn btn-sm gc-btn-outline flex-shrink-0"
                                                   style="padding: 0.25rem 0.65rem; font-size: 0.75rem;">
                                                    Review
                                                </a>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <p class="text-muted small mb-0">Woohoo, no work due soon!</p>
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
</body>
</html>
