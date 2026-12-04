package com.example.sms.config;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        Object user = session.getAttribute("loginUser");
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = uri.substring(contextPath.length());

        if (user == null) {
            response.sendRedirect(contextPath + "/login");
            return false;
        }

        String role = (String) session.getAttribute("loginRole");

        if ("STUDENT".equals(role)) {
            boolean allowed = path.startsWith("/my") || path.equals("/index") || path.equals("/logout")
                    || path.startsWith("/profile");
            if (!allowed) {
                response.sendRedirect(contextPath + "/forbidden");
                return false;
            }
        }

        if ("TEACHER".equals(role)) {
            boolean denied = path.startsWith("/teacher") || path.startsWith("/log") || path.startsWith("/user");
            if (denied) {
                response.sendRedirect(contextPath + "/forbidden");
                return false;
            }
        }

        return true;
    }
}