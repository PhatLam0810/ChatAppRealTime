package com.example.chatapp.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.chatapp.models.Message;
import com.example.chatapp.network.ChatService;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ChatViewModel extends ViewModel {
    private MutableLiveData<List<Message>> messages = new MutableLiveData<>(new ArrayList<>());
    private MutableLiveData<Boolean> isConnected = new MutableLiveData<>(false);

    public LiveData<List<Message>> getMessages() {
        return messages;
    }

    public LiveData<Boolean> getIsConnected() {
        return isConnected;
    }

    public void initSignalR(String roomId) {
        if (ChatService.getInstance().getHubConnection() == null) {
            return;
        }

        ChatService.getInstance().getHubConnection().on("ReceiveMessage", (message) -> {
            List<Message> currentMessages = messages.getValue();
            if (currentMessages != null && Objects.equals(message.getRoomId(), roomId)) {
                currentMessages.add(message);
                messages.postValue(currentMessages);
            }
        }, Message.class);
        
        ChatService.getInstance().joinRoom(roomId);
    }

    public void sendMessage(String roomId, String senderId, String content, String type) {
        ChatService.getInstance().sendMessage(roomId, senderId, content, type);
    }
}
