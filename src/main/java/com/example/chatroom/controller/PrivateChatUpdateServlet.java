package com.example.chatroom.controller;

import com.example.chatroom.Message;
import com.example.chatroom.PrivateRoom;
import com.example.chatroom.RoomStore;
import com.example.chatroom.UserStore;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/privateChatUpdate")
public class PrivateChatUpdateServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(false);
        if (session == null) {
            resp.getWriter().write("{\"msgs\":[]}"); // 返回空 JSON 数组，避免 NPE
            return;
        }
        String currentUsername = (String) session.getAttribute("username");

        String roomId = req.getParameter("roomId"); // 从前端获取房间 ID

        if (currentUsername == null || roomId == null) {
            resp.getWriter().write("{\"msgs\":[]}");
            return;
        }

        RoomStore roomStore = (RoomStore) getServletContext().getAttribute("roomStore");
        UserStore userStore = (UserStore) getServletContext().getAttribute("userStore");
        PrivateRoom room = roomStore.getRoom(roomId);

        List<Message> roomMsgs = new ArrayList<>();
        // 确保房间存在且当前用户是房间成员
        if (room != null && room.containsUser(currentUsername)) {
            roomMsgs = room.getMessages();
        }

        if (userStore != null) {
            userStore.updateActive(currentUsername);
        }

        StringBuilder json = new StringBuilder();
        json.append("{\"msgs\":[");

        for (int i = 0; i < roomMsgs.size(); i++) {
            Message m = roomMsgs.get(i);
            // JSON 只需要用户、消息和时间戳
            json.append(String.format("{\"user\":\"%s\",\"msg\":\"%s\",\"ts\":%d}",
                    escapeJson(m.getUsername()),
                    escapeJson(m.getMessage()),
                    m.getTimestamp()));
            if (i < roomMsgs.size() - 1) json.append(",");
        }
        json.append("]}");

        resp.getWriter().write(json.toString());
    }

    // 从 ChatUpdateServlet 复制过来的 JSON 转义方法
    private String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\b': sb.append("\\b"); break;
                case '\f': sb.append("\\f"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}