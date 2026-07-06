package com.example.chatapp.network;

import com.example.chatapp.models.Notification;
import java.util.List;

public class NotificationListResponse {
    private int total;
    private int skip;
    private int take;
    private List<Notification> notifications;
    private String message;

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public int getSkip() { return skip; }
    public void setSkip(int skip) { this.skip = skip; }
    public int getTake() { return take; }
    public void setTake(int take) { this.take = take; }
    public List<Notification> getNotifications() { return notifications; }
    public void setNotifications(List<Notification> notifications) { this.notifications = notifications; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
