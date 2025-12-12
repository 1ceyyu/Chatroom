package com.example.chatroom.listener;

import com.example.chatroom.Messageload;
import com.example.chatroom.UserStore;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import jakarta.servlet.ServletContext;


@WebListener
public class SessionListener implements HttpSessionListener {

    // Session 被创建时触发
    @Override
    public void sessionCreated(HttpSessionEvent se) {
        System.out.println("Session created: " + se.getSession().getId());
    }

    // Session 被销毁时触发 (用户登出、Session超时或关闭浏览器)
    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        ServletContext context = se.getSession().getServletContext();
        Messageload list = (Messageload) context.getAttribute("msgList");
        UserStore store = (UserStore) context.getAttribute("userStore");

        String username = (String) se.getSession().getAttribute("username");

        if (username != null) {
            // 从在线用户列表中移除该用户
            if (store != null) {
                store.logout(username);
            }

            // 发送退出通知
            if (list != null) {
                String notification = "用户 (" + username + ") 离开了聊天室。";
                list.addSystemMessage(notification);
                System.out.println("System Notification: " + notification);
            }
        }
        System.out.println("Session destroyed: " + se.getSession().getId());
    }
}