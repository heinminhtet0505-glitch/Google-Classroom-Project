<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Teacher Approvals &amp; Invitations - Admin - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <div class="gc-hero-banner-purple">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
                    <div class="d-flex align-items-center gap-3">
                        <div class="gc-hero-icon-box">
                            <i class="bi bi-shield-check"></i>
                        </div>
                        <div>
                            <h3 class="fw-bold mb-1 text-white">Teacher Approvals &amp; Invitations</h3>
                            <div class="text-white-50 small">Approve teacher account requests and issue secure teacher invitation codes</div>
                        </div>
                    </div>
                    <div class="d-flex gap-2">
                        <span class="badge bg-white bg-opacity-25 text-white rounded-pill px-3 py-2">
                            Teachers: ${fn:length(activeTeachers)}
                        </span>
                        <span class="badge bg-white bg-opacity-25 text-white rounded-pill px-3 py-2">
                            Students: ${studentCount}
                        </span>
                    </div>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <div class="row g-4">
                <!-- Left Column: Pending Teacher Approvals -->
                <div class="col-lg-6">
                    <div class="gc-card p-4 h-100">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h5 class="fw-bold text-dark mb-0">
                                <i class="bi bi-hourglass-split text-warning me-2"></i>Pending Teacher Requests
                            </h5>
                            <span class="badge bg-warning bg-opacity-10 text-warning rounded-pill px-3 py-1">
                                ${fn:length(pendingTeachers)} pending
                            </span>
                        </div>

                        <c:choose>
                            <c:when test="${not empty pendingTeachers}">
                                <c:forEach var="pt" items="${pendingTeachers}">
                                    <div class="border rounded-3 p-3 mb-2 d-flex flex-wrap justify-content-between align-items-center gap-2">
                                        <div>
                                            <div class="fw-bold text-dark">${pt.name}</div>
                                            <div class="text-muted small">${pt.email}</div>
                                            <c:if test="${not empty pt.bio}">
                                                <div class="text-secondary small mt-1">${pt.bio}</div>
                                            </c:if>
                                        </div>
                                        <div class="d-flex gap-2">
                                            <form action="${pageContext.request.contextPath}/admin/teachers/approve/${pt.id}" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                                <button type="submit" class="btn btn-sm gc-btn-primary">
                                                    <i class="bi bi-check-lg me-1"></i>Approve
                                                </button>
                                            </form>
                                            <form action="${pageContext.request.contextPath}/admin/teachers/reject/${pt.id}" method="post" data-confirm="Reject teacher request for '${pt.name}'?">
                                                <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                                <button type="submit" class="btn btn-sm btn-outline-danger">
                                                    Reject
                                                </button>
                                            </form>
                                        </div>
                                    </div>
                                </c:forEach>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center text-muted py-4 small">
                                    <i class="bi bi-check2-circle text-success fs-2 d-block mb-2"></i>
                                    No pending teacher approval requests right now.
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>

                <!-- Right Column: Generate & Manage Teacher Invitations -->
                <div class="col-lg-6">
                    <div class="gc-card p-4 h-100">
                        <h5 class="fw-bold text-dark mb-3">
                            <i class="bi bi-envelope-plus text-primary me-2"></i>Generate Teacher Invitation
                        </h5>

                        <form action="${pageContext.request.contextPath}/admin/invitations/create" method="post" class="row g-2 mb-4 needs-validation" novalidate>
                            <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                            <div class="col-sm-7">
                                <input type="email" name="invitedEmail" class="form-control form-control-sm" placeholder="Restrict to email (optional)" />
                                <div class="invalid-feedback">Please enter a valid email address.</div>
                            </div>
                            <div class="col-sm-2">
                                <input type="number" name="validDays" value="7" min="1" max="90" class="form-control form-control-sm" title="Valid days" required />
                            </div>
                            <div class="col-sm-3 d-grid">
                                <button type="submit" class="btn btn-sm gc-btn-primary">Generate</button>
                            </div>
                        </form>

                        <h6 class="fw-bold text-secondary small text-uppercase mb-2">Issued Invitation Codes</h6>
                        <c:choose>
                            <c:when test="${not empty invitations}">
                                <div class="table-responsive">
                                    <table class="table table-sm align-middle mb-0 small">
                                        <thead class="table-light">
                                            <tr>
                                                <th>Code</th>
                                                <th>Email</th>
                                                <th>Status</th>
                                                <th class="text-end">Action</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="inv" items="${invitations}">
                                                <tr>
                                                    <td><code>${inv.inviteCode}</code></td>
                                                    <td class="text-muted">${not empty inv.invitedEmail ? inv.invitedEmail : 'Any'}</td>
                                                    <td>
                                                        <span class="badge ${inv.used ? 'bg-secondary' : 'bg-success'} rounded-pill">
                                                            ${inv.used ? 'Used' : 'Active'}
                                                        </span>
                                                    </td>
                                                    <td class="text-end">
                                                        <form action="${pageContext.request.contextPath}/admin/invitations/delete/${inv.id}" method="post" class="d-inline" data-confirm="Delete invitation code '${inv.inviteCode}'?">
                                                            <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                                                            <button type="submit" class="btn btn-sm btn-link text-danger p-0" title="Delete Invitation">
                                                                <i class="bi bi-trash"></i>
                                                            </button>
                                                        </form>
                                                    </td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <p class="text-muted small mb-0">No invitation codes issued yet.</p>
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
