package com.example.chatroom;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class PrivateRoom {
    private final String roomId;
    private final String user1;
    private final String user2;
    // 使用 Message 类
    private final List<Message> messages = Collections.synchronizedList(new ArrayList<>());

    public PrivateRoom(String userA, String userB) {
        // 确保 user1 < user2 (按字母顺序)
        if (userA.compareTo(userB) < 0) {
            this.user1 = userA;
            this.user2 = userB;
        } else {
            this.user1 = userB;
            this.user2 = userA;
        }
        // 房间 ID 格式：user1_user2
        this.roomId = this.user1 + "_" + this.user2;
    }

    public String getRoomId() { return roomId; }


     //检查用户是否是该房间的成员。
    public boolean containsUser(String username) {
        return user1.equals(username) || user2.equals(username);
    }

    public void addMessage(Message msg) {
        messages.add(msg);
    }

    public List<Message> getMessages() {
        return new ArrayList<>(messages);
    }
}