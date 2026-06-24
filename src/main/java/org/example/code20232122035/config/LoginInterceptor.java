package org.example.code20232122035.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.code20232122035.entity.User;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器：未登录禁止发帖、评论、点赞、个人中心、后台
 */
public class LoginInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        User loginUser = (User) request.getSession().getAttribute("loginUser");
        if (loginUser == null) {
            response.sendRedirect("/user/login");
            return false;
        }
        return true;
    }
}