package com.example.chatapp.ui.activities;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.chatapp.databinding.ActivityChatBinding;
import com.example.chatapp.models.Message;
import com.example.chatapp.network.ChatService;
import com.example.chatapp.network.MessageListResponse;
import com.example.chatapp.network.RetrofitClient;
import com.example.chatapp.ui.adapters.MessageAdapter;
import com.example.chatapp.utils.StorageService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.net.Uri;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Objects;

public class ChatActivity extends AppCompatActivity {
    private ActivityChatBinding binding;
    private MessageAdapter adapter;
    private String roomId;
    private String roomName;

    private ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        pickImageLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), this::uploadImage);

        roomId = getIntent().getStringExtra("roomId");
        roomName = getIntent().getStringExtra("roomName");

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(roomName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        String currentUserId = StorageService.getInstance(this).getUserId();
        adapter = new MessageAdapter(new ArrayList<>(), currentUserId);
        binding.rvMessages.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMessages.setAdapter(adapter);

        binding.btnSend.setOnClickListener(v -> sendMessage());
        binding.btnAttach.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        binding.etMessage.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    ChatService.getInstance().typing(roomId, currentUserId, StorageService.getInstance(ChatActivity.this).getUserName());
                } else {
                    ChatService.getInstance().stopTyping(roomId, currentUserId);
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        setupSignalR();
        fetchMessages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        ChatService.getInstance().setActiveRoomId(roomId);
    }

    @Override
    protected void onPause() {
        super.onPause();
        ChatService.getInstance().setActiveRoomId(null);
    }

    private void uploadImage(Uri uri) {
        if (uri == null) return;
        try {
            File file = uriToFile(uri);
            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), file);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", file.getName(), requestFile);

            RetrofitClient.getApiService(this).uploadImage(body).enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String imageUrl = response.body().get("url");
                        String senderId = StorageService.getInstance(ChatActivity.this).getUserId();
                        ChatService.getInstance().sendMessage(roomId, senderId, imageUrl, "Image");
                    }
                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    Toast.makeText(ChatActivity.this, "Upload failed", Toast.LENGTH_SHORT).show();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private File uriToFile(Uri uri) throws Exception {
        InputStream inputStream = getContentResolver().openInputStream(uri);
        File file = new File(getCacheDir(), "temp_image.jpg");
        FileOutputStream outputStream = new FileOutputStream(file);
        byte[] buffer = new byte[1024];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }
        outputStream.flush();
        return file;
    }

    private void setupSignalR() {
        if (ChatService.getInstance().getHubConnection() == null) {
            Log.e("SIGNALR", "HubConnection is null. Make sure connect() was called.");
            return;
        }

        ChatService.getInstance().getHubConnection().on("ReceiveMessage", (message) -> {
            runOnUiThread(() -> {
                if (Objects.equals(message.getRoomId(), roomId)) {
                    adapter.addMessage(message);
                    binding.rvMessages.smoothScrollToPosition(adapter.getItemCount() - 1);
                }
            });
        }, Message.class);

        ChatService.getInstance().getHubConnection().on("UserTyping", (roomId, userId, username) -> {
            if (this.roomId.equals(roomId) && !userId.equals(StorageService.getInstance(this).getUserId())) {
                runOnUiThread(() -> {
                    getSupportActionBar().setSubtitle(username + " is typing...");
                });
            }
        }, String.class, String.class, String.class);

        ChatService.getInstance().getHubConnection().on("StopTyping", (roomId, userId) -> {
            if (this.roomId.equals(roomId)) {
                runOnUiThread(() -> {
                    getSupportActionBar().setSubtitle(null);
                });
            }
        }, String.class, String.class);

        ChatService.getInstance().getHubConnection().on("Error", (message) -> {
            runOnUiThread(() -> {
                Toast.makeText(this, "Error: " + message, Toast.LENGTH_SHORT).show();
            });
        }, String.class);

        ChatService.getInstance().joinRoom(roomId);
    }

    private void fetchMessages() {
        if (roomId == null || roomId.isEmpty()) {
            Toast.makeText(this, "Room ID is missing", Toast.LENGTH_SHORT).show();
            return;
        }

        RetrofitClient.getApiService(this).getMessages(roomId, 0, 50).enqueue(new Callback<MessageListResponse>() {
            @Override
            public void onResponse(Call<MessageListResponse> call, Response<MessageListResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Message> messages = response.body().getMessages();
                    adapter.setMessages(messages);
                    if (adapter.getItemCount() > 0) {
                        binding.rvMessages.scrollToPosition(adapter.getItemCount() - 1);
                    }
                } else {
                    Toast.makeText(ChatActivity.this, "Failed to load messages: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MessageListResponse> call, Throwable t) {
                Toast.makeText(ChatActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendMessage() {
        String content = binding.etMessage.getText().toString().trim();
        if (content.isEmpty()) return;

        String senderId = StorageService.getInstance(this).getUserId();
        ChatService.getInstance().sendMessage(roomId, senderId, content, "Text");
        binding.etMessage.setText("");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (roomId != null) {
            ChatService.getInstance().leaveRoomGroup(roomId);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
