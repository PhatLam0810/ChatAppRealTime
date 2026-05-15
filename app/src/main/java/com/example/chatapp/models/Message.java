package com.example.chatapp.models;

import java.util.List;

public class Message {
    private String id;
    private String roomId;
    private String senderId;
    private User sender;
    private String content;
    private String type; // "Text", "Image", "File"
    private String createdAt;
    private String senderName; // Added for Room list compatibility
    private List<MessageReadState> readBy;

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public User getSender() { return sender; }
    public void setSender(User sender) { this.sender = sender; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public List<MessageReadState> getReadBy() { return readBy; }
    public void setReadBy(List<MessageReadState> readBy) { this.readBy = readBy; }
}
