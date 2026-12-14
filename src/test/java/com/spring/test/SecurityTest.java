package com.spring.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.junit.Before;
import org.junit.Test;
import com.spring.config.PasswordHasher;
import com.spring.dto.UserDTO;
import com.spring.entity.TeacherInvitationEntity;
import com.spring.interceptor.AuthInterceptor;
import com.spring.interceptor.CsrfInterceptor;
import com.spring.interceptor.CsrfTokenManager;
import com.spring.repository.UserRepository;
import com.spring.service.NotificationService;
import com.spring.service.TeacherInvitationService;
import com.spring.service.UserServiceImpl;

public class SecurityTest {

    private AuthInterceptor authInterceptor;
    private CsrfInterceptor csrfInterceptor;
    private Map<String, Object> sessionAttrs;
    private Map<String, String> params;
    private Map<String, String> headers;
    private String method;
    private String uri;
    private String redirectedUrl;
    private int responseStatus;

    @Before
    public void setUp() {
        authInterceptor = new AuthInterceptor();
        csrfInterceptor = new CsrfInterceptor();
        sessionAttrs = new HashMap<>();
        params = new HashMap<>();
        headers = new HashMap<>();
        method = "GET";
        uri = "/OJT-23SpringMVCHibernate/dashboard";
        redirectedUrl = null;
        responseStatus = 200;
    }

