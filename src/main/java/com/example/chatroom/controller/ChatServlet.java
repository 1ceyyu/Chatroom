package com.example.chatroom.controller;

import com.example.chatroom.Message;
import com.example.chatroom.Messageload;
import com.example.chatroom.UserStore;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/chat")
public class ChatServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("chat.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(); // 保证不为 null
        String username = (String) session.getAttribute("username");

        String text = req.getParameter("message");
        UserStore store = (UserStore) getServletContext().getAttribute("userStore");
        Messageload list = (Messageload) getServletContext().getAttribute("msgList");

        if (text != null && !text.trim().isEmpty()) {
                list.addMessage(new Message(username, text));
        }

        store.updateActive(username);
        resp.sendRedirect(req.getContextPath() + "/chat.jsp");
    }
}
