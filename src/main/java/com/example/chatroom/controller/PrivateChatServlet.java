package com.example.chatroom.controller;

import com.example.chatroom.Message;
import com.example.chatroom.PrivateRoom;
import com.example.chatroom.RoomStore;
import com.example.chatroom.UserStore;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/privatechat")
public class PrivateChatServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false); // 尝试获取现有 Session

        // 【修复点】：检查 session 是否为 null 或用户是否已登录
        if (session == null || session.getAttribute("username") == null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp"); // 重定向到登录页
            return;
        }

        String currentUsername = (String) session.getAttribute("username"); // 现在 session 保证不为 null
        String targetUsername = req.getParameter("target");

        if (targetUsername == null || currentUsername.equals(targetUsername)) {
            // 参数无效或自言自语，重定向回公共聊天室
            resp.sendRedirect(req.getContextPath() + "/chat");
            return;
        }

        RoomStore roomStore = (RoomStore) getServletContext().getAttribute("roomStore");
        // 获取或创建房间
        PrivateRoom room = roomStore.getOrCreateRoom(currentUsername, targetUsername);

        // 将房间信息传递给 JSP
        req.setAttribute("targetUsername", targetUsername);
        req.setAttribute("roomId", room.getRoomId());

        req.getRequestDispatcher("private_chat.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false); // 尝试获取现有 Session

        // 【修复点】：检查 session 是否为 null 或用户是否已登录
        if (session == null || session.getAttribute("username") == null) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp"); // 重定向到登录页
            return;
        }

        String username = (String) session.getAttribute("username");

        String text = req.getParameter("message");
        String roomId = req.getParameter("roomId");
        String targetUsername = req.getParameter("targetUsername");

        RoomStore roomStore = (RoomStore) getServletContext().getAttribute("roomStore");
        UserStore userStore = (UserStore) getServletContext().getAttribute("userStore");
        PrivateRoom room = roomStore.getRoom(roomId);

        if (text != null && !text.trim().isEmpty() && room != null && room.containsUser(username)) {
            Message msg = new Message(username, text);
            room.addMessage(msg);
        }

        // 确保私聊发送消息时也更新用户活动时间，防止被踢下线
        if (userStore != null) {
            userStore.updateActive(username);
        }

        // 重定向回私聊房间页面 (GET 请求)
        resp.sendRedirect(req.getContextPath() + "/privatechat?target=" + targetUsername);
    }
}