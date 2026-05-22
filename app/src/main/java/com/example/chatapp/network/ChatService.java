package com.example.chatapp.network;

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

        // Chạy kết nối trong background thread để không làm treo UI (gây màn hình đen)
        hubConnection.start().subscribe(
            () -> android.util.Log.d("SIGNALR", "Connected successfully"),
            throwable -> android.util.Log.e("SIGNALR", "Connection failed: " + throwable.getMessage())
        );
    }

    public HubConnection getHubConnection() {
        return hubConnection;
    }

    public void joinRoom(String roomId) {
        if (hubConnection != null) {
            hubConnection.send("JoinRoom", roomId);
        }
    }

    public void leaveRoomGroup(String roomId) {
        if (hubConnection != null) {
            hubConnection.send("LeaveRoomGroup", roomId);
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

    public void typing(String roomId, String userId, String username) {
        if (hubConnection != null) {
            hubConnection.send("UserTyping", roomId, userId, username);
        }
    }

    public void stopTyping(String roomId, String userId) {
        if (hubConnection != null) {
            hubConnection.send("StopTyping", roomId, userId);
        }
    }

    public void disconnect() {
        if (hubConnection != null) {
            hubConnection.stop();
        }
    }
}
