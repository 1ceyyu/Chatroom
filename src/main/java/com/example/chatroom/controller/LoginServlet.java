package com.example.chatroom.controller;

import com.example.chatroom.Messageload;
import com.example.chatroom.RoomStore;
import com.example.chatroom.UserStore;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    public void init() throws ServletException {
        if (getServletContext().getAttribute("userStore") == null) {
            getServletContext().setAttribute("userStore", new UserStore());
        }
        if (getServletContext().getAttribute("msgList") == null) {
            getServletContext().setAttribute("msgList", new Messageload());
        }
        if (getServletContext().getAttribute("roomStore") == null) {
            getServletContext().setAttribute("roomStore", new RoomStore());
        }
    }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        if (username == null || password == null || username.isEmpty() || password.isEmpty()) {
            req.setAttribute("error", "用户名或密码不能为空！");
            req.getRequestDispatcher("index.jsp").forward(req, resp);
            return;
        }

        UserStore store = (UserStore) getServletContext().getAttribute("userStore");

        if (store.checkLogin(username, password)) {
            HttpSession session = req.getSession();
            session.setAttribute("username", username);
            resp.sendRedirect("chat");
        } else {
            req.setAttribute("error", "用户名或密码错误！");
            req.getRequestDispatcher("index.jsp").forward(req, resp);
        }
    }
}
