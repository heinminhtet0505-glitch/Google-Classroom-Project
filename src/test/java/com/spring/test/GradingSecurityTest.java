package com.spring.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpSession;
import org.junit.Before;
import org.junit.Test;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import com.spring.controller.GradeController;
import com.spring.controller.SubmissionController;
import com.spring.dto.GradeDTO;
import com.spring.dto.UserDTO;
import com.spring.entity.AssignmentEntity;
import com.spring.entity.ClassroomEntity;
import com.spring.entity.EnrollmentEntity;
import com.spring.entity.GradeEntity;
import com.spring.entity.SubmissionEntity;
import com.spring.entity.UserEntity;
import com.spring.repository.AssignmentRepository;
import com.spring.repository.ClassroomRepository;
import com.spring.repository.EnrollmentRepository;
import com.spring.repository.GradeRepository;
import com.spring.repository.SubmissionRepository;
import com.spring.service.AssignmentService;
import com.spring.service.AssignmentServiceImpl;
import com.spring.service.ClassroomService;
import com.spring.service.ClassroomServiceImpl;
import com.spring.service.EnrollmentService;
import com.spring.service.GradeService;
import com.spring.service.GradeServiceImpl;
import com.spring.service.NotificationService;
import com.spring.service.SubmissionService;
import com.spring.service.SubmissionServiceImpl;

public class GradingSecurityTest {

    private Map<String, Object> sessionAttrs;
    private boolean gradeSaved;
    private boolean gradeUpdated;
    private boolean submissionDeleted;
    private boolean studentEnrolled;
    private boolean submissionAlreadyGraded;

