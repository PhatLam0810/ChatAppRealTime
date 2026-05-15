package com.example.chatapp.network;

import com.example.chatapp.models.Message;
import com.microsoft.signalr.HubConnection;
import com.microsoft.signalr.HubConnectionBuilder;

import io.reactivex.rxjava3.core.Single;

public class ChatService {
    private static ChatService instance;
    private HubConnection hubConnection;

    private ChatService() {}

    public static synchronized ChatService getInstance() {
        if (instance == null) {
            instance = new ChatService();
        }
        return instance;
    }

    public void connect(String userId, String token) {
         String url = "http://10.0.2.2:5225/chatHub?userId=" + userId;
        hubConnection = HubConnectionBuilder.create(url)
                .withAccessTokenProvider(Single.just(token))
                .build();

        hubConnection.start().blockingAwait();
    }

    public HubConnection getHubConnection() {
        return hubConnection;
    }

    public void joinRoom(String roomId) {
        if (hubConnection != null) {
            hubConnection.send("JoinRoom", roomId);
        }
    }

    public void sendMessage(String roomId, String senderId, String content, String type) {
        if (hubConnection != null) {
            hubConnection.send("SendMessage", roomId, senderId, content, type);
        }
    }

    public void markAsRead(String messageId, String userId) {
        if (hubConnection != null) {
            hubConnection.send("MarkAsRead", messageId, userId);
        }
    }

    public void disconnect() {
        if (hubConnection != null) {
            hubConnection.stop();
        }
    }
}
