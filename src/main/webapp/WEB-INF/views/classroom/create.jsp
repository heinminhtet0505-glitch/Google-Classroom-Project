<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Create Classroom - Classroom</title>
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
            <div class="row justify-content-center">
                <div class="col-lg-8">
                    <div class="gc-card overflow-hidden">
                        <div class="p-4 text-white" style="background: linear-gradient(135deg, #15803d 0%, #10b981 100%);">
                            <div class="d-flex align-items-center gap-2 mb-1">
                                <i class="bi bi-mortarboard-fill fs-3"></i>
                                <h3 class="fw-bold mb-0">Create a Classroom</h3>
                            </div>
                            <p class="mb-0 text-white-50 small">Start a new class and invite your students with an automatically generated class code.</p>
                        </div>

                        <div class="p-4">
                            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

                            <form:form modelAttribute="classObj" action="${pageContext.request.contextPath}/classroom/create" method="post" cssClass="needs-validation" novalidate="true">
                                <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                <div class="mb-3">
                                    <label class="form-label fw-semibold small text-secondary">Class Name <span class="text-danger">*</span></label>
                                    <form:input path="className" class="form-control" placeholder="General Classroom" minlength="2" maxlength="100" required="required" />
                                    <div class="invalid-feedback">Class name must be 2–100 characters.</div>
                                    <form:errors path="className" cssClass="text-danger small d-block mt-1" />
                                </div>

                                <div class="row g-3 mb-3">
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold small text-secondary">Section</label>
                                        <form:input path="section" class="form-control" placeholder=" Section A" />
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold small text-secondary">Subject</label>
                                        <form:input path="subject" class="form-control" placeholder="General Studies" />
                                    </div>
                                </div>

                                <div class="row g-3 mb-3">
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold small text-secondary">Room</label>
                                        <form:input path="room" class="form-control" placeholder="Room No" />
                                    </div>
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold small text-secondary">Theme Color</label>
                                        <form:select path="themeColor" class="form-select">
                                            <form:option value="#10b981">Emerald Green (Default)</form:option>
                                            <form:option value="#16a34a">Forest Green</form:option>
                                            <form:option value="#6366f1">Indigo</form:option>
                                            <form:option value="#0ea5e9">Sky Blue</form:option>
                                            <form:option value="#f59e0b">Amber</form:option>
                                            <form:option value="#9333ea">Purple</form:option>
                                        </form:select>
                                    </div>
                                </div>

                                <div class="mb-4">
                                    <label class="form-label fw-semibold small text-secondary">About This Class</label>
                                    <form:textarea path="description" class="form-control" rows="3" placeholder="Describe course objectives, syllabus, and guidelines..." />
                                </div>

                                <div class="d-flex justify-content-end gap-2">
                                    <a href="${pageContext.request.contextPath}/classroom/list" class="btn gc-btn-outline">Cancel</a>
                                    <button type="submit" class="btn gc-btn-primary px-4">
                                        <i class="bi bi-check-lg me-1"></i> Create Class
                                    </button>
                                </div>
                            </form:form>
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
