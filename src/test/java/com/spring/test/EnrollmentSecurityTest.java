package com.spring.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpSession;
import org.junit.Before;
import org.junit.Test;
import org.springframework.ui.ConcurrentModel;
import com.spring.controller.AssignmentController;
import com.spring.controller.ClassroomController;
import com.spring.controller.EnrollmentController;
import com.spring.dto.AnnouncementDTO;
import com.spring.dto.AssignmentDTO;
import com.spring.dto.ClassroomDTO;
import com.spring.dto.EnrollmentDTO;
import com.spring.dto.JoinClassDTO;
import com.spring.dto.MaterialDTO;
import com.spring.dto.SubmissionDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.AnnouncementEntity;
import com.spring.entity.AssignmentEntity;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.MaterialEntity;
import com.spring.entity.UserEntity;
import com.spring.repository.AnnouncementRepository;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.CommentRepository;
import com.spring.repository.EnrollmentRepository;
import com.spring.repository.GradeRepository;
import com.spring.repository.MaterialRepository;
import com.spring.repository.SubmissionRepository;
import com.spring.repository.UserRepository;
import com.spring.service.AnnouncementService;
import com.spring.service.AnnouncementServiceImpl;
import com.spring.service.AssignmentService;
import com.spring.service.AssignmentServiceImpl;
import com.spring.service.ClassroomService;
import com.spring.service.ClassroomServiceImpl;
import com.spring.service.CommentService;
import com.spring.service.CommentServiceImpl;
import com.spring.service.EnrollmentService;
import com.spring.service.EnrollmentServiceImpl;
import com.spring.service.GradeService;
import com.spring.service.MaterialService;
import com.spring.service.MaterialServiceImpl;
import com.spring.service.NotificationService;
import com.spring.service.SubmissionService;
import com.spring.service.SubmissionServiceImpl;
import com.spring.service.UserService;

public class EnrollmentSecurityTest {

    private Map<String, Object> sessionAttrs;
    private boolean enrollmentSaved;
    private boolean alreadyEnrolled;
    private String targetUserRole;

    @Before
    public void setUp() {
        sessionAttrs = new HashMap<>();
        enrollmentSaved = false;
        alreadyEnrolled = false;
        targetUserRole = "STUDENT";
    }

