package com.example.library.config;

import com.example.library.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录与角色拦截器：未登录跳转登录页，读者访问后台管理页面时跳回前台。
 */
public class LoginInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER = "loginUser";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        Object value = session.getAttribute(SESSION_USER);
        String uri = request.getRequestURI();
        if (!(value instanceof User user)) {
            response.sendRedirect(request.getContextPath() + "/login?timeout=1");
            return false;
        }
        if (uri.startsWith("/admin") && !"ADMIN".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/reader/books");
            return false;
        }
        return true;
    }
}