    private HttpSession mockSession() {
        return (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method m, Object[] args) {
                        if ("getAttribute".equals(m.getName())) {
                            return sessionAttrs.get(args[0]);
                        }
                        if ("setAttribute".equals(m.getName())) {
                            sessionAttrs.put((String) args[0], args[1]);
                            return null;
                        }
                        return null;
                    }
                });
    }

    private HttpServletRequest mockRequest(final boolean hasSession) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method m, Object[] args) {
                        if ("getRequestURI".equals(m.getName())) return uri;
                        if ("getContextPath".equals(m.getName())) return "/OJT-23SpringMVCHibernate";
                        if ("getMethod".equals(m.getName())) return method;
                        if ("getParameter".equals(m.getName())) return params.get(args[0]);
                        if ("getHeader".equals(m.getName())) return headers.get(args[0]);
                        if ("getSession".equals(m.getName())) {
                            if (args != null && args.length == 1 && Boolean.FALSE.equals(args[0])) {
                                return hasSession ? mockSession() : null;
                            }
                            return mockSession();
                        }
                        return null;
                    }
                });
    }

    private HttpServletResponse mockResponse() {
        return (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method m, Object[] args) {
                        if ("sendRedirect".equals(m.getName())) {
                            redirectedUrl = (String) args[0];
                            return null;
                        }
                        if ("setStatus".equals(m.getName())) {
                            responseStatus = (Integer) args[0];
                            return null;
                        }
                        return null;
                    }
                });
    }

    @Test
    public void testPasswordHasher_PBKDF2SaltedAndVerifies() {
        String hash1 = PasswordHasher.hash("MySecret@123");
        String hash2 = PasswordHasher.hash("MySecret@123");

        assertTrue(PasswordHasher.isHashed(hash1));
        assertTrue(hash1.startsWith("pbkdf2$"));
        assertNotEquals("Each hash should use a random salt", hash1, hash2);
        assertTrue(PasswordHasher.matches("MySecret@123", hash1));
        assertTrue(PasswordHasher.matches("MySecret@123", hash2));
        assertFalse(PasswordHasher.matches("WrongPassword", hash1));
        assertFalse(PasswordHasher.isHashed("plaintext123"));
    }

    @Test
    public void testCsrfInterceptor_BlocksMissingOrWrongTokenOnPost() throws Exception {
        method = "GET";
        uri = "/OJT-23SpringMVCHibernate/login";
        assertTrue(csrfInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));
        String token = (String) sessionAttrs.get(CsrfTokenManager.SESSION_ATTR);
        assertNotNull(token);

        method = "POST";
        uri = "/OJT-23SpringMVCHibernate/submission/submit";
        assertFalse("POST without CSRF token must be blocked",
                csrfInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));
        assertEquals(403, responseStatus);
        assertEquals("/OJT-23SpringMVCHibernate/access-denied?reason=csrf", redirectedUrl);

        params.put("_csrf", "invalid-token");
        assertFalse("POST with invalid CSRF token must be blocked",
                csrfInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));

        params.put("_csrf", token);
        assertTrue("POST with valid CSRF token must pass",
                csrfInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));

        params.clear();
        headers.put("X-CSRF-TOKEN", token);
        assertTrue("POST with valid X-CSRF-TOKEN header must pass",
                csrfInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));
    }

    @Test
    public void testAuthInterceptor_AdminAndPendingTeacherPermissions() throws Exception {
        UserDTO student = new UserDTO();
        student.setId(10);
        student.setRole("STUDENT");
        student.setAccountStatus("ACTIVE");
        sessionAttrs.put("currentUser", student);

        uri = "/OJT-23SpringMVCHibernate/admin/teachers";
        assertFalse(authInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));
        assertEquals("/OJT-23SpringMVCHibernate/access-denied", redirectedUrl);

        uri = "/OJT-23SpringMVCHibernate/user/list";
        assertFalse(authInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));

        uri = "/OJT-23SpringMVCHibernate/student/list";
        assertFalse(authInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));

        uri = "/OJT-23SpringMVCHibernate/enrollment/approve/1";
        assertFalse("Student must be blocked from approving enrollment",
                authInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));
        assertEquals("/OJT-23SpringMVCHibernate/access-denied", redirectedUrl);

        uri = "/OJT-23SpringMVCHibernate/enrollment/reject/1";
        assertFalse("Student must be blocked from rejecting enrollment",
                authInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));
        assertEquals("/OJT-23SpringMVCHibernate/access-denied", redirectedUrl);

        UserDTO admin = new UserDTO();
        admin.setId(1);
        admin.setRole("ADMIN");
        admin.setAccountStatus("ACTIVE");
        sessionAttrs.put("currentUser", admin);
        uri = "/OJT-23SpringMVCHibernate/admin/teachers";
        assertTrue(authInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));

        UserDTO pendingTeacher = new UserDTO();
        pendingTeacher.setId(20);
        pendingTeacher.setRole("TEACHER");
        pendingTeacher.setAccountStatus("PENDING_APPROVAL");
        sessionAttrs.put("currentUser", pendingTeacher);
        uri = "/OJT-23SpringMVCHibernate/classroom/create";
        assertFalse("Pending teacher must not access classroom creation",
                authInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));
        assertEquals("/OJT-23SpringMVCHibernate/login?error=auth_required", redirectedUrl);

        UserDTO activeTeacher = new UserDTO();
        activeTeacher.setId(21);
        activeTeacher.setRole("TEACHER");
        activeTeacher.setAccountStatus("ACTIVE");
        sessionAttrs.put("currentUser", activeTeacher);
        uri = "/OJT-23SpringMVCHibernate/submission/submit";
        assertFalse("Teacher must not access student submission endpoint",
                authInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));
        assertEquals("/OJT-23SpringMVCHibernate/access-denied", redirectedUrl);

        uri = "/OJT-23SpringMVCHibernate/enrollment/cancel/1";
        assertFalse("Teacher must not access student cancel join request endpoint",
                authInterceptor.preHandle(mockRequest(true), mockResponse(), new Object()));
        assertEquals("/OJT-23SpringMVCHibernate/access-denied", redirectedUrl);
    }

    @Test
    public void testRegistration_AllowsStudentAndTeacherWithoutInvitationOrApproval() {
        UserRepository userRepo = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (p, m, a) -> "saveUser".equals(m.getName()) ? 55 : null);
        TeacherInvitationService inviteService = (TeacherInvitationService) Proxy.newProxyInstance(
                TeacherInvitationService.class.getClassLoader(),
                new Class<?>[]{TeacherInvitationService.class},
                (p, m, a) -> null);
        NotificationService notiService = (NotificationService) Proxy.newProxyInstance(
                NotificationService.class.getClassLoader(),
                new Class<?>[]{NotificationService.class},
                (p, m, a) -> null);

        UserServiceImpl userService = new UserServiceImpl(userRepo, inviteService, notiService);

        UserDTO teacherReq = new UserDTO();
        teacherReq.setName("Teacher May");
        teacherReq.setEmail("may@gmail.com");
        teacherReq.setPassword("secret123");

        Integer teacherId = userService.registerWithPolicy(teacherReq, "TEACHER", null, null);
        assertEquals(Integer.valueOf(55), teacherId);
        assertEquals("TEACHER", teacherReq.getRole());
        assertEquals("ACTIVE", teacherReq.getAccountStatus());

        UserDTO studentReq = new UserDTO();
        studentReq.setName("Student A");
        studentReq.setEmail("student@gmail.com");
        studentReq.setPassword("secret123");

        Integer studentId = userService.registerWithPolicy(studentReq, "STUDENT", null, null);
        assertEquals(Integer.valueOf(55), studentId);
        assertEquals("STUDENT", studentReq.getRole());
        assertEquals("ACTIVE", studentReq.getAccountStatus());
    }
}
