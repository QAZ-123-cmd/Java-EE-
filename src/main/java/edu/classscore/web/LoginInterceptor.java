package edu.classscore.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录与角色拦截：未登录跳转登录页，角色不匹配跳转对方首页。
 */
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        LoginUser user = session == null ? null : (LoginUser) session.getAttribute(LoginUser.KEY);
        String uri = request.getRequestURI();
        if (user == null) {
            response.sendRedirect("/login");
            return false;
        }
        if (uri.startsWith("/teacher") && !user.isTeacher()) {
            response.sendRedirect("/student/home");
            return false;
        }
        if (uri.startsWith("/student") && user.isTeacher()) {
            response.sendRedirect("/teacher/home");
            return false;
        }
        return true;
    }
}