    @Before
    public void setUp() {
        sessionAttrs = new HashMap<>();
        gradeSaved = false;
        gradeUpdated = false;
        submissionDeleted = false;
        studentEnrolled = true;
        submissionAlreadyGraded = false;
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

    private ClassroomEntity makeClassroom(Integer id, Integer teacherId) {
        ClassroomEntity c = new ClassroomEntity();
        c.setId(id);
        c.setClassName("JWD");
        UserEntity t = new UserEntity();
        t.setId(teacherId);
        t.setName("Teacher");
        c.setTeacher(t);
        return c;
    }

    private SubmissionEntity makeSubmission(Integer subId, Integer classroomId, Integer studentId) {
        AssignmentEntity a = new AssignmentEntity();
        a.setId(50);
        a.setTitle("HW 1");
        a.setPoints(100);
        a.setClassroom(makeClassroom(classroomId, 100));

        UserEntity sUser = new UserEntity();
        sUser.setId(studentId);
        sUser.setName("Student " + studentId);

        SubmissionEntity sub = new SubmissionEntity();
        sub.setId(subId);
        sub.setAssignment(a);
        sub.setStudent(sUser);
        return sub;
    }

    private GradeEntity makeGrade(Integer id, Integer subId, Integer studentId, Integer classroomId, String score) {
        GradeEntity g = new GradeEntity();
        g.setId(id);
        g.setSubmission(makeSubmission(subId, classroomId, studentId));
        g.setScore(new BigDecimal(score));
        return g;
    }

    private ClassroomRepository mockClassroomRepo() {
        return (ClassroomRepository) Proxy.newProxyInstance(
                ClassroomRepository.class.getClassLoader(),
                new Class<?>[]{ClassroomRepository.class},
                (proxy, method, args) -> {
                    if ("getByClassroomId".equals(method.getName())) {
                        return makeClassroom((Integer) args[0], 100);
                    }
                    if ("getClassroomsByTeacherId".equals(method.getName())) {
                        Integer tid = (Integer) args[0];
                        return Integer.valueOf(100).equals(tid)
                                ? Collections.singletonList(makeClassroom(1, 100))
                                : Collections.emptyList();
                    }
                    return Collections.emptyList();
                });
    }

    private EnrollmentRepository mockEnrollmentRepo() {
        return (EnrollmentRepository) Proxy.newProxyInstance(
                EnrollmentRepository.class.getClassLoader(),
                new Class<?>[]{EnrollmentRepository.class},
                (proxy, method, args) -> {
                    if ("getByClassroomAndStudent".equals(method.getName())) {
                        return studentEnrolled ? new EnrollmentEntity() : null;
                    }
                    if ("getEnrollmentsByStudentId".equals(method.getName())) {
                        EnrollmentEntity e = new EnrollmentEntity();
                        e.setClassroom(makeClassroom(1, 100));
                        return Collections.singletonList(e);
                    }
                    return Collections.emptyList();
                });
    }

    private GradeController createGradeController() {
        ClassroomRepository classroomRepo = mockClassroomRepo();
        EnrollmentRepository enrollmentRepo = mockEnrollmentRepo();

        GradeRepository gradeRepo = (GradeRepository) Proxy.newProxyInstance(
                GradeRepository.class.getClassLoader(),
                new Class<?>[]{GradeRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getGradesByStudentId":
                            return Collections.singletonList(makeGrade(1, 10, 201, 1, "90"));
                        case "getGradesByClassroomIds":
                        case "getAllGrades":
                            return Arrays.asList(
                                    makeGrade(1, 10, 201, 1, "90"),
                                    makeGrade(2, 11, 202, 1, "85"));
                        case "getByGradeId":
                            return makeGrade(1, 10, 201, 1, "90");
                        case "getBySubmissionId":
                            return submissionAlreadyGraded ? makeGrade(1, (Integer) args[0], 201, 1, "90") : null;
                        case "saveGrade":
                            gradeSaved = true;
                            return 1;
                        case "updateGrade":
                            gradeUpdated = true;
                            return 1;
                        default:
                            return null;
                    }
                });

        SubmissionRepository submissionRepo = (SubmissionRepository) Proxy.newProxyInstance(
                SubmissionRepository.class.getClassLoader(),
                new Class<?>[]{SubmissionRepository.class},
                (proxy, method, args) -> {
                    if ("getBySubmissionId".equals(method.getName())) {
                        return makeSubmission((Integer) args[0], 1, 201);
                    }
                    if ("deleteSubmission".equals(method.getName())) {
                        submissionDeleted = true;
                        return null;
                    }
                    return Collections.emptyList();
                });

        NotificationService notificationService = (NotificationService) Proxy.newProxyInstance(
                NotificationService.class.getClassLoader(),
                new Class<?>[]{NotificationService.class},
                (proxy, method, args) -> null);

        ClassroomService classroomService = new ClassroomServiceImpl(classroomRepo, enrollmentRepo);
        GradeService gradeService = new GradeServiceImpl(gradeRepo, submissionRepo, classroomRepo, enrollmentRepo, notificationService);
        SubmissionService submissionService = new SubmissionServiceImpl(
                submissionRepo,
                (AssignmentRepository) Proxy.newProxyInstance(AssignmentRepository.class.getClassLoader(), new Class<?>[]{AssignmentRepository.class}, (p, m, a) -> null),
                gradeRepo,
                enrollmentRepo,
                classroomRepo,
                notificationService);
        EnrollmentService enrollmentService = (EnrollmentService) Proxy.newProxyInstance(
                EnrollmentService.class.getClassLoader(),
                new Class<?>[]{EnrollmentService.class},
                (p, m, a) -> Collections.emptyList());

        return new GradeController(gradeService, submissionService, classroomService, enrollmentService, notificationService);
    }

    private SubmissionController createSubmissionController() {
        ClassroomRepository classroomRepo = mockClassroomRepo();
        EnrollmentRepository enrollmentRepo = mockEnrollmentRepo();

        GradeRepository gradeRepo = (GradeRepository) Proxy.newProxyInstance(
                GradeRepository.class.getClassLoader(),
                new Class<?>[]{GradeRepository.class},
                (proxy, method, args) -> {
                    if ("getBySubmissionId".equals(method.getName())) {
                        return makeGrade(1, (Integer) args[0], 201, 1, "90");
                    }
                    return null;
                });

        SubmissionRepository submissionRepo = (SubmissionRepository) Proxy.newProxyInstance(
                SubmissionRepository.class.getClassLoader(),
                new Class<?>[]{SubmissionRepository.class},
                (proxy, method, args) -> {
                    if ("getBySubmissionId".equals(method.getName())) {
                        return makeSubmission((Integer) args[0], 1, 201);
                    }
                    if ("deleteSubmission".equals(method.getName())) {
                        submissionDeleted = true;
                        return null;
                    }
                    return Collections.emptyList();
                });

        AssignmentRepository assignmentRepo = (AssignmentRepository) Proxy.newProxyInstance(
                AssignmentRepository.class.getClassLoader(),
                new Class<?>[]{AssignmentRepository.class},
                (proxy, method, args) -> Collections.emptyList());

        NotificationService notificationService = (NotificationService) Proxy.newProxyInstance(
                NotificationService.class.getClassLoader(),
                new Class<?>[]{NotificationService.class},
                (proxy, method, args) -> null);

        SubmissionService submissionService = new SubmissionServiceImpl(
                submissionRepo, assignmentRepo, gradeRepo, enrollmentRepo, classroomRepo, notificationService);
        GradeService gradeService = new GradeServiceImpl(gradeRepo, submissionRepo, classroomRepo, enrollmentRepo, notificationService);
        ClassroomService classroomService = new ClassroomServiceImpl(classroomRepo, enrollmentRepo);
        AssignmentService assignmentService = new AssignmentServiceImpl(
                assignmentRepo, classroomRepo, enrollmentRepo, submissionRepo, gradeRepo, notificationService);
        EnrollmentService enrollmentService = (EnrollmentService) Proxy.newProxyInstance(
                EnrollmentService.class.getClassLoader(),
                new Class<?>[]{EnrollmentService.class},
                (p, m, a) -> Collections.emptyList());

        return new SubmissionController(submissionService, assignmentService, gradeService, enrollmentService, classroomService, notificationService);
    }

