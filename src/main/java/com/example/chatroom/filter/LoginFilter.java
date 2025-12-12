package com.example.chatroom.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

// 匹配所有需要登录才能访问的路径
@WebFilter(urlPatterns = {"/chat", "/chat.jsp", "/chatUpdate", "/privatechat", "/privateChatUpdate", "/logout"})
public class LoginFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        // 强制转换为 HttpServletRequest 和 HttpServletResponse
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        //  获取 Session，不创建新 Session (false)
        HttpSession session = req.getSession(false);

        // 检查 Session 是否有效且包含用户名
        boolean loggedIn = (session != null && session.getAttribute("username") != null);

        if (loggedIn) {
            // 已登录：继续处理链中的下一个资源（Servlet 或 JSP）
            chain.doFilter(request, response);
        } else {
            // 未登录：重定向到登录页面
            // 注意：使用 getContextPath() 确保重定向路径正确
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
        }
    }

    // init 和 destroy 方法可以留空或删除（对于 jakarta.servlet.Filter 接口）
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void destroy() {}
}