package com.spring.interceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

public final class CsrfTokenManager {

    public static final String SESSION_ATTR = "CSRF_TOKEN";
    public static final String REQUEST_PARAM = "_csrf";
    public static final String HEADER_NAME = "X-CSRF-TOKEN";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfTokenManager() {
    }

    public static String getOrCreateToken(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object existing = session.getAttribute(SESSION_ATTR);
        if (existing instanceof String && !((String) existing).isEmpty()) {
            return (String) existing;
        }
        return rotateToken(session);
    }

    public static String rotateToken(HttpSession session) {
        if (session == null) {
            return null;
        }
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(SESSION_ATTR, token);
        return token;
    }

    public static boolean isValid(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object sessionTokenObj = session.getAttribute(SESSION_ATTR);
        if (!(sessionTokenObj instanceof String) || ((String) sessionTokenObj).isEmpty()) {
            return false;
        }
        String sessionToken = (String) sessionTokenObj;

        String requestToken = request.getParameter(REQUEST_PARAM);
        if (requestToken == null || requestToken.isEmpty()) {
            requestToken = request.getHeader(HEADER_NAME);
        }
        if (requestToken == null || requestToken.isEmpty()) {
            return false;
        }

        return MessageDigest.isEqual(
                sessionToken.getBytes(StandardCharsets.UTF_8),
                requestToken.getBytes(StandardCharsets.UTF_8));
    }
}
