package com.example.chatapp.network;

import com.microsoft.signalr.HubConnection;
import com.microsoft.signalr.HubConnectionBuilder;
import com.microsoft.signalr.HubConnectionState;
import android.os.Handler;
import android.os.Looper;
import io.reactivex.rxjava3.core.Single;

public class ChatService {
    private static ChatService instance;
    private HubConnection hubConnection;
    private String activeRoomId;
    private boolean isExplicitlyDisconnected = false;

    private ChatService() {}

    public static synchronized ChatService getInstance() {
        if (instance == null) {
            instance = new ChatService();
        }
        return instance;
    }

    public void setActiveRoomId(String roomId) {
        this.activeRoomId = roomId;
    }

    public String getActiveRoomId() {
        return activeRoomId;
    }

    public void connect(String userId, String token) {
        if (hubConnection != null) {
            hubConnection.stop();
        }

        isExplicitlyDisconnected = false;
        String url = "http://10.0.2.2:5225/chatHub?userId=" + userId;
        hubConnection = HubConnectionBuilder.create(url)
                .withAccessTokenProvider(Single.just(token))
                .build();

        // Register onClosed callback to handle automatic reconnection
        hubConnection.onClosed((exception) -> {
            if (!isExplicitlyDisconnected) {
                android.util.Log.d("SIGNALR", "Connection closed. Reconnecting...");
                startConnectionWithRetry();
            }
        });

        startConnectionWithRetry();
    }

    private void startConnectionWithRetry() {
        if (hubConnection != null && hubConnection.getConnectionState() == HubConnectionState.DISCONNECTED && !isExplicitlyDisconnected) {
            hubConnection.start().subscribe(
                () -> android.util.Log.d("SIGNALR", "Connected successfully"),
                throwable -> {
                    android.util.Log.e("SIGNALR", "Connection failed: " + throwable.getMessage());
                    if (!isExplicitlyDisconnected) {
                        new Handler(Looper.getMainLooper()).postDelayed(this::startConnectionWithRetry, 5000);
                    }
                }
            );
        }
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

    public void sendNotification(String userId, String title, String content, String type) {
        if (hubConnection != null) {
            hubConnection.send("SendNotification", userId, title, content, type);
        }
    }

    public void notificationRead(String notificationId) {
        if (hubConnection != null) {
            hubConnection.send("NotificationRead", notificationId);
        }
    }

    public void disconnect() {
        isExplicitlyDisconnected = true;
        if (hubConnection != null) {
            hubConnection.stop();
        }
    }
}
