<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags/form" prefix="form" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Join Classroom - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="/classroom/list" />
        <c:set var="topBackLabel" value="Back to Enrolled Classes" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <div class="row justify-content-center mt-2">
                <div class="col-md-8 col-lg-5">
                    <div class="gc-card p-4 p-md-5 text-center">
                        <div class="gc-stat-icon bg-primary bg-opacity-10 text-primary mx-auto mb-3" style="width: 68px; height: 68px; font-size: 2rem;">
                            <i class="bi bi-people-fill"></i>
                        </div>
                        <h4 class="fw-bold text-dark mb-2">Join a Classroom</h4>
                        <p class="text-muted small mb-4">
                            Enter the 7-character class code from your teacher. Your teacher must approve your request before you can enter the classroom.
                        </p>

                        <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

                        <form:form modelAttribute="joinObj" action="${pageContext.request.contextPath}/classroom/join" method="post" cssClass="needs-validation" novalidate="true">
                            <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                            <div class="mb-3 text-start">
                                <label class="form-label fw-semibold small text-secondary">Class Code <span class="text-danger">*</span></label>
                                <form:input path="classCode" class="form-control form-control-lg text-center fw-semibold" placeholder="e.g. a1b2c3d" minlength="5" maxlength="15" required="required" autocomplete="off" />
                                <div class="invalid-feedback text-center">Please enter a valid class code (5–15 characters).</div>
                                <form:errors path="classCode" cssClass="text-danger small d-block mt-1 text-center" />
                            </div>
                            <div class="d-grid gap-2">
                                <button type="submit" class="btn gc-btn-primary py-2">
                                    <i class="bi bi-box-arrow-in-right me-1"></i> Request to Join
                                </button>
                                <a href="${pageContext.request.contextPath}/classroom/list" class="btn btn-light border">Cancel</a>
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
