package com.spring.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.servlet.http.HttpSession;
import com.spring.dto.UserDTO;

final class ControllerSupport {

    private ControllerSupport() {
    }

    static UserDTO getCurrentUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        return (UserDTO) session.getAttribute("currentUser");
    }

    static boolean hasRole(UserDTO user, String role) {
        return user != null && user.getRole() != null && role.equalsIgnoreCase(user.getRole());
    }

    static String encode(String message) {
        return URLEncoder.encode(message != null ? message : "", StandardCharsets.UTF_8);
    }
}