    @Test
    public void testCreateGrade_RejectsScoreAboveMaxPoints() {
        UserDTO teacher = new UserDTO();
        teacher.setId(100); teacher.setName("Teacher"); teacher.setRole("TEACHER");
        sessionAttrs.put("currentUser", teacher);

        GradeController ctrl = createGradeController();
        GradeDTO dto = new GradeDTO();
        dto.setSubmissionId(10);
        dto.setScore(new BigDecimal("105"));

        Model model = new ConcurrentModel();
        String view = ctrl.createGrade(dto, mockSession(), model);

        assertEquals("grade/form", view);
        assertFalse(gradeSaved);
        assertTrue(((String) model.getAttribute("error")).contains("100"));
    }

    @Test
    public void testCreateGrade_RejectsUnenrolledStudent() {
        UserDTO teacher = new UserDTO();
        teacher.setId(100); teacher.setName("Teacher"); teacher.setRole("TEACHER");
        sessionAttrs.put("currentUser", teacher);
        studentEnrolled = false;

        GradeController ctrl = createGradeController();
        GradeDTO dto = new GradeDTO();
        dto.setSubmissionId(10);
        dto.setScore(new BigDecimal("80"));

        String view = ctrl.createGrade(dto, mockSession(), new ConcurrentModel());
        assertEquals("redirect:/access-denied", view);
        assertFalse(gradeSaved);
    }

    @Test
    public void testUpdateGrade_BlocksChangingSubmissionLink() {
        UserDTO teacher = new UserDTO();
        teacher.setId(100); teacher.setName("Teacher"); teacher.setRole("TEACHER");
        sessionAttrs.put("currentUser", teacher);

        GradeController ctrl = createGradeController();
        GradeDTO dto = new GradeDTO();
        dto.setId(1);
        dto.setSubmissionId(99);
        dto.setScore(new BigDecimal("95"));

        Model model = new ConcurrentModel();
        String view = ctrl.updateGrade(dto, mockSession(), model);

        assertEquals("grade/form", view);
        assertFalse(gradeUpdated);
        assertEquals(Integer.valueOf(10), dto.getSubmissionId());
    }

    @Test
    public void testTeacherCannotDeleteGradedSubmission() {
        UserDTO teacher = new UserDTO();
        teacher.setId(100); teacher.setName("Teacher"); teacher.setRole("TEACHER");
        sessionAttrs.put("currentUser", teacher);

        SubmissionController ctrl = createSubmissionController();
        String view = ctrl.deleteSubmission(10, mockSession());

        assertFalse(submissionDeleted);
        assertTrue(view.contains("error=already_graded"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testStudentCanOnlyViewOwnGrades() {
        UserDTO student = new UserDTO();
        student.setId(201); student.setName("Student A"); student.setRole("STUDENT");
        sessionAttrs.put("currentUser", student);

        GradeController ctrl = createGradeController();
        Model model = new ConcurrentModel();
        String view = ctrl.getAllGrades(null, null, null, null, mockSession(), model);

        assertEquals("grade/list", view);
        List<GradeDTO> grades = (List<GradeDTO>) model.getAttribute("gradeList");
        assertEquals(1, grades.size());
        assertEquals(Integer.valueOf(201), grades.get(0).getStudentId());

        String unallowedClassView = ctrl.getAllGrades(999, null, null, null, mockSession(), new ConcurrentModel());
        assertEquals("redirect:/access-denied", unallowedClassView);
    }
}
