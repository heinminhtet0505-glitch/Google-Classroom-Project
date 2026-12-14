<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Edit Announcement - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="/announcement/list" />
        <c:set var="topBackLabel" value="Back to Announcements" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <div class="row justify-content-center">
                <div class="col-lg-8">
                    <div class="gc-card p-4">
                        <h4 class="fw-bold text-dark mb-3"><i class="bi bi-pencil-square text-success me-2"></i>Edit Announcement</h4>

                        <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

                        <form:form modelAttribute="obj" action="${pageContext.request.contextPath}/announcement/update" method="post" enctype="multipart/form-data" cssClass="needs-validation" novalidate="true">
                            <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                            <form:hidden path="id" />
                            <form:hidden path="attachmentUrl" />

                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-secondary">Classroom</label>
                                <form:select path="classroomId" class="form-select" required="required">
                                    <c:forEach var="c" items="${classrooms}">
                                        <form:option value="${c.id}" label="${c.className}" />
                                    </c:forEach>
                                </form:select>
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-secondary">Title</label>
                                <form:input path="title" class="form-control" required="required" />
                                <form:errors path="title" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-secondary">Content</label>
                                <form:textarea path="content" class="form-control" rows="4" required="required" />
                                <form:errors path="content" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <div class="mb-4">
                                <label class="form-label fw-semibold small text-secondary">Replace Attachment (Optional)</label>
                                <input type="file" name="attachmentFile" class="form-control" />
                            </div>

                            <div class="d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/announcement/list" class="btn gc-btn-outline">Cancel</a>
                                <button type="submit" class="btn gc-btn-primary px-4">Update Announcement</button>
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
</body>
</html>
