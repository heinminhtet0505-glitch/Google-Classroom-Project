<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Edit Classroom - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="/classroom/stream/${obj.id}" />
        <c:set var="topBackLabel" value="Back to Class" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <div class="row justify-content-center">
                <div class="col-lg-8">
                    <div class="gc-card p-4">
                        <h4 class="fw-bold text-dark mb-3">
                            <i class="bi bi-pencil-square text-success me-2"></i>Edit Classroom
                        </h4>

                        <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

                        <form:form modelAttribute="obj" action="${pageContext.request.contextPath}/classroom/update" method="post" cssClass="needs-validation" novalidate="true">
                            <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                            <form:hidden path="id" />
                            <form:hidden path="classCode" />
                            <form:hidden path="isArchived" />

                            <div class="mb-3">
                                <label class="form-label fw-semibold small text-secondary">Class Name <span class="text-danger">*</span></label>
                                <form:input path="className" class="form-control" minlength="2" maxlength="100" required="required" />
                                <div class="invalid-feedback">Class name must be 2–100 characters.</div>
                                <form:errors path="className" cssClass="text-danger small d-block mt-1" />
                            </div>

                            <div class="row g-3 mb-3">
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold small text-secondary">Section</label>
                                    <form:input path="section" class="form-control" />
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold small text-secondary">Subject</label>
                                    <form:input path="subject" class="form-control" />
                                </div>
                            </div>

                            <div class="row g-3 mb-3">
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold small text-secondary">Room</label>
                                    <form:input path="room" class="form-control" />
                                </div>
                                <div class="col-md-6">
                                    <label class="form-label fw-semibold small text-secondary">Theme Color</label>
                                    <form:select path="themeColor" class="form-select">
                                        <form:option value="#10b981">Emerald Green</form:option>
                                        <form:option value="#16a34a">Forest Green</form:option>
                                        <form:option value="#6366f1">Indigo</form:option>
                                        <form:option value="#0ea5e9">Sky Blue</form:option>
                                        <form:option value="#f59e0b">Amber</form:option>
                                        <form:option value="#9333ea">Purple</form:option>
                                    </form:select>
                                </div>
                            </div>

                            <div class="mb-4">
                                <label class="form-label fw-semibold small text-secondary">Description</label>
                                <form:textarea path="description" class="form-control" rows="3" />
                            </div>

                            <div class="d-flex justify-content-end gap-2">
                                <a href="${pageContext.request.contextPath}/classroom/stream/${obj.id}" class="btn gc-btn-outline">Cancel</a>
                                <button type="submit" class="btn gc-btn-primary px-4">Save Changes</button>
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