    private HttpSession mockSession() {
        return (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method m, Object[] args) {
                        if ("getAttribute".equals(m.getName())) return sessionAttrs.get(args[0]);
                        if ("setAttribute".equals(m.getName())) {
                            sessionAttrs.put((String) args[0], args[1]);
                            return null;
                        }
                        return null;
                    }
                });
    }

    private ClassroomEntity makeClassroom(Integer cid) {
        ClassroomEntity c = new ClassroomEntity();
        c.setId(cid);
        c.setClassName("Class " + cid);
        c.setClassCode("code" + cid);
        UserEntity t = new UserEntity();
        t.setId(Integer.valueOf(10).equals(cid) ? 100 : 999);
        c.setTeacher(t);
        return c;
    }

    private ClassroomRepository mockClassroomRepo() {
        return (ClassroomRepository) Proxy.newProxyInstance(
                ClassroomRepository.class.getClassLoader(),
                new Class<?>[]{ClassroomRepository.class},
                (proxy, method, args) -> {
                    if ("getByClassroomId".equals(method.getName())) {
                        return makeClassroom((Integer) args[0]);
                    }
                    if ("getByClassCode".equals(method.getName())) {
                        return makeClassroom(10);
                    }
                    if ("getClassroomsByTeacherId".equals(method.getName())) {
                        return Collections.singletonList(makeClassroom(10));
                    }
                    return Collections.emptyList();
                });
    }

    private EnrollmentController createEnrollmentController() {
        EnrollmentRepository enrollRepo = (EnrollmentRepository) Proxy.newProxyInstance(
                EnrollmentRepository.class.getClassLoader(),
                new Class<?>[]{EnrollmentRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getByClassroomAndStudent":
                            return alreadyEnrolled ? new EnrollmentEntity() : null;
                        case "saveEnrollment":
                            enrollmentSaved = true;
                            return 1;
                        case "getEnrollmentsByClassroomId":
                        case "getEnrollmentsByStudentId":
                        case "getEnrollmentsByClassroomIds":
                            return Collections.emptyList();
                        case "getAllEnrollments":
                            EnrollmentEntity e1 = new EnrollmentEntity();
                            e1.setId(1); e1.setClassroom(makeClassroom(10));
                            EnrollmentEntity e2 = new EnrollmentEntity();
                            e2.setId(2); e2.setClassroom(makeClassroom(20));
                            return Arrays.asList(e1, e2);
                        default:
                            return Collections.emptyList();
                    }
                });

        ClassroomRepository classRepo = mockClassroomRepo();

        UserRepository userRepo = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    if ("getByEmail".equals(method.getName()) || "getByUserId".equals(method.getName())) {
                        UserEntity u = new UserEntity();
                        u.setId(201);
                        u.setName("Test User");
                        u.setEmail("student@test.com");
                        u.setRole(targetUserRole);
                        u.setAccountStatus("ACTIVE");
                        return u;
                    }
                    return null;
                });

        NotificationService notificationService = (NotificationService) Proxy.newProxyInstance(
                NotificationService.class.getClassLoader(),
                new Class<?>[]{NotificationService.class},
                (proxy, method, args) -> null);

        EnrollmentService enrollmentService = new EnrollmentServiceImpl(enrollRepo, classRepo, userRepo, notificationService);
        ClassroomService classroomService = new ClassroomServiceImpl(classRepo, enrollRepo);
        UserService userService = (UserService) Proxy.newProxyInstance(
                UserService.class.getClassLoader(),
                new Class<?>[]{UserService.class},
                (proxy, method, args) -> null);

        return new EnrollmentController(enrollmentService, classroomService, userService, notificationService);
    }

    @Test
    public void testOnlyStudentCanJoinAndCannotJoinTwice() {
        EnrollmentRepository enrollRepo = (EnrollmentRepository) Proxy.newProxyInstance(
                EnrollmentRepository.class.getClassLoader(),
                new Class<?>[]{EnrollmentRepository.class},
                (proxy, method, args) -> {
                    if ("getByClassroomAndStudent".equals(method.getName())) {
                        return alreadyEnrolled ? new EnrollmentEntity() : null;
                    }
                    if ("saveEnrollment".equals(method.getName())) {
                        return 1;
                    }
                    return null;
                });

        ClassroomRepository classRepo = mockClassroomRepo();

        UserRepository userRepo = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    if ("getByUserId".equals(method.getName())) {
                        UserEntity u = new UserEntity();
                        u.setId((Integer) args[0]);
                        u.setRole(targetUserRole);
                        return u;
                    }
                    return null;
                });

        NotificationService notificationService = (NotificationService) Proxy.newProxyInstance(
                NotificationService.class.getClassLoader(),
                new Class<?>[]{NotificationService.class},
                (p, m, a) -> null);

        EnrollmentServiceImpl service = new EnrollmentServiceImpl(enrollRepo, classRepo, userRepo, notificationService);

        targetUserRole = "TEACHER";
        try {
            service.joinClass("ABC1234", 101);
            fail("Teacher must not be allowed to join classroom");
        } catch (RuntimeException ex) {
            assertTrue(ex.getMessage().contains("Student"));
        }

        targetUserRole = "STUDENT";
        alreadyEnrolled = true;
        try {
            service.joinClass("ABC1234", 201);
            fail("Duplicate classroom join must be rejected");
        } catch (RuntimeException ex) {
            assertTrue(ex.getMessage().contains("already joined"));
        }
    }

    @Test
    public void testTeacherOnlyViewsOwnClassroomStudents() {
        UserDTO teacher = new UserDTO();
        teacher.setId(100); teacher.setRole("TEACHER");
        sessionAttrs.put("currentUser", teacher);

        EnrollmentController ctrl = createEnrollmentController();
        String otherClassView = ctrl.getAllEnrollments(20, null, null, null, mockSession(), new ConcurrentModel());
        assertEquals("redirect:/access-denied", otherClassView);

        String ownClassView = ctrl.getAllEnrollments(10, null, null, null, mockSession(), new ConcurrentModel());
        assertEquals("enrollment-list", ownClassView);
    }

    @Test
    public void testTeacherManualEnroll_EnforcesOwnershipAndStudentRole() {
        UserDTO teacher = new UserDTO();
        teacher.setId(100); teacher.setRole("TEACHER");
        sessionAttrs.put("currentUser", teacher);

        EnrollmentController ctrl = createEnrollmentController();

        String otherClass = ctrl.createEnrollment(20, null, "student@test.com", mockSession());
        assertEquals("redirect:/access-denied", otherClass);
        assertFalse(enrollmentSaved);

        targetUserRole = "TEACHER";
        String nonStudent = ctrl.createEnrollment(10, null, "teacher2@test.com", mockSession());
        assertTrue(nonStudent.contains("/classroom/people/10?error="));
        assertFalse(enrollmentSaved);

        targetUserRole = "STUDENT";
        alreadyEnrolled = false;
        String ok = ctrl.createEnrollment(10, null, "student@test.com", mockSession());
        assertEquals("redirect:/classroom/people/10?enrolled=true", ok);
        assertTrue(enrollmentSaved);
    }

    @Test
    public void testUnenrolledStudentBlockedFromClassroomAssignments() {
        UserDTO student = new UserDTO();
        student.setId(201); student.setRole("STUDENT");
        sessionAttrs.put("currentUser", student);

        ClassroomRepository classRepo = mockClassroomRepo();
        EnrollmentRepository enrollRepo = (EnrollmentRepository) Proxy.newProxyInstance(
                EnrollmentRepository.class.getClassLoader(),
                new Class<?>[]{EnrollmentRepository.class},
                (proxy, method, args) -> null);
        AssignmentRepository assignRepo = (AssignmentRepository) Proxy.newProxyInstance(
                AssignmentRepository.class.getClassLoader(),
                new Class<?>[]{AssignmentRepository.class},
                (proxy, method, args) -> Collections.emptyList());
        SubmissionRepository subRepo = (SubmissionRepository) Proxy.newProxyInstance(
                SubmissionRepository.class.getClassLoader(),
                new Class<?>[]{SubmissionRepository.class},
                (proxy, method, args) -> Collections.emptyList());
        GradeRepository gradeRepo = (GradeRepository) Proxy.newProxyInstance(
                GradeRepository.class.getClassLoader(),
                new Class<?>[]{GradeRepository.class},
                (proxy, method, args) -> null);
        NotificationService notificationService = (NotificationService) Proxy.newProxyInstance(
                NotificationService.class.getClassLoader(),
                new Class<?>[]{NotificationService.class},
                (p, m, a) -> null);

        ClassroomService classroomService = new ClassroomServiceImpl(classRepo, enrollRepo);
        EnrollmentService enrollmentService = new EnrollmentServiceImpl(enrollRepo, classRepo,
                (UserRepository) Proxy.newProxyInstance(UserRepository.class.getClassLoader(), new Class<?>[]{UserRepository.class}, (p, m, a) -> null),
                notificationService);
        AssignmentService assignmentService = new AssignmentServiceImpl(
                assignRepo, classRepo, enrollRepo, subRepo, gradeRepo, notificationService);

        AssignmentController assignCtrl = new AssignmentController(
                assignmentService, classroomService, enrollmentService,
                (SubmissionService) Proxy.newProxyInstance(SubmissionService.class.getClassLoader(), new Class<?>[]{SubmissionService.class}, (p, m, a) -> null),
                (GradeService) Proxy.newProxyInstance(GradeService.class.getClassLoader(), new Class<?>[]{GradeService.class}, (p, m, a) -> null),
                notificationService);

        assertEquals("redirect:/access-denied",
                assignCtrl.getAllAssignments(99, null, null, null, null, mockSession(), new ConcurrentModel()));

        ClassroomController classCtrl = new ClassroomController(
                classroomService, enrollmentService,
                (AnnouncementService) Proxy.newProxyInstance(AnnouncementService.class.getClassLoader(), new Class<?>[]{AnnouncementService.class}, (p, m, a) -> Collections.emptyList()),
                (CommentService) Proxy.newProxyInstance(CommentService.class.getClassLoader(), new Class<?>[]{CommentService.class}, (p, m, a) -> Collections.emptyList()),
                assignmentService,
                (MaterialService) Proxy.newProxyInstance(MaterialService.class.getClassLoader(), new Class<?>[]{MaterialService.class}, (p, m, a) -> Collections.emptyList()),
                (SubmissionService) Proxy.newProxyInstance(SubmissionService.class.getClassLoader(), new Class<?>[]{SubmissionService.class}, (p, m, a) -> null),
                (GradeService) Proxy.newProxyInstance(GradeService.class.getClassLoader(), new Class<?>[]{GradeService.class}, (p, m, a) -> null),
                (UserService) Proxy.newProxyInstance(UserService.class.getClassLoader(), new Class<?>[]{UserService.class}, (p, m, a) -> null));

        assertEquals("redirect:/access-denied",
                classCtrl.showClassroomClasswork(99, null, null, null, null, mockSession(), new ConcurrentModel()));
    }

    @Test
    public void testJoinClassRequiresTeacherApprovalBeforeClassroomAccess() {
        List<EnrollmentEntity> store = new ArrayList<>();
        List<String> notifiedMessages = new ArrayList<>();

        ClassroomEntity classroom = makeClassroom(10);
        EnrollmentRepository enrollRepo = (EnrollmentRepository) Proxy.newProxyInstance(
                EnrollmentRepository.class.getClassLoader(),
                new Class<?>[]{EnrollmentRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "saveEnrollment":
                            EnrollmentEntity saved = (EnrollmentEntity) args[0];
                            saved.setId(store.size() + 1);
                            store.add(saved);
                            return saved.getId();
                        case "updateEnrollment":
                            EnrollmentEntity updated = (EnrollmentEntity) args[0];
                            for (int i = 0; i < store.size(); i++) {
                                if (store.get(i).getId().equals(updated.getId())) {
                                    store.set(i, updated);
                                }
                            }
                            return updated.getId();
                        case "getByEnrollmentId":
                            Integer eid = (Integer) args[0];
                            return store.stream().filter(e -> e.getId().equals(eid)).findFirst().orElse(null);
                        case "getByClassroomAndStudent":
                            Integer cid = (Integer) args[0];
                            Integer sid = (Integer) args[1];
                            return store.stream()
                                    .filter(e -> e.getClassroom().getId().equals(cid) && e.getStudent().getId().equals(sid))
                                    .findFirst().orElse(null);
                        case "getEnrollmentsByStudentId":
                            Integer sId = (Integer) args[0];
                            return store.stream()
                                    .filter(e -> e.getStudent().getId().equals(sId) && EnrollmentEntity.isApproved(e))
                                    .toList();
                        case "getEnrollmentsByClassroomId":
                            Integer cId = (Integer) args[0];
                            return store.stream()
                                    .filter(e -> e.getClassroom().getId().equals(cId) && EnrollmentEntity.isApproved(e))
                                    .toList();
                        case "getEnrollmentsByClassroomIdAndStatus":
                            Integer clId = (Integer) args[0];
                            String st = (String) args[1];
                            return store.stream()
                                    .filter(e -> e.getClassroom().getId().equals(clId) && st.equalsIgnoreCase(e.getStatus()))
                                    .toList();
                        default:
                            return Collections.emptyList();
                    }
                });

        ClassroomRepository classRepo = mockClassroomRepo();
        UserRepository userRepo = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    if ("getByUserId".equals(method.getName())) {
                        UserEntity u = new UserEntity();
                        u.setId((Integer) args[0]);
                        u.setName("Student 201");
                        u.setEmail("s201@test.com");
                        u.setRole("STUDENT");
                        u.setAccountStatus("ACTIVE");
                        return u;
                    }
                    return null;
                });
        NotificationService notiService = (NotificationService) Proxy.newProxyInstance(
                NotificationService.class.getClassLoader(),
                new Class<?>[]{NotificationService.class},
                (proxy, method, args) -> {
                    if ("notifyUser".equals(method.getName())) {
                        notifiedMessages.add(args[0] + ":" + args[1]);
                    }
                    return null;
                });

        EnrollmentServiceImpl enrollmentService = new EnrollmentServiceImpl(enrollRepo, classRepo, userRepo, notiService);
        ClassroomService classroomService = new ClassroomServiceImpl(classRepo, enrollRepo);

        AssignmentRepository assignRepo = (AssignmentRepository) Proxy.newProxyInstance(
                AssignmentRepository.class.getClassLoader(),
                new Class<?>[]{AssignmentRepository.class},
                (p, m, a) -> {
                    if ("getByAssignmentId".equals(m.getName())) {
                        AssignmentEntity ae = new AssignmentEntity();
                        ae.setId(55);
                        ae.setTitle("Lab 1");
                        ae.setStatus("POSTED");
                        ae.setClassroom(classroom);
                        return ae;
                    }
                    return Collections.emptyList();
                });
        AnnouncementRepository annRepo = (AnnouncementRepository) Proxy.newProxyInstance(
                AnnouncementRepository.class.getClassLoader(),
                new Class<?>[]{AnnouncementRepository.class},
                (p, m, a) -> {
                    if ("getByAnnouncementId".equals(m.getName())) {
                        AnnouncementEntity an = new AnnouncementEntity();
                        an.setId(77);
                        an.setClassroom(classroom);
                        return an;
                    }
                    return Collections.emptyList();
                });
        MaterialRepository matRepo = (MaterialRepository) Proxy.newProxyInstance(
                MaterialRepository.class.getClassLoader(),
                new Class<?>[]{MaterialRepository.class},
                (p, m, a) -> Collections.emptyList());
        SubmissionRepository subRepo = (SubmissionRepository) Proxy.newProxyInstance(
                SubmissionRepository.class.getClassLoader(),
                new Class<?>[]{SubmissionRepository.class},
                (p, m, a) -> null);
        GradeRepository gradeRepo = (GradeRepository) Proxy.newProxyInstance(
                GradeRepository.class.getClassLoader(),
                new Class<?>[]{GradeRepository.class},
                (p, m, a) -> null);
        CommentRepository commentRepo = (CommentRepository) Proxy.newProxyInstance(
                CommentRepository.class.getClassLoader(),
                new Class<?>[]{CommentRepository.class},
                (p, m, a) -> Collections.emptyList());

        AnnouncementService announcementService = new AnnouncementServiceImpl(annRepo, classRepo, enrollRepo, commentRepo, notiService);
        AssignmentService assignmentService = new AssignmentServiceImpl(assignRepo, classRepo, enrollRepo, subRepo, gradeRepo, notiService);
        MaterialService materialService = new MaterialServiceImpl(matRepo, classRepo, enrollRepo);
        CommentService commentService = new CommentServiceImpl(commentRepo, annRepo, classRepo, enrollRepo);
        SubmissionService submissionService = new SubmissionServiceImpl(subRepo, assignRepo, gradeRepo, enrollRepo, classRepo, notiService);

        ClassroomController classCtrl = new ClassroomController(
                classroomService, enrollmentService, announcementService, commentService,
                assignmentService, materialService, submissionService,
                (GradeService) Proxy.newProxyInstance(GradeService.class.getClassLoader(), new Class<?>[]{GradeService.class}, (p, m, a) -> null),
                (UserService) Proxy.newProxyInstance(UserService.class.getClassLoader(), new Class<?>[]{UserService.class}, (p, m, a) -> null));

        UserDTO student = new UserDTO();
        student.setId(201);
        student.setName("Student 201");
        student.setRole("STUDENT");
        sessionAttrs.put("currentUser", student);

        // 1. Student joins with valid class code -> creates PENDING request, redirects to class list
        JoinClassDTO joinDto = new JoinClassDTO();
        joinDto.setClassCode("code10");
        String joinResult = classCtrl.joinClassroom(
                joinDto,
                new org.springframework.validation.BeanPropertyBindingResult(joinDto, "joinObj"),
                mockSession(),
                new ConcurrentModel());
        assertEquals("redirect:/classroom/list?requested=true", joinResult);
        assertEquals(1, store.size());
        assertEquals(EnrollmentEntity.STATUS_PENDING, store.get(0).getStatus());
        assertNull(store.get(0).getApprovedAt());
        assertTrue(notifiedMessages.stream().anyMatch(msg -> msg.startsWith("100:New Join Request")));

        // 2. While PENDING, student CANNOT enter classroom or access any classroom content
        assertFalse(classroomService.hasUserAccess(10, student));
        assertTrue(classroomService.getClassroomsForUser(student).isEmpty());
        assertEquals("redirect:/access-denied",
                classCtrl.showClassroomStream(10, null, null, null, null, null, null, null, mockSession(), new ConcurrentModel()));
        assertEquals("redirect:/access-denied",
                classCtrl.showClassroomClasswork(10, null, null, null, null, mockSession(), new ConcurrentModel()));
        assertEquals("redirect:/access-denied",
                classCtrl.showClassroomPeople(10, null, null, null, null, null, mockSession(), new ConcurrentModel()));
        assertFalse(submissionService.isStudentEnrolled(201, 10));

        try {
            assignmentService.getAssignmentsForUser(student, 10);
            fail("Pending student must not view classroom assignments");
        } catch (IllegalStateException expected) {
        }
        try {
            announcementService.getAnnouncementsForUser(student, 10);
            fail("Pending student must not view classroom announcements");
        } catch (IllegalStateException expected) {
        }
        try {
            materialService.getMaterialsForUser(student, 10);
            fail("Pending student must not view classroom materials");
        } catch (IllegalStateException expected) {
        }
        try {
            commentService.addComment(77, "Hello", student);
            fail("Pending student must not comment in classroom");
        } catch (IllegalStateException expected) {
        }
        SubmissionDTO subDto = new SubmissionDTO();
        subDto.setAssignmentId(55);
        subDto.setNotes("Attempt");
        try {
            submissionService.submitWork(subDto, student);
            fail("Pending student must not submit assignment");
        } catch (SecurityException expected) {
        }

        // Duplicate pending request is blocked
        try {
            enrollmentService.joinClass("code10", 201);
            fail("Duplicate pending join must be rejected");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("pending"));
        }

        // 3. Another teacher (not owner) CANNOT approve the enrollment
        try {
            enrollmentService.approveEnrollment(store.get(0).getId(), 999);
            fail("Non-owning teacher must not approve join request");
        } catch (SecurityException expected) {
        }
        assertEquals(EnrollmentEntity.STATUS_PENDING, store.get(0).getStatus());

        // 4. Owning teacher approves -> student gets notified and gains full access
        EnrollmentDTO approved = enrollmentService.approveEnrollment(store.get(0).getId(), 100);
        assertEquals(EnrollmentEntity.STATUS_APPROVED, approved.getStatus());
        assertNotNull(approved.getApprovedAt());
        assertTrue(classroomService.hasUserAccess(10, student));
        assertEquals(1, classroomService.getClassroomsForUser(student).size());
        assertTrue(submissionService.isStudentEnrolled(201, 10));
        assertTrue(notifiedMessages.stream().anyMatch(msg -> msg.startsWith("201:Join Request Approved")));
    }

    @Test
    public void testRejectedStudentCannotRejoinOrAccessClassroom() {
        List<EnrollmentEntity> store = new ArrayList<>();
        ClassroomRepository classRepo = mockClassroomRepo();
        EnrollmentRepository enrollRepo = (EnrollmentRepository) Proxy.newProxyInstance(
                EnrollmentRepository.class.getClassLoader(),
                new Class<?>[]{EnrollmentRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "saveEnrollment":
                            EnrollmentEntity saved = (EnrollmentEntity) args[0];
                            saved.setId(1);
                            store.add(saved);
                            return 1;
                        case "updateEnrollment":
                            return 1;
                        case "getByEnrollmentId":
                            return store.isEmpty() ? null : store.get(0);
                        case "getByClassroomAndStudent":
                            return store.isEmpty() ? null : store.get(0);
                        default:
                            return Collections.emptyList();
                    }
                });
        UserRepository userRepo = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, method, args) -> {
                    UserEntity u = new UserEntity();
                    u.setId(201);
                    u.setName("Student");
                    u.setRole("STUDENT");
                    u.setAccountStatus("ACTIVE");
                    return u;
                });
        NotificationService noti = (NotificationService) Proxy.newProxyInstance(
                NotificationService.class.getClassLoader(),
                new Class<?>[]{NotificationService.class},
                (p, m, a) -> null);

        EnrollmentServiceImpl service = new EnrollmentServiceImpl(enrollRepo, classRepo, userRepo, noti);
        ClassroomService classroomService = new ClassroomServiceImpl(classRepo, enrollRepo);

        Integer id = service.joinClass("code10", 201);
        EnrollmentDTO rejected = service.rejectEnrollment(id, 100);
        assertEquals(EnrollmentEntity.STATUS_REJECTED, rejected.getStatus());
        assertNull(rejected.getApprovedAt());

        UserDTO student = new UserDTO();
        student.setId(201);
        student.setRole("STUDENT");
        assertFalse(classroomService.hasUserAccess(10, student));

        try {
            service.joinClass("code10", 201);
            fail("Declined student must not rejoin via class code");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("declined"));
        }
    }
}
