package com.spring.controller;

import javax.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.spring.dto.UserDTO;

@Controller
@RequestMapping("/user")
public class UserController {

    @GetMapping({"", "/", "/list", "/form"})
    public String redirectAdminUsers(HttpSession session) {
        UserDTO currentUser = ControllerSupport.getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login?error=session_expired";
        }
        if (!ControllerSupport.hasRole(currentUser, "ADMIN")) {
            return "redirect:/access-denied";
        }
        return "redirect:/admin/teachers";
    }
}
