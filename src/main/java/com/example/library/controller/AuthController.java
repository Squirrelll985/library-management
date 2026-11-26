package com.example.library.controller;

import com.example.library.config.LoginInterceptor;
import com.example.library.entity.User;
import com.example.library.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 登录、退出以及首页跳转。
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String index(HttpSession session) {
        User user = (User) session.getAttribute(LoginInterceptor.SESSION_USER);
        if (user == null) {
            return "redirect:/login";
        }
        return user.isAdmin() ? "redirect:/admin/index" : "redirect:/reader/books";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String timeout,
                            HttpSession session, Model model) {
        if (session.getAttribute(LoginInterceptor.SESSION_USER) != null) {
            return "redirect:/";
        }
        if (timeout != null) {
            model.addAttribute("tip", "登录状态已失效，请重新登录");
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes ra) {
        try {
            User user = userService.login(username, password);
            session.setAttribute(LoginInterceptor.SESSION_USER, user);
            return user.isAdmin() ? "redirect:/admin/index" : "redirect:/reader/books";
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            ra.addFlashAttribute("username", username);
            return "redirect:/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
