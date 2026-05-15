package com.example.chatapp.network;

import com.example.chatapp.models.Message;
import java.util.List;

public class MessageListResponse {
    private List<Message> messages;
    private int totalMessages;

    public List<Message> getMessages() {
        return messages;
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
    }

    public int getTotalMessages() {
        return totalMessages;
    }

    public void setTotalMessages(int totalMessages) {
        this.totalMessages = totalMessages;
    }
}
