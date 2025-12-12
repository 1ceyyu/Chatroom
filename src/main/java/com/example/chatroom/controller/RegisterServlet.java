package com.example.chatroom.controller;

import com.example.chatroom.Messageload;
import com.example.chatroom.UserStore;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    @Override
    public void init() throws ServletException {
        if (getServletContext().getAttribute("userStore") == null) {
            getServletContext().setAttribute("userStore", new UserStore());
        }
        if (getServletContext().getAttribute("msgList") == null) {
            getServletContext().setAttribute("msgList", new Messageload());
        }
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");

        if (username == null || password == null || confirm == null ||
                username.isEmpty() || password.isEmpty()) {
            req.setAttribute("error", "用户名或密码不能为空！");
            req.getRequestDispatcher("register.jsp").forward(req, resp);
            return;
        }

        if (!password.equals(confirm)) {
            req.setAttribute("error", "两次输入的密码不一致！");
            req.getRequestDispatcher("register.jsp").forward(req, resp);
            return;
        }

        UserStore store = (UserStore) getServletContext().getAttribute("userStore");

        synchronized (store) {
            if (store.exists(username)) {
                req.setAttribute("error", "用户名已存在，请换一个！");
                req.getRequestDispatcher("register.jsp").forward(req, resp);
            } else {
                store.register(username, password);
                req.setAttribute("msg", "注册成功，请登录！");
                req.getRequestDispatcher("index.jsp").forward(req, resp);
            }
        }
    }
}
