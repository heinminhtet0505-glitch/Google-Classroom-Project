package com.spring.controller;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import com.spring.dto.LoginDTO;
import com.spring.dto.UserDTO;
import com.spring.interceptor.CsrfTokenManager;
import com.spring.service.UserService;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Controller
public class AuthController {

    private final UserService userService;

    @GetMapping("/register")
    public ModelAndView showRegisterForm(HttpSession session) {
        CsrfTokenManager.getOrCreateToken(session);
        UserDTO dto = new UserDTO();
        dto.setRole("STUDENT");
        ModelAndView mav = new ModelAndView("auth/register", "userObj", dto);
        mav.addObject("accountType", "STUDENT");
        return mav;
    }

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("userObj") UserDTO userDto,
            BindingResult bindingResult,
            @RequestParam(value = "accountType", required = false, defaultValue = "STUDENT") String accountType,
            Model model) {

        model.addAttribute("accountType", accountType);

        if (bindingResult.hasErrors()) {
            model.addAttribute("userObj", userDto);
            return "auth/register";
        }

        try {
            userService.registerWithPolicy(userDto, accountType, null, null);
            return "redirect:/login?registered=true";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("userObj", userDto);
            return "auth/register";
        }
    }

    @GetMapping("/login")
    public ModelAndView showLoginForm(
            @RequestParam(value = "registered", required = false) String registered,
            @RequestParam(value = "pending", required = false) String pending,
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "error", required = false) String error,
            HttpSession session,
            Model model) {

        CsrfTokenManager.getOrCreateToken(session);

        if (ControllerSupport.getCurrentUser(session) != null
                && registered == null && pending == null && logout == null && error == null) {
            return new ModelAndView("redirect:/dashboard");
        }

        if ("true".equals(registered)) {
            model.addAttribute("success", "Registration successful! You can now login.");
        }
        if ("true".equals(pending)) {
            model.addAttribute("message", "Your Teacher registration request was submitted and is awaiting Admin approval.");
        }
        if ("true".equals(logout)) {
            model.addAttribute("message", "You have been logged out successfully.");
        }
        if ("session_expired".equals(error) || "auth_required".equals(error)) {
            model.addAttribute("error", "Please login to continue accessing Classroom.");
        }

        return new ModelAndView("auth/login", "loginObj", new LoginDTO());
    }

    @PostMapping("/login")
    public String loginUser(
            @Valid @ModelAttribute("loginObj") LoginDTO loginDto,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("loginObj", loginDto);
            return "auth/login";
        }

        try {
            UserDTO user = userService.authenticate(loginDto.getEmail(), loginDto.getPassword());
            String role = user.getRole() != null ? user.getRole().toUpperCase() : "STUDENT";
            session.setAttribute("currentUser", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("userRole", role);
            session.setAttribute("isLoggedIn", true);
            CsrfTokenManager.rotateToken(session);

            if ("ADMIN".equals(role)) {
                return "redirect:/admin/teachers";
            }
            return "redirect:/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("loginObj", loginDto);
            return "auth/login";
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied(
            @RequestParam(value = "reason", required = false) String reason,
            Model model) {
        if ("csrf".equalsIgnoreCase(reason)) {
            model.addAttribute("deniedReason",
                    "Security validation (CSRF token) failed or your form session expired. Please go back, refresh the page, and try again.");
        }
        return "access-denied";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login?logout=true";
    }
}
