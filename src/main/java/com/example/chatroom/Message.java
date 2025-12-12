package com.example.chatroom;

public class Message {
    private String username;
    private String message;
    private long timestamp; // 新增字段
    private String recipient;

    public Message(String username, String message,String recipient) {
        this.username = username;
        this.message = message;
        this.timestamp = System.currentTimeMillis(); // 记录当前时间戳
        this.recipient = (recipient != null && !recipient.trim().isEmpty()) ? recipient : null;
    }
    public Message(String username, String message) {
        this(username, message, null);
    }
    public String getUsername() {
        return username;
    }

    public String getMessage() {
        return message;
    }

    public long getTimestamp() {
        return timestamp;
    }
    public String getRecipient() {
        return recipient;
    }

    public boolean isPrivate() {
        return recipient != null;
    }
}