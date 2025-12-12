package com.example.chatroom.listener;

import com.example.chatroom.Messageload;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.ServletContext;

@WebListener
public class SessionAttributeListener implements HttpSessionAttributeListener {

    // 属性被添加到 Session 时触发
    @Override
    public void attributeAdded(HttpSessionBindingEvent event) {
        if ("username".equals(event.getName())) {
            String username = (String) event.getValue();
            ServletContext context = event.getSession().getServletContext();
            Messageload list = (Messageload) context.getAttribute("msgList");

            if (list != null && username != null) {
                String notification = "用户 (" + username + ") 进入了聊天室！";
                list.addSystemMessage(notification);
                System.out.println("System Notification (Entry): " + notification);
            }
        }
    }
}