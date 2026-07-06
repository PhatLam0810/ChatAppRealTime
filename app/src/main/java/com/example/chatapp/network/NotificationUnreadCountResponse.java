package com.example.chatapp.network;

public class NotificationUnreadCountResponse {
    private int unreadCount;
    private String message;

    public int getUnreadCount() { return unreadCount; }
    public void setUnreadCount(int unreadCount) { this.unreadCount = unreadCount; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
