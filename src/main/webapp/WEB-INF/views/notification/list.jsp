<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Notifications - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="${sessionScope.userRole == 'ADMIN' ? '/admin/teachers' : '/dashboard'}" />
        <c:set var="topBackLabel" value="${sessionScope.userRole == 'ADMIN' ? 'Back to Approvals' : 'Back to Home'}" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                <div>
                    <h3 class="fw-bold text-dark mb-1">Notifications</h3>
                    <p class="text-muted small mb-0">Stay updated on new assignments, grades, and announcements</p>
                </div>
                <c:if test="${not empty notiList}">
                    <a href="${pageContext.request.contextPath}/notification/read-all" class="text-success fw-semibold text-decoration-none small">
                        Mark all as read <i class="bi bi-arrow-right ms-1"></i>
                    </a>
                </c:if>
            </div>

            <div class="gc-card overflow-hidden">
                <c:choose>
                    <c:when test="${not empty notiList}">
                        <div class="list-group list-group-flush">
                            <c:forEach var="n" items="${notiList}">
                                <c:set var="lowerTitle" value="${fn:toLowerCase(n.title)}" />
                                <c:set var="isGrade" value="${fn:contains(lowerTitle, 'grade')}" />
                                <c:set var="isAssign" value="${fn:contains(lowerTitle, 'assignment')}" />

                                <div class="list-group-item p-3 px-4 d-flex justify-content-between align-items-center gap-3 ${not n.isRead ? 'bg-success bg-opacity-10' : ''}">
                                    <div class="d-flex align-items-center gap-3 min-w-0">
                                        <c:choose>
                                            <c:when test="${isGrade}">
                                                <div class="rounded-circle bg-success text-white d-flex align-items-center justify-content-center flex-shrink-0" style="width: 42px; height: 42px;">
                                                    <i class="bi bi-check-lg fs-5"></i>
                                                </div>
                                            </c:when>
                                            <c:when test="${isAssign}">
                                                <div class="rounded-circle bg-primary text-white d-flex align-items-center justify-content-center flex-shrink-0" style="width: 42px; height: 42px;">
                                                    <i class="bi bi-bell-fill"></i>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="rounded-circle text-white d-flex align-items-center justify-content-center flex-shrink-0" style="width: 42px; height: 42px; background: #9333ea;">
                                                    <i class="bi bi-info-lg fs-5"></i>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>

                                        <div class="min-w-0">
                                            <div class="fw-bold text-dark">
                                                ${n.title}
                                                <c:if test="${not n.isRead}">
                                                    <span class="badge bg-success rounded-pill ms-2" style="font-size: 0.65rem;">NEW</span>
                                                </c:if>
                                            </div>
                                            <div class="text-muted small text-truncate">${n.message}</div>
                                        </div>
                                    </div>

                                    <div class="d-flex align-items-center gap-2 flex-shrink-0">
                                        <span class="text-muted small d-none d-sm-inline">${n.createdAt}</span>
                                        <c:if test="${not n.isRead}">
                                            <a href="${pageContext.request.contextPath}/notification/read/${n.id}" class="btn btn-sm gc-btn-outline" title="Mark as read">
                                                <i class="bi bi-check2"></i>
                                            </a>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/notification/delete/${n.id}" class="btn btn-sm btn-light border rounded-circle text-danger" title="Delete" data-confirm="Delete this notification?">
                                            <i class="bi bi-trash"></i>
                                        </a>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="p-5 text-center">
                            <i class="bi bi-bell text-success" style="font-size: 3rem;"></i>
                            <h5 class="fw-bold mt-3">You're all caught up!</h5>
                            <p class="text-muted small mb-0">No notifications right now.</p>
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
