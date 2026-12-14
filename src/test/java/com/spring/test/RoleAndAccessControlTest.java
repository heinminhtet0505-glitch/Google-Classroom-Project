package com.spring.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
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

import com.spring.dto.UserDTO;
import com.spring.interceptor.AuthInterceptor;

public class RoleAndAccessControlTest {

    private AuthInterceptor interceptor;
    private Map<String, Object> sessionAttributes;
    private String currentUri;
    private String redirectedUrl;

    @Before
    public void setUp() {
        interceptor = new AuthInterceptor();
        sessionAttributes = new HashMap<>();
        currentUri = "/OJT-23SpringMVCHibernate/dashboard";
        redirectedUrl = null;
    }

    private HttpServletRequest createMockRequest(String uri, boolean hasSession) {
        this.currentUri = uri;
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if ("getRequestURI".equals(method.getName())) {
                            return currentUri;
                        }
                        if ("getContextPath".equals(method.getName())) {
                            return "/OJT-23SpringMVCHibernate";
                        }
                        if ("getSession".equals(method.getName())) {
                            return hasSession ? createMockSession() : null;
                        }
                        return null;
                    }
                });
    }

    private HttpSession createMockSession() {
        return (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if ("getAttribute".equals(method.getName())) {
                            return sessionAttributes.get(args[0]);
                        }
                        if ("setAttribute".equals(method.getName())) {
                            sessionAttributes.put((String) args[0], args[1]);
                            return null;
                        }
                        return null;
                    }
                });
    }

    private HttpServletResponse createMockResponse() {
        return (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if ("sendRedirect".equals(method.getName())) {
                            redirectedUrl = (String) args[0];
                            return null;
                        }
                        return null;
                    }
                });
    }

    @Test
    public void testPublicPaths_AllowedWithoutLogin() throws Exception {
        HttpServletRequest req = createMockRequest("/OJT-23SpringMVCHibernate/login", false);
        HttpServletResponse res = createMockResponse();

        assertTrue("Login must be publicly accessible", interceptor.preHandle(req, res, new Object()));

        req = createMockRequest("/OJT-23SpringMVCHibernate/register", false);
        assertTrue("Register must be publicly accessible", interceptor.preHandle(req, res, new Object()));

        req = createMockRequest("/OJT-23SpringMVCHibernate/access-denied", false);
        assertTrue("Access Denied page must be accessible", interceptor.preHandle(req, res, new Object()));
    }

    @Test
    public void testProtectedPath_RedirectsToLoginWhenNoSession() throws Exception {
        HttpServletRequest req = createMockRequest("/OJT-23SpringMVCHibernate/dashboard", false);
        HttpServletResponse res = createMockResponse();

        boolean allowed = interceptor.preHandle(req, res, new Object());

        assertFalse("Unauthenticated access must be blocked", allowed);
        assertEquals("/OJT-23SpringMVCHibernate/login?error=session_expired", redirectedUrl);
    }

    @Test
    public void testTeacherAccess_AllowedForCreateClass() throws Exception {
        UserDTO teacher = new UserDTO();
        teacher.setId(1);
        teacher.setName("Teacher Kaung");
        teacher.setEmail("teacher@school.edu");
        teacher.setRole("TEACHER");
        sessionAttributes.put("currentUser", teacher);

        HttpServletRequest req = createMockRequest("/OJT-23SpringMVCHibernate/classroom/create", true);
        HttpServletResponse res = createMockResponse();

        boolean allowed = interceptor.preHandle(req, res, new Object());
        assertTrue("Teacher must be allowed to create class", allowed);
    }

    @Test
    public void testStudentAccess_ForbiddenForCreateClass() throws Exception {
        UserDTO student = new UserDTO();
        student.setId(2);
        student.setName("Student Htet");
        student.setEmail("student@school.edu");
        student.setRole("STUDENT");
        sessionAttributes.put("currentUser", student);

        HttpServletRequest req = createMockRequest("/OJT-23SpringMVCHibernate/classroom/create", true);
        HttpServletResponse res = createMockResponse();

        boolean allowed = interceptor.preHandle(req, res, new Object());
        assertFalse("Student must be blocked from creating classroom", allowed);
        assertEquals("/OJT-23SpringMVCHibernate/access-denied", redirectedUrl);
    }

    @Test
    public void testStudentAccess_AllowedForAssignmentSubmission() throws Exception {
        UserDTO student = new UserDTO();
        student.setId(2);
        student.setName("Student Htet");
        student.setEmail("student@school.edu");
        student.setRole("STUDENT");
        sessionAttributes.put("currentUser", student);

        HttpServletRequest req = createMockRequest("/OJT-23SpringMVCHibernate/submission/submit", true);
        HttpServletResponse res = createMockResponse();

        boolean allowed = interceptor.preHandle(req, res, new Object());
        assertTrue("Student must be allowed to submit assignment", allowed);
    }

    @Test
    public void testStudentAccess_AllowedForViewingGrades_BlockedForCreatingGrades() throws Exception {
        UserDTO student = new UserDTO();
        student.setId(2);
        student.setName("Student Htet");
        student.setEmail("student@school.edu");
        student.setRole("STUDENT");
        sessionAttributes.put("currentUser", student);

        HttpServletRequest viewReq = createMockRequest("/OJT-23SpringMVCHibernate/grade/list", true);
        HttpServletResponse res = createMockResponse();
        assertTrue("Student must be allowed to view grades", interceptor.preHandle(viewReq, res, new Object()));

        HttpServletRequest createReq = createMockRequest("/OJT-23SpringMVCHibernate/grade/create", true);
        assertFalse("Student must be blocked from creating grades", interceptor.preHandle(createReq, res, new Object()));
        assertEquals("/OJT-23SpringMVCHibernate/access-denied", redirectedUrl);
    }
}
