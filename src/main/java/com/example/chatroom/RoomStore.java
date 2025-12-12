package com.example.chatroom;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class RoomStore {
    // Key: roomId (userA_userB, 按字母顺序排序)
    private final Map<String, PrivateRoom> rooms = new ConcurrentHashMap<>();


    public PrivateRoom getOrCreateRoom(String userA, String userB) {
        // 确定用于构造房间ID的规范化顺序
        String user1 = userA.compareTo(userB) < 0 ? userA : userB;
        String user2 = userA.compareTo(userB) < 0 ? userB : userA;
        String roomId = user1 + "_" + user2;

        // 如果房间不存在，则原子性地创建并放入 Map 中
        return rooms.computeIfAbsent(roomId, k -> new PrivateRoom(userA, userB));
    }

    public PrivateRoom getRoom(String roomId) {
        return rooms.get(roomId);
    }
}