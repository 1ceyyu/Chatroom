package com.example.chatroom;

import java.util.*;

public class UserStore {
    // 注册用户信息
    private final Map<String, String> users = Collections.synchronizedMap(new HashMap<>());

    // 在线用户及最后活动时间（毫秒）
    private final Map<String, Long> onlineUsers = Collections.synchronizedMap(new HashMap<>());

    // 注册
    public synchronized boolean register(String username, String password) {
        if (users.containsKey(username)) return false;
        users.put(username, password);
        return true;
    }

    // 登录验证
    public synchronized boolean checkLogin(String username, String password) {
        String pw = users.get(username);
        if (pw != null && pw.equals(password)) {
            onlineUsers.put(username, System.currentTimeMillis());
            return true;
        }
        return false;
    }

    // 获取在线用户
    public synchronized Set<String> getOnlineUsers() {
        // 清除2分钟未活动的用户
        long now = System.currentTimeMillis();
        onlineUsers.entrySet().removeIf(e -> now - e.getValue() > 120000);
        return new HashSet<>(onlineUsers.keySet());
    }

    // 更新用户活动时间
    public synchronized void updateActive(String username) {
        onlineUsers.put(username, System.currentTimeMillis());
    }

    public boolean exists(String username) {
        return users.containsKey(username);
    }
    // 用户退出
    public synchronized void logout(String username) {
        onlineUsers.remove(username);
    }
}
