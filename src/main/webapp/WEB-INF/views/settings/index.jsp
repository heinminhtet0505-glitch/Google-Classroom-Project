<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>${activeTab == 'profile' ? 'My Profile' : 'Settings'} - Classroom</title>
    <%@ include file="/WEB-INF/views/fragments/head.jspf" %>
</head>
<body>
<div class="gc-shell">
    <%@ include file="/WEB-INF/views/fragments/sidebar.jspf" %>

    <div class="gc-main">
        <c:set var="topBackUrl" value="/dashboard" />
        <c:set var="topBackLabel" value="Back to Home" />
        <%@ include file="/WEB-INF/views/fragments/topbar.jspf" %>

        <main class="gc-content">
            <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                <div>
                    <h3 class="fw-bold text-dark mb-0">${activeTab == 'profile' ? 'My Profile' : 'Account Settings'}</h3>
                    <p class="text-muted small mb-0">Manage your personal identity, security, and preferences</p>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <!-- Navigation Tabs -->
            <div class="gc-tabs mt-0 mb-4">
                <a href="${pageContext.request.contextPath}/settings?tab=profile" class="gc-tab ${activeTab == 'profile' ? 'active' : ''}">
                    <i class="bi bi-person-circle me-1"></i> Profile
                </a>
                <a href="${pageContext.request.contextPath}/settings?tab=password" class="gc-tab ${activeTab == 'password' ? 'active' : ''}">
                    <i class="bi bi-shield-lock me-1"></i> Password
                </a>
                <a href="${pageContext.request.contextPath}/settings?tab=notifications" class="gc-tab ${activeTab == 'notifications' ? 'active' : ''}">
                    <i class="bi bi-bell me-1"></i> Notifications
                </a>
                <a href="${pageContext.request.contextPath}/settings?tab=appearance" class="gc-tab ${activeTab == 'appearance' ? 'active' : ''}">
                    <i class="bi bi-palette me-1"></i> Appearance
                </a>
            </div>

            <!-- ==========================================
                 PROFILE SECTION (Redesigned)
                 ========================================== -->
            <c:if test="${activeTab == 'profile'}">
                <form action="${pageContext.request.contextPath}/settings/profile" method="post" enctype="multipart/form-data" id="profileUpdateForm" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />

                    <!-- Profile Cover & Header Identity Card -->
                    <div class="gc-card overflow-hidden mb-4">
                        <div class="gc-profile-cover ${user.role == 'TEACHER' ? 'gc-profile-cover-teacher' : (user.role == 'ADMIN' ? 'gc-profile-cover-admin' : '')}"></div>

                        <div class="gc-profile-header-body">
                            <div class="d-flex flex-wrap align-items-end justify-content-between gap-3">
                                <div class="d-flex flex-wrap align-items-end gap-3">
                                    <div class="gc-profile-avatar-wrap">
                                        <div class="gc-profile-avatar" id="profileAvatarPreviewBox">
                                            <c:choose>
                                                <c:when test="${not empty user.avatarUrl}">
                                                    <img src="${user.avatarUrl}" alt="Profile Photo" id="profileAvatarImg" />
                                                </c:when>
                                                <c:otherwise>
                                                    <span id="profileAvatarInitial">${not empty user.name ? fn:toUpperCase(fn:substring(user.name, 0, 1)) : 'U'}</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                        <label for="profileAvatarFileInput" class="gc-profile-camera-btn" title="Upload New Photo">
                                            <i class="bi bi-camera-fill"></i>
                                        </label>
                                        <input type="file" name="avatarFile" id="profileAvatarFileInput" class="d-none" accept="image/png,image/jpeg,image/gif,image/webp" />
                                    </div>

                                    <div class="pt-2">
                                        <div class="d-flex flex-wrap align-items-center gap-2 mb-1">
                                            <h4 class="fw-bold text-dark mb-0"><c:out value="${user.name}" /></h4>
                                            <span class="badge ${user.role == 'TEACHER' ? 'bg-primary bg-opacity-10 text-primary' : (user.role == 'ADMIN' ? 'bg-dark bg-opacity-10 text-dark' : 'bg-success bg-opacity-10 text-success')} rounded-pill px-3 py-1 fw-semibold">
                                                <i class="bi ${user.role == 'TEACHER' ? 'bi-easel2' : (user.role == 'ADMIN' ? 'bi-shield-check' : 'bi-mortarboard')} me-1"></i>
                                                ${user.role}
                                            </span>
                                        </div>
                                        <div class="text-muted small">
                                            <i class="bi bi-envelope me-1"></i><c:out value="${user.email}" />
                                            <c:if test="${not empty user.bio}">
                                                <span class="d-none d-sm-inline"> &bull; <c:out value="${user.bio}" /></span>
                                            </c:if>
                                        </div>
                                        <div id="avatarFileSelectedName" class="small text-success fw-semibold mt-1 d-none"></div>
                                    </div>
                                </div>

                                <div class="d-flex align-items-center gap-2">
                                    <label for="profileAvatarFileInput" class="btn btn-sm gc-btn-outline mb-0" style="cursor: pointer;">
                                        <i class="bi bi-image me-1"></i> Change Photo
                                    </label>
                                    <button type="submit" class="btn btn-sm gc-btn-primary px-3">
                                        <i class="bi bi-check2-circle me-1"></i> Save Profile
                                    </button>
                                </div>
                            </div>
                        </div>
                    </div>

                    <!-- Two-Column Profile Content -->
                    <div class="row g-4 align-items-start">
                        <!-- Left Column: Account Summary -->
                        <div class="col-lg-4">
                            <div class="gc-card p-4 mb-4">
                                <h6 class="fw-bold text-dark mb-3 d-flex align-items-center gap-2">
                                    <i class="bi bi-person-badge-fill text-success"></i>
                                    <span>Account Overview</span>
                                </h6>

                                <div class="gc-profile-meta-item">
                                    <span class="text-muted">Status</span>
                                    <span class="badge bg-success bg-opacity-10 text-success rounded-pill px-2 py-1 fw-semibold">
                                        <i class="bi bi-circle-fill me-1" style="font-size: 0.45rem; vertical-align: middle;"></i>
                                        ${not empty user.accountStatus ? user.accountStatus : 'ACTIVE'}
                                    </span>
                                </div>

                                <div class="gc-profile-meta-item">
                                    <span class="text-muted">Role</span>
                                    <span class="fw-semibold text-dark">${user.role}</span>
                                </div>

                                <c:if test="${user.role != 'ADMIN'}">
                                    <div class="gc-profile-meta-item">
                                        <span class="text-muted">${user.role == 'TEACHER' ? 'Teaching Classes' : 'Enrolled Classes'}</span>
                                        <span class="fw-bold text-success">${profileClassCount != null ? profileClassCount : 0}</span>
                                    </div>
                                </c:if>

                                <div class="gc-profile-meta-item">
                                    <span class="text-muted">Notifications</span>
                                    <span class="fw-semibold ${user.emailNotifications ? 'text-success' : 'text-secondary'}">
                                        ${user.emailNotifications ? 'Enabled' : 'Paused'}
                                    </span>
                                </div>

                                <c:if test="${not empty user.createdAt}">
                                    <div class="gc-profile-meta-item">
                                        <span class="text-muted">Member Since</span>
                                        <span class="text-secondary fw-medium">${fn:substring(user.createdAt, 0, 10)}</span>
                                    </div>
                                </c:if>
                            </div>

                            <div class="gc-card p-4">
                                <h6 class="fw-bold text-dark mb-2">Quick Security</h6>
                                <p class="text-muted small mb-3">Keep your account safe by updating your password regularly.</p>
                                <a href="${pageContext.request.contextPath}/settings?tab=password" class="btn btn-sm gc-btn-outline w-100">
                                    <i class="bi bi-key me-1"></i> Change Password
                                </a>
                            </div>
                        </div>

                        <!-- Right Column: Edit Personal Details -->
                        <div class="col-lg-8">
                            <div class="gc-card p-4">
                                <div class="d-flex justify-content-between align-items-center border-bottom pb-3 mb-4">
                                    <div>
                                        <h5 class="fw-bold text-dark mb-1">Personal Information</h5>
                                        <p class="text-muted small mb-0">Update your display name, email, profile picture, and bio</p>
                                    </div>
                                    <span class="badge bg-light text-secondary border rounded-pill px-3 py-1">Public Profile</span>
                                </div>

                                <div class="row g-3 mb-3">
                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold small text-secondary">Full Name <span class="text-danger">*</span></label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light text-muted"><i class="bi bi-person"></i></span>
                                            <input type="text" name="name" value="${user.name}" class="form-control" minlength="2" maxlength="100" placeholder="Enter your full name" required />
                                            <div class="invalid-feedback">Please enter your full name (2–100 characters).</div>
                                        </div>
                                    </div>

                                    <div class="col-md-6">
                                        <label class="form-label fw-semibold small text-secondary">Email Address <span class="text-danger">*</span></label>
                                        <div class="input-group">
                                            <span class="input-group-text bg-light text-muted"><i class="bi bi-envelope"></i></span>
                                            <input type="email" name="email" value="${user.email}" class="form-control" placeholder="name@example.com" required />
                                            <div class="invalid-feedback">Please enter a valid email address.</div>
                                        </div>
                                    </div>
                                </div>

                                <div class="mb-3">
                                    <label class="form-label fw-semibold small text-secondary">Profile Photo URL (Optional)</label>
                                    <div class="input-group">
                                        <span class="input-group-text bg-light text-muted"><i class="bi bi-link-45deg"></i></span>
                                        <input type="text" name="avatarUrl" id="profileAvatarUrlInput" value="${user.avatarUrl}" class="form-control" placeholder="Paste your reference URL here..." />
                                    </div>
                                    <div class="form-text">Upload an image using the camera icon above, or paste a direct image URL.</div>
                                </div>

                                <div class="mb-4">
                                    <div class="d-flex justify-content-between align-items-center mb-1">
                                        <label class="form-label fw-semibold small text-secondary mb-0">Bio / Headline</label>
                                        <span class="text-muted" style="font-size: 0.74rem;" id="profileBioCounter">0 / 250</span>
                                    </div>
                                    <textarea name="bio" id="profileBioInput" class="form-control" rows="3" maxlength="250" placeholder="Tell your classmates or students a bit about yourself...">${user.bio}</textarea>
                                </div>

                                <hr class="my-4" />

                                <div class="d-flex flex-wrap justify-content-between align-items-center gap-2">
                                    <span class="text-muted small">
                                        <i class="bi bi-shield-check text-success me-1"></i> Changes reflect across classrooms immediately.
                                    </span>
                                    <div class="d-flex gap-2">
                                        <button type="reset" class="btn btn-light border">Reset</button>
                                        <button type="submit" class="btn gc-btn-primary px-4">
                                            <i class="bi bi-check-lg me-1"></i> Save Changes
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </form>

                <script>
                (function () {
                    const fileInput = document.getElementById('profileAvatarFileInput');
                    const previewBox = document.getElementById('profileAvatarPreviewBox');
                    const urlInput = document.getElementById('profileAvatarUrlInput');
                    const bioInput = document.getElementById('profileBioInput');
                    const bioCounter = document.getElementById('profileBioCounter');

                    if (bioInput && bioCounter) {
                        function updateCounter() {
                            bioCounter.textContent = bioInput.value.length + ' / 250';
                        }
                        bioInput.addEventListener('input', updateCounter);
                        updateCounter();
                    }

                    function setAvatarImage(src) {
                        if (!previewBox || !src) return;
                        previewBox.innerHTML = '';
                        const img = document.createElement('img');
                        img.src = src;
                        img.alt = 'Profile Photo Preview';
                        previewBox.appendChild(img);
                    }

                    if (fileInput) {
                        fileInput.addEventListener('change', function () {
                            if (fileInput.files && fileInput.files[0]) {
                                const file = fileInput.files[0];
                                if (file.size > 10 * 1024 * 1024) {
                                    alert('Profile photo must be smaller than 10 MB.');
                                    fileInput.value = '';
                                    return;
                                }
                                const reader = new FileReader();
                                reader.onload = function (ev) {
                                    setAvatarImage(ev.target.result);
                                };
                                reader.readAsDataURL(file);
                            }
                        });
                    }

                    if (urlInput) {
                        urlInput.addEventListener('change', function () {
                            const val = urlInput.value.trim();
                            if (val.startsWith('http://') || val.startsWith('https://') || val.startsWith('/')) {
                                setAvatarImage(val);
                            }
                        });
                    }
                })();
                </script>
            </c:if>

            <!-- ==========================================
                 PASSWORD TAB
                 ========================================== -->
            <c:if test="${activeTab == 'password'}">
                <div class="gc-card p-4">
                    <form action="${pageContext.request.contextPath}/settings/password" method="post" id="settingsPasswordForm" class="needs-validation" style="max-width: 480px;" novalidate>
                        <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                        <div class="mb-3">
                            <label class="form-label fw-semibold small text-secondary">Current Password <span class="text-danger">*</span></label>
                            <input type="password" name="currentPassword" class="form-control" required />
                            <div class="invalid-feedback">Please enter your current password.</div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label fw-semibold small text-secondary">New Password <span class="text-danger">*</span></label>
                            <input type="password" name="newPassword" id="settingsNewPassword" class="form-control" minlength="6" required />
                            <div class="invalid-feedback">New password must be at least 6 characters.</div>
                        </div>
                        <div class="mb-4">
                            <label class="form-label fw-semibold small text-secondary">Confirm New Password <span class="text-danger">*</span></label>
                            <input type="password" name="confirmPassword" id="settingsConfirmPassword" class="form-control" minlength="6" required />
                            <div id="passwordMismatchError" class="text-danger small mt-1 d-none">New passwords do not match.</div>
                        </div>
                        <button type="submit" class="btn gc-btn-primary px-4">Update Password</button>
                    </form>
                </div>
                <script>
                (function () {
                    const f = document.getElementById('settingsPasswordForm');
                    if (!f) return;
                    f.addEventListener('submit', function (e) {
                        const np = document.getElementById('settingsNewPassword');
                        const cp = document.getElementById('settingsConfirmPassword');
                        const err = document.getElementById('passwordMismatchError');
                        if (np && cp && np.value !== cp.value) {
                            e.preventDefault();
                            e.stopPropagation();
                            if (err) err.classList.remove('d-none');
                        } else if (err) {
                            err.classList.add('d-none');
                        }
                    });
                })();
                </script>
            </c:if>

            <!-- ==========================================
                 NOTIFICATIONS TAB
                 ========================================== -->
            <c:if test="${activeTab == 'notifications'}">
                <div class="gc-card p-4">
                    <form action="${pageContext.request.contextPath}/settings/notifications" method="post" style="max-width: 520px;">
                        <input type="hidden" name="_csrf" value="${sessionScope.CSRF_TOKEN}" />
                        <div class="form-check form-switch mb-4">
                            <input class="form-check-input" type="checkbox" id="emailNotiSwitch" name="emailNotifications" value="true" ${user.emailNotifications ? 'checked' : ''}>
                            <label class="form-check-label fw-semibold" for="emailNotiSwitch">
                                Enable Classroom Notifications
                            </label>
                            <div class="text-muted small">Receive alerts for new assignments, class announcements, and graded submissions.</div>
                        </div>
                        <button type="submit" class="btn gc-btn-primary px-4">Save Preferences</button>
                    </form>
                </div>
            </c:if>

            <!-- ==========================================
                 APPEARANCE TAB
                 ========================================== -->
            <c:if test="${activeTab == 'appearance'}">
                <div class="gc-card p-4">
                    <div style="max-width: 520px;">
                        <h6 class="fw-bold text-dark mb-2">Theme Palette</h6>
                        <p class="text-muted small mb-3">Classroom uses the Emerald Learning theme for crisp readability across dashboards, streams, and gradebooks.</p>
                        <div class="d-flex gap-3">
                            <div class="border border-2 border-success rounded-3 p-3 text-center" style="width: 140px;">
                                <div class="rounded-circle bg-success mx-auto mb-2" style="width: 32px; height: 32px;"></div>
                                <div class="fw-semibold small">Emerald (Active)</div>
                            </div>
                        </div>
                    </div>
                </div>
            </c:if>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
</body>
</html>
