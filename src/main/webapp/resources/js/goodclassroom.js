document.addEventListener('DOMContentLoaded', function () {
    // 1. Automatically inject CSRF token into every POST form
    const csrfMeta = document.querySelector('meta[name="_csrf"]');
    const csrfToken = csrfMeta ? csrfMeta.getAttribute('content') : '';
    if (csrfToken) {
        function ensureCsrfInput(form) {
            if (!form || (form.getAttribute('method') || '').toLowerCase() !== 'post') {
                return;
            }
            let input = form.querySelector('input[name="_csrf"]');
            if (!input) {
                input = document.createElement('input');
                input.type = 'hidden';
                input.name = '_csrf';
                form.appendChild(input);
            }
            input.value = csrfToken;
        }
        document.querySelectorAll('form').forEach(ensureCsrfInput);
        document.addEventListener('submit', function (e) {
            if (e.target && e.target.tagName === 'FORM') {
                ensureCsrfInput(e.target);
            }
        }, true);
    }

    // 2. Desktop & Mobile full sidebar toggle
    const toggleBtns = Array.from(document.querySelectorAll('.js-sidebar-toggle'));
    const sidebar = document.getElementById('gcSidebar');
    const backdrop = document.getElementById('gcSidebarBackdrop');
    function syncAria(expanded) {
        toggleBtns.forEach(function (btn) {
            btn.setAttribute('aria-expanded', String(expanded));
        });
    }
    function closeMobileSidebar() {
        if (sidebar) sidebar.classList.remove('open');
        if (backdrop) backdrop.classList.remove('show');
        if (window.innerWidth < 992) syncAria(false);
    }
    if (toggleBtns.length > 0 && sidebar) {
        if (window.innerWidth >= 992) {
            syncAria(!document.body.classList.contains('gc-sidebar-collapsed'));
        }
        toggleBtns.forEach(function (btn) {
            btn.addEventListener('click', function () {
                if (window.innerWidth >= 992) {
                    const collapsed = document.body.classList.toggle('gc-sidebar-collapsed');
                    localStorage.setItem('gcSidebarCollapsed', collapsed ? 'true' : 'false');
                    syncAria(!collapsed);
                } else {
                    const isOpen = sidebar.classList.toggle('open');
                    if (backdrop) backdrop.classList.toggle('show', isOpen);
                    syncAria(isOpen);
                }
            });
        });
        if (backdrop) {
            backdrop.addEventListener('click', closeMobileSidebar);
        }
        document.addEventListener('click', function (e) {
            if (window.innerWidth < 992 && sidebar.classList.contains('open')) {
                const clickedToggle = toggleBtns.some(function (b) { return b.contains(e.target); });
                if (!sidebar.contains(e.target) && !clickedToggle) {
                    closeMobileSidebar();
                }
            }
        });
    }

    // 3. Global Bootstrap Delete Confirmation Modal for [data-confirm]
    let pendingConfirmAction = null;
    let confirmModalInstance = null;
    function getConfirmModal() {
        if (confirmModalInstance || typeof bootstrap === 'undefined' || !bootstrap.Modal) {
            return confirmModalInstance;
        }
        const wrapper = document.createElement('div');
        wrapper.innerHTML =
            '<div class="modal fade" id="gcConfirmModal" tabindex="-1" aria-hidden="true">' +
            '  <div class="modal-dialog modal-dialog-centered">' +
            '    <div class="modal-content border-0 shadow rounded-4">' +
            '      <div class="modal-header border-0 pb-0">' +
            '        <h5 class="modal-title fw-bold text-dark"><i class="bi bi-exclamation-triangle-fill text-danger me-2"></i>Confirm Action</h5>' +
            '        <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>' +
            '      </div>' +
            '      <div class="modal-body text-secondary small" id="gcConfirmModalMessage"></div>' +
            '      <div class="modal-footer border-0 pt-0">' +
            '        <button type="button" class="btn btn-sm btn-light border px-3" data-bs-dismiss="modal">Cancel</button>' +
            '        <button type="button" class="btn btn-sm btn-danger px-3 fw-semibold" id="gcConfirmModalProceed">Delete / Confirm</button>' +
            '      </div>' +
            '    </div>' +
            '  </div>' +
            '</div>';
        document.body.appendChild(wrapper.firstChild);
        const modalEl = document.getElementById('gcConfirmModal');
        confirmModalInstance = new bootstrap.Modal(modalEl);
        document.getElementById('gcConfirmModalProceed').addEventListener('click', function () {
            const action = pendingConfirmAction;
            pendingConfirmAction = null;
            confirmModalInstance.hide();
            if (typeof action === 'function') {
                action();
            }
        });
        return confirmModalInstance;
    }

    document.addEventListener('click', function (e) {
        const trigger = e.target.closest('a[data-confirm], button[data-confirm]');
        if (!trigger) return;
        const msg = trigger.getAttribute('data-confirm');
        if (!msg) return;

        if (trigger.tagName === 'BUTTON' && trigger.form && trigger.form.dataset.confirmed === 'true') {
            return;
        }
        e.preventDefault();
        const modal = getConfirmModal();
        if (!modal) {
            if (window.confirm(msg)) {
                if (trigger.tagName === 'A') {
                    window.location.href = trigger.href;
                } else if (trigger.form) {
                    trigger.form.dataset.confirmed = 'true';
                    trigger.form.submit();
                }
            }
            return;
        }
        document.getElementById('gcConfirmModalMessage').textContent = msg;
        pendingConfirmAction = function () {
            if (trigger.tagName === 'A') {
                window.location.href = trigger.href;
            } else if (trigger.form) {
                trigger.form.dataset.confirmed = 'true';
                trigger.form.submit();
            }
        };
        modal.show();
    });

    document.addEventListener('submit', function (e) {
        const form = e.target;
        if (!form || form.tagName !== 'FORM') return;
        const msg = form.getAttribute('data-confirm');
        if (!msg || form.dataset.confirmed === 'true') return;
        e.preventDefault();
        const modal = getConfirmModal();
        if (!modal) {
            if (window.confirm(msg)) {
                form.dataset.confirmed = 'true';
                form.submit();
            }
            return;
        }
        document.getElementById('gcConfirmModalMessage').textContent = msg;
        pendingConfirmAction = function () {
            form.dataset.confirmed = 'true';
            form.submit();
        };
        modal.show();
    });

    // 4. Client-side Bootstrap Form Validation (.needs-validation)
    document.querySelectorAll('form.needs-validation').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });

    // 5. Enhance local /files/ download links to trigger attachment download
    document.querySelectorAll('a[data-download="true"]').forEach(function (link) {
        const href = link.getAttribute('href');
        if (href && href.indexOf('/files/') !== -1 && href.indexOf('download=true') === -1) {
            link.setAttribute('href', href + (href.indexOf('?') === -1 ? '?download=true' : '&download=true'));
        }
    });

    // 6. Password visibility toggle
    document.querySelectorAll('[data-toggle-password]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const targetId = btn.getAttribute('data-toggle-password');
            const input = document.getElementById(targetId);
            const icon = btn.querySelector('i');
            if (!input) return;
            if (input.type === 'password') {
                input.type = 'text';
                if (icon) {
                    icon.classList.remove('bi-eye');
                    icon.classList.add('bi-eye-slash');
                }
            } else {
                input.type = 'password';
                if (icon) {
                    icon.classList.remove('bi-eye-slash');
                    icon.classList.add('bi-eye');
                }
            }
        });
    });

    // 7. Copy class code pill
    document.querySelectorAll('[data-copy-code]').forEach(function (el) {
        el.addEventListener('click', function () {
            const code = el.getAttribute('data-copy-code');
            if (!code) return;
            if (navigator.clipboard) {
                navigator.clipboard.writeText(code).then(function () {
                    const label = el.querySelector('.copy-label');
                    if (label) {
                        const prev = label.textContent;
                        label.textContent = 'Copied!';
                        setTimeout(function () { label.textContent = prev; }, 1500);
                    }
                });
            }
        });
    });

    // 8. Live avatar preview in Settings
    const avatarInput = document.querySelector('input[name="avatarFile"]');
    if (avatarInput) {
        avatarInput.addEventListener('change', function () {
            if (avatarInput.files && avatarInput.files[0]) {
                const label = document.getElementById('avatarFileSelectedName');
                if (label) {
                    label.textContent = 'Selected: ' + avatarInput.files[0].name;
                    label.classList.remove('d-none');
                }
            }
        });
    }

    // 9. Drag & drop file uploader
    document.querySelectorAll('.gc-dropzone').forEach(function (zone) {
        const inputId = zone.getAttribute('data-input-id');
        const labelId = zone.getAttribute('data-label-id');
        const clearId = zone.getAttribute('data-clear-id');
        const fileInput = document.getElementById(inputId);
        const fileLabel = document.getElementById(labelId);
        const clearBtn = clearId ? document.getElementById(clearId) : null;
        if (!fileInput) return;

        const defaultHtml = fileLabel ? fileLabel.innerHTML : '';

        function showSelectedFile(file) {
            const maxBytes = 50 * 1024 * 1024;
            if (file && file.size > maxBytes) {
                alert('File is too large. Maximum allowed size is 50 MB.');
                resetSelectedFile();
                return;
            }
            if (fileLabel && file) {
                const sizeKb = Math.max(1, Math.round(file.size / 1024));
                fileLabel.textContent = 'Selected: ' + file.name + ' (' + sizeKb + ' KB)';
                fileLabel.classList.add('text-success', 'fw-semibold');
            }
            if (clearBtn) {
                clearBtn.classList.remove('d-none');
            }
        }

        function resetSelectedFile() {
            fileInput.value = '';
            if (fileLabel) {
                fileLabel.innerHTML = defaultHtml;
                fileLabel.classList.remove('text-success');
            }
            if (clearBtn) {
                clearBtn.classList.add('d-none');
            }
        }

        fileInput.addEventListener('click', function (e) {
            e.stopPropagation();
        });

        zone.addEventListener('click', function () {
            fileInput.click();
        });

        fileInput.addEventListener('change', function () {
            if (fileInput.files && fileInput.files.length > 0) {
                showSelectedFile(fileInput.files[0]);
            } else {
                resetSelectedFile();
            }
        });

        if (clearBtn) {
            clearBtn.addEventListener('click', function (e) {
                e.preventDefault();
                e.stopPropagation();
                resetSelectedFile();
            });
        }

        zone.addEventListener('dragover', function (e) {
            e.preventDefault();
            zone.classList.add('dragover');
        });

        zone.addEventListener('dragleave', function () {
            zone.classList.remove('dragover');
        });

        zone.addEventListener('drop', function (e) {
            e.preventDefault();
            zone.classList.remove('dragover');
            if (e.dataTransfer && e.dataTransfer.files && e.dataTransfer.files.length > 0) {
                const dt = new DataTransfer();
                dt.items.add(e.dataTransfer.files[0]);
                fileInput.files = dt.files;
                showSelectedFile(e.dataTransfer.files[0]);
            }
        });
    });
});
