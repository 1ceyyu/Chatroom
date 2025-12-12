// src/main/java/com/example/chatroom/ChatUpdateServlet.java
package com.example.chatroom.controller;

import com.example.chatroom.Message;
import com.example.chatroom.Messageload;
import com.example.chatroom.UserStore;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

@WebServlet("/chatUpdate")
public class ChatUpdateServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");

        Messageload list = (Messageload) getServletContext().getAttribute("msgList");
        UserStore store = (UserStore) getServletContext().getAttribute("userStore");

        String currentUsername = null;
        HttpSession session = req.getSession(false);
        if (session != null) {
            currentUsername = (String) session.getAttribute("username");
        }

        // 获取所有消息和在线用户
        List<Message> allMsgs = (list != null) ? list.getAll() : new ArrayList<>();
        Set<String> online = (store != null) ? store.getOnlineUsers() : new HashSet<>();

        // 过滤消息：只保留公聊、系统消息、发送给当前用户、或当前用户发送的消息
        List<Message> filteredMsgs = new ArrayList<>();
        for (Message m : allMsgs) {
            // 1. 系统消息总是显示
            boolean isSystem = "System".equals(m.getUsername());
            // 2. 公聊消息总是显示
            boolean isPublic = !m.isPrivate();

            boolean isPrivateRelevant = false;

            // 3. 只有在 currentUsername 不为 null 时，才进行私聊相关性检查
            if (currentUsername != null) {
                isPrivateRelevant = m.isPrivate() &&
                        (currentUsername.equals(m.getRecipient()) ||
                                currentUsername.equals(m.getUsername()));
            }

            if (isSystem || isPublic || isPrivateRelevant) {
                filteredMsgs.add(m);
            }
        }

        // JSON 构造
        StringBuilder json = new StringBuilder();
        json.append("{");

        // messages
        json.append("\"msgs\":[");
        for(int i = 0; i < filteredMsgs.size(); i++){
            Message m = filteredMsgs.get(i);

            //  处理 recipient 为 null 的情况，防止 JSON 格式错误
            String recipientJson = "";
            if (m.getRecipient() != null && !m.getRecipient().isEmpty()) {
                recipientJson = String.format(",\"recipient\":\"%s\"", escapeJson(m.getRecipient()));
            }

            // 添加用户类型标识（可选）
            String userTypeJson = "";
            if ("System".equals(m.getUsername())) {
                userTypeJson = ",\"type\":\"system\"";
            }

            json.append(String.format("{\"user\":\"%s\",\"msg\":\"%s\",\"ts\":%d%s%s}",
                    escapeJson(m.getUsername()),
                    escapeJson(m.getMessage()),
                    m.getTimestamp(),
                    recipientJson,
                    userTypeJson));  // 添加用户类型标识
            if (i < filteredMsgs.size() - 1) json.append(",");
        }
        json.append("],");

        // online users
        json.append("\"online\":[");
        int idx = 0;
        for (String u : online) {
            json.append("\"").append(escapeJson(u)).append("\"");
            if (idx++ < online.size() - 1) json.append(",");
        }
        json.append("]");

        json.append("}");

        resp.getWriter().write(json.toString());
    }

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
