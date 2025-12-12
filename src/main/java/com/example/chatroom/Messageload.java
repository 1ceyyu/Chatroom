package com.example.chatroom;
import java.util.ArrayList;
import java.util.List;
import java.util.*;

public class Messageload {
    private final List<Message> messages = Collections.synchronizedList(new ArrayList<>());

    public void addMessage(Message msg) {
        messages.add(msg);
    }

    public List<Message> getAll() {
        return new ArrayList<>(messages);
    }

    public void addSystemMessage(String text) {
        //表示系统消息的用户名为"System"
        Message systemMsg = new Message("System", text);
        messages.add(systemMsg);
    }
}
