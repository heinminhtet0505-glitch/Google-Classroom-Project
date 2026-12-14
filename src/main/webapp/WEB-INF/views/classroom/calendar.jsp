<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Calendar - Classroom</title>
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
            <%@ include file="/WEB-INF/views/fragments/alerts.jspf" %>

            <div class="d-flex flex-wrap justify-content-between align-items-center gap-3 mb-4">
                <div>
                    <h3 class="fw-bold text-dark mb-1"><i class="bi bi-calendar3 text-success me-2"></i>Calendar</h3>
                    <p class="text-muted small mb-0">View class schedules and assignment due dates by month</p>
                </div>
                <div class="d-flex flex-wrap align-items-center gap-2">
                    <select id="calendarClassFilter" class="form-select form-select-sm rounded-pill" style="min-width: 170px;">
                        <option value="">All Classes</option>
                    </select>
                    <c:if test="${sessionScope.userRole == 'TEACHER'}">
                        <a href="${pageContext.request.contextPath}/assignment/create" class="btn btn-sm gc-btn-primary">
                            <i class="bi bi-plus-lg me-1"></i> Create Assignment
                        </a>
                    </c:if>
                </div>
            </div>

            <!-- Store assignment events safely as data elements for calendar rendering -->
            <div id="calendarEventSource" class="d-none">
                <c:forEach var="a" items="${assignments}">
                    <c:if test="${not empty a.dueDate}">
                        <div class="gc-cal-data-item"
                             data-id="${a.id}"
                             data-title="${fn:escapeXml(a.title)}"
                             data-classname="${fn:escapeXml(not empty a.className ? a.className : 'Class')}"
                             data-duedate="${a.dueDate}"
                             data-points="${a.points}"
                             data-status="${a.status}"></div>
                    </c:if>
                </c:forEach>
            </div>

            <div class="row g-4 align-items-start">
                <!-- Left Column: Interactive Monthly Calendar -->
                <div class="col-lg-8">
                    <div class="gc-card p-3 p-md-4">
                        <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
                            <div class="d-flex align-items-center gap-2">
                                <button type="button" id="calPrevBtn" class="btn btn-sm btn-light border rounded-circle" title="Previous Month">
                                    <i class="bi bi-chevron-left"></i>
                                </button>
                                <h5 class="fw-bold text-dark mb-0 px-2" id="calMonthTitle">Calendar</h5>
                                <button type="button" id="calNextBtn" class="btn btn-sm btn-light border rounded-circle" title="Next Month">
                                    <i class="bi bi-chevron-right"></i>
                                </button>
                            </div>
                            <button type="button" id="calTodayBtn" class="btn btn-sm gc-btn-outline rounded-pill px-3">
                                <i class="bi bi-calendar-check me-1"></i> Today
                            </button>
                        </div>

                        <div class="gc-calendar-grid" id="gcCalendarGrid">
                            <div class="gc-calendar-weekday">Sun</div>
                            <div class="gc-calendar-weekday">Mon</div>
                            <div class="gc-calendar-weekday">Tue</div>
                            <div class="gc-calendar-weekday">Wed</div>
                            <div class="gc-calendar-weekday">Thu</div>
                            <div class="gc-calendar-weekday">Fri</div>
                            <div class="gc-calendar-weekday">Sat</div>
                        </div>
                    </div>
                </div>

                <!-- Right Column: Selected Day Schedule & Month Summary -->
                <div class="col-lg-4">
                    <div class="gc-card p-4 mb-4">
                        <div class="d-flex justify-content-between align-items-center border-bottom pb-2 mb-3">
                            <h6 class="fw-bold text-dark mb-0" id="selectedDayTitle">Today's Schedule</h6>
                            <span class="badge bg-success bg-opacity-10 text-success rounded-pill" id="selectedDayCount">0</span>
                        </div>
                        <div id="selectedDayEvents"></div>
                    </div>

                    <div class="gc-card p-4">
                        <div class="d-flex justify-content-between align-items-center border-bottom pb-2 mb-3">
                            <h6 class="fw-bold text-dark mb-0" id="monthScheduleTitle">This Month</h6>
                            <span class="badge bg-light text-secondary border rounded-pill" id="monthScheduleCount">0</span>
                        </div>
                        <div id="monthScheduleList"></div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/resources/js/goodclassroom.js?v=20261206_6"></script>
<script>
(function () {
    const contextPath = '${pageContext.request.contextPath}';
    const isTeacher = '${sessionScope.userRole}' === 'TEACHER';

    const items = Array.from(document.querySelectorAll('.gc-cal-data-item')).map(function (el) {
        const due = el.getAttribute('data-duedate') || '';
        const datePart = due.split('T')[0] || '';
        const timePart = (due.split('T')[1] || '').substring(0, 5);
        return {
            id: el.getAttribute('data-id'),
            title: el.getAttribute('data-title') || 'Assignment',
            className: el.getAttribute('data-classname') || 'Class',
            dueDate: due,
            dateKey: datePart,
            timeText: timePart,
            points: el.getAttribute('data-points') || '100',
            status: el.getAttribute('data-status') || 'POSTED'
        };
    });

    const classFilter = document.getElementById('calendarClassFilter');
    const uniqueClasses = Array.from(new Set(items.map(function (i) { return i.className; }))).sort();
    uniqueClasses.forEach(function (cls) {
        const opt = document.createElement('option');
        opt.value = cls;
        opt.textContent = cls;
        classFilter.appendChild(opt);
    });

    const grid = document.getElementById('gcCalendarGrid');
    const monthTitle = document.getElementById('calMonthTitle');
    const prevBtn = document.getElementById('calPrevBtn');
    const nextBtn = document.getElementById('calNextBtn');
    const todayBtn = document.getElementById('calTodayBtn');
    const selectedDayTitle = document.getElementById('selectedDayTitle');
    const selectedDayCount = document.getElementById('selectedDayCount');
    const selectedDayEvents = document.getElementById('selectedDayEvents');
    const monthScheduleTitle = document.getElementById('monthScheduleTitle');
    const monthScheduleCount = document.getElementById('monthScheduleCount');
    const monthScheduleList = document.getElementById('monthScheduleList');

    const now = new Date();
    let currentYear = now.getFullYear();
    let currentMonth = now.getMonth();
    let selectedDateKey = formatDateKey(now.getFullYear(), now.getMonth(), now.getDate());

    const monthNames = [
        'January', 'February', 'March', 'April', 'May', 'June',
        'July', 'August', 'September', 'October', 'November', 'December'
    ];

    function pad2(n) {
        return n < 10 ? '0' + n : String(n);
    }

    function formatDateKey(y, m, d) {
        return y + '-' + pad2(m + 1) + '-' + pad2(d);
    }

    function getFilteredItems() {
        const cls = classFilter.value;
        return cls ? items.filter(function (i) { return i.className === cls; }) : items;
    }

    function buildEventCard(ev) {
        const card = document.createElement('div');
        card.className = 'border rounded-3 p-2 px-3 mb-2 bg-light';

        const top = document.createElement('div');
        top.className = 'd-flex justify-content-between align-items-start gap-2';

        const left = document.createElement('div');
        left.className = 'min-w-0';

        const titleEl = document.createElement('div');
        titleEl.className = 'fw-bold small text-dark text-truncate';
        titleEl.textContent = ev.title;

        const metaEl = document.createElement('div');
        metaEl.className = 'text-muted';
        metaEl.style.fontSize = '0.75rem';
        metaEl.textContent = ev.className + (ev.timeText ? ' • ' + ev.timeText : '') + ' • ' + ev.points + ' pts';

        left.appendChild(titleEl);
        left.appendChild(metaEl);

        const link = document.createElement('a');
        link.className = 'btn btn-sm ' + (isTeacher ? 'gc-btn-outline' : 'gc-btn-primary') + ' flex-shrink-0';
        link.style.padding = '0.2rem 0.6rem';
        link.style.fontSize = '0.74rem';
        link.href = isTeacher
            ? contextPath + '/submission/list?assignmentId=' + ev.id
            : contextPath + '/submission/submit/' + ev.id;
        link.textContent = isTeacher ? 'Submissions' : 'Open';

        top.appendChild(left);
        top.appendChild(link);
        card.appendChild(top);
        return card;
    }

    function renderSelectedDay(filtered) {
        const dayItems = filtered.filter(function (i) { return i.dateKey === selectedDateKey; });
        const todayKey = formatDateKey(now.getFullYear(), now.getMonth(), now.getDate());
        selectedDayTitle.textContent = selectedDateKey === todayKey ? "Today (" + selectedDateKey + ")" : selectedDateKey;
        selectedDayCount.textContent = String(dayItems.length);
        selectedDayEvents.innerHTML = '';

        if (dayItems.length === 0) {
            const p = document.createElement('p');
            p.className = 'text-muted small mb-0 text-center py-3';
            p.textContent = 'No deadlines scheduled on this date.';
            selectedDayEvents.appendChild(p);
            return;
        }
        dayItems.forEach(function (ev) {
            selectedDayEvents.appendChild(buildEventCard(ev));
        });
    }

    function renderMonthSummary(filtered) {
        const prefix = currentYear + '-' + pad2(currentMonth + 1);
        const monthItems = filtered
            .filter(function (i) { return i.dateKey.indexOf(prefix) === 0; })
            .sort(function (a, b) { return a.dueDate.localeCompare(b.dueDate); });

        monthScheduleTitle.textContent = monthNames[currentMonth] + ' Deadlines';
        monthScheduleCount.textContent = String(monthItems.length);
        monthScheduleList.innerHTML = '';

        if (monthItems.length === 0) {
            const p = document.createElement('p');
            p.className = 'text-muted small mb-0 text-center py-3';
            p.textContent = 'No deadlines in ' + monthNames[currentMonth] + '.';
            monthScheduleList.appendChild(p);
            return;
        }
        monthItems.forEach(function (ev) {
            const row = document.createElement('div');
            row.className = 'd-flex justify-content-between align-items-center gap-2 border-bottom pb-2 mb-2';
            const left = document.createElement('div');
            left.className = 'min-w-0';
            const t = document.createElement('div');
            t.className = 'fw-semibold small text-dark text-truncate';
            t.textContent = ev.title;
            const d = document.createElement('div');
            d.className = 'text-muted';
            d.style.fontSize = '0.74rem';
            d.textContent = ev.dateKey + (ev.timeText ? ' ' + ev.timeText : '') + ' • ' + ev.className;
            left.appendChild(t);
            left.appendChild(d);

            const a = document.createElement('a');
            a.className = 'small text-success fw-semibold text-decoration-none flex-shrink-0';
            a.href = isTeacher
                ? contextPath + '/submission/list?assignmentId=' + ev.id
                : contextPath + '/submission/submit/' + ev.id;
            a.textContent = 'Open';
            row.appendChild(left);
            row.appendChild(a);
            monthScheduleList.appendChild(row);
        });
    }

    function renderCalendar() {
        monthTitle.textContent = monthNames[currentMonth] + ' ' + currentYear;
        Array.from(grid.querySelectorAll('.gc-calendar-cell')).forEach(function (c) { c.remove(); });

        const filtered = getFilteredItems();
        const firstDayOfMonth = new Date(currentYear, currentMonth, 1);
        const startWeekday = firstDayOfMonth.getDay();
        const daysInMonth = new Date(currentYear, currentMonth + 1, 0).getDate();
        const daysInPrevMonth = new Date(currentYear, currentMonth, 0).getDate();
        const todayKey = formatDateKey(now.getFullYear(), now.getMonth(), now.getDate());

        const totalCells = Math.ceil((startWeekday + daysInMonth) / 7) * 7;

        for (let idx = 0; idx < totalCells; idx++) {
            const cell = document.createElement('div');
            cell.className = 'gc-calendar-cell';

            let cellYear = currentYear;
            let cellMonth = currentMonth;
            let dayNumber;
            let outside = false;

            if (idx < startWeekday) {
                dayNumber = daysInPrevMonth - startWeekday + idx + 1;
                cellMonth = currentMonth - 1;
                if (cellMonth < 0) { cellMonth = 11; cellYear--; }
                outside = true;
            } else if (idx >= startWeekday + daysInMonth) {
                dayNumber = idx - (startWeekday + daysInMonth) + 1;
                cellMonth = currentMonth + 1;
                if (cellMonth > 11) { cellMonth = 0; cellYear++; }
                outside = true;
            } else {
                dayNumber = idx - startWeekday + 1;
            }

            const dateKey = formatDateKey(cellYear, cellMonth, dayNumber);
            if (outside) cell.classList.add('gc-cal-outside');
            if (dateKey === todayKey) cell.classList.add('gc-cal-today');
            if (dateKey === selectedDateKey) cell.classList.add('gc-cal-selected');

            const numSpan = document.createElement('span');
            numSpan.className = 'gc-calendar-day-num';
            numSpan.textContent = String(dayNumber);
            cell.appendChild(numSpan);

            const dayEvents = filtered.filter(function (ev) { return ev.dateKey === dateKey; });
            dayEvents.slice(0, 2).forEach(function (ev) {
                const pill = document.createElement('div');
                pill.className = 'gc-calendar-event' + (ev.status === 'DRAFT' ? ' gc-cal-draft' : '');
                pill.title = ev.title + ' (' + ev.className + ')';
                pill.textContent = (ev.timeText ? ev.timeText + ' ' : '') + ev.title;
                cell.appendChild(pill);
            });
            if (dayEvents.length > 2) {
                const more = document.createElement('div');
                more.className = 'text-muted fw-semibold';
                more.style.fontSize = '0.68rem';
                more.textContent = '+' + (dayEvents.length - 2) + ' more';
                cell.appendChild(more);
            }

            cell.addEventListener('click', function () {
                selectedDateKey = dateKey;
                if (outside) {
                    currentYear = cellYear;
                    currentMonth = cellMonth;
                }
                renderCalendar();
            });

            grid.appendChild(cell);
        }

        renderSelectedDay(filtered);
        renderMonthSummary(filtered);
    }

    prevBtn.addEventListener('click', function () {
        currentMonth--;
        if (currentMonth < 0) { currentMonth = 11; currentYear--; }
        renderCalendar();
    });

    nextBtn.addEventListener('click', function () {
        currentMonth++;
        if (currentMonth > 11) { currentMonth = 0; currentYear++; }
        renderCalendar();
    });

    todayBtn.addEventListener('click', function () {
        currentYear = now.getFullYear();
        currentMonth = now.getMonth();
        selectedDateKey = formatDateKey(now.getFullYear(), now.getMonth(), now.getDate());
        renderCalendar();
    });

    classFilter.addEventListener('change', renderCalendar);

    renderCalendar();
})();
</script>
</body>
</html>
