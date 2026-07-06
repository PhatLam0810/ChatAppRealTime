package com.example.chatapp.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.chatapp.R;
import com.example.chatapp.databinding.ActivityMainBinding;
import com.example.chatapp.models.Room;
import com.example.chatapp.models.User;
import com.example.chatapp.network.RetrofitClient;
import com.example.chatapp.utils.StorageService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.chatapp.network.RoomListResponse;
import com.example.chatapp.network.UserListResponse;
import com.example.chatapp.network.NotificationListResponse;
import com.example.chatapp.network.NotificationUnreadCountResponse;
import com.example.chatapp.ui.adapters.RoomAdapter;
import com.example.chatapp.network.ChatService;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.example.chatapp.models.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.os.Build;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.google.firebase.messaging.FirebaseMessaging;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private RoomAdapter adapter;
    private TextView tvBadge;
    private int unreadNotifications = 0;
    private static final String CHANNEL_ID = "chat_notifications";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        StorageService storage = StorageService.getInstance(this);
        if (!storage.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        android.util.Log.d("CHAT_DEBUG", "Current User ID: " + storage.getUserId());
        android.util.Log.d("CHAT_DEBUG", "Current User Name: " + storage.getUserName());
        android.util.Log.d("CHAT_DEBUG", "Current Token: " + storage.getToken());

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        
        binding.rvRooms.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RoomAdapter(new ArrayList<>(), storage.getUserId(), this::onRoomClick);
        binding.rvRooms.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(this::fetchRooms);
        binding.fabCreateRoom.setOnClickListener(v -> {
            startActivity(new Intent(this, CreateRoomActivity.class));
        });

        // Connect SignalR
        ChatService.getInstance().connect(storage.getUserId(), storage.getToken());
        setupStatusListener();
        setupNotificationListener();
        createNotificationChannel();

        fetchRooms();
        fetchNotifications();
        requestNotificationPermission();
        updateFCMToken();
    }

    private void updateFCMToken() {
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Log.w("FCM", "Fetching FCM registration token failed", task.getException());
                return;
            }

            String token = task.getResult();
            StorageService.getInstance(this).saveFCMToken(token);
            
            Map<String, Object> body = new java.util.HashMap<>();
            body.put("deviceToken", token);
            body.put("platform", "Android");
            body.put("deviceName", android.os.Build.MODEL);
            body.put("appVersion", "1.0.0");
            
            RetrofitClient.getApiService(this).registerDevice(body).enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                    if (response.isSuccessful()) {
                        Log.d("FCM", "Device token registered on server");
                    }
                }

                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {
                    Log.e("FCM", "Failed to register device token", t);
                }
            });
        });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Chat Notifications",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifications for new messages");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    private void setupNotificationListener() {
        ChatService.getInstance().getHubConnection().on("NewNotification", (notification) -> {
            runOnUiThread(() -> {
                // Nếu không ở trong chính phòng chat đó thì mới báo
                if (!Objects.equals(notification.getRoomId(), ChatService.getInstance().getActiveRoomId())) {
                    unreadNotifications++;
                    updateBadge();
                    showSystemNotification(notification);
                }
            });
        }, Notification.class);
    }

    private void showSystemNotification(Notification notification) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("roomId", notification.getRoomId());
        intent.putExtra("roomName", notification.getTitle());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notifications)
                .setContentTitle(notification.getTitle())
                .setContentText(notification.getContent())
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    private void fetchNotifications() {
        RetrofitClient.getApiService(this).getUnreadCount().enqueue(new Callback<NotificationUnreadCountResponse>() {
            @Override
            public void onResponse(Call<NotificationUnreadCountResponse> call, Response<NotificationUnreadCountResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    unreadNotifications = response.body().getUnreadCount();
                    updateBadge();
                }
            }

            @Override
            public void onFailure(Call<NotificationUnreadCountResponse> call, Throwable t) {}
        });
    }

    private void updateBadge() {
        if (tvBadge != null) {
            if (unreadNotifications > 0) {
                tvBadge.setText(String.valueOf(unreadNotifications));
                tvBadge.setVisibility(android.view.View.VISIBLE);
            } else {
                tvBadge.setVisibility(android.view.View.GONE);
            }
        }
    }

    private void setupStatusListener() {
        ChatService.getInstance().getHubConnection().on("UserStatusChanged", (userId, isOnline, lastSeen) -> {
            runOnUiThread(() -> {
                // Khi có người online/offline, load lại danh sách để cập nhật chấm xanh
                fetchRooms();
            });
        }, String.class, Boolean.class, String.class);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchNotifications();
    }

    private void onRoomClick(Room room) {
        if (room.getId() != null) {
            openChat(room.getId(), room.getName(), room);
        } else {
            // Trường hợp user chưa có room, cần gọi create-or-get
            User otherUser = null;
            if (room.getMembers() != null) {
                for (User member : room.getMembers()) {
                    if (!member.getId().equals(StorageService.getInstance(this).getUserId())) {
                        otherUser = member;
                        break;
                    }
                }
            }
            if (otherUser != null) {
                createOrGetRoom(otherUser.getId(), otherUser.getName());
            }
        }
    }

    private void openChat(String roomId, String roomName, Room room) {
        String displayName = roomName;
        if (displayName == null || displayName.isEmpty()) {
            if (room != null && room.getMembers() != null) {
                String currentUserId = StorageService.getInstance(this).getUserId();
                for (User member : room.getMembers()) {
                    if (!member.getId().equals(currentUserId)) {
                        displayName = member.getName();
                        break;
                    }
                }
            }
        }

        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("roomId", roomId);
        intent.putExtra("roomName", displayName != null ? displayName : "Chat");
        startActivity(intent);
    }

    private void createOrGetRoom(String userId, String userName) {
        Map<String, String> body = new java.util.HashMap<>();
        body.put("userId", userId);

        RetrofitClient.getApiService(this)
                .createOrGetRoom(body)
                .enqueue(new Callback<Room>() {
                    @Override
                    public void onResponse(Call<Room> call, Response<Room> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            openChat(response.body().getId(), response.body().getName(), response.body());
                        } else {
                            Toast.makeText(MainActivity.this, "Failed to start chat", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Room> call, Throwable t) {
                        Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchRooms() {
        binding.swipeRefresh.setRefreshing(true);

        RetrofitClient.getApiService(this)
                .getUsersToChat(0, 50)
                .enqueue(new Callback<UserListResponse>() {

                    @Override
                    public void onResponse(Call<UserListResponse> call,
                                           Response<UserListResponse> response) {

                        binding.swipeRefresh.setRefreshing(false);

                        if (response.isSuccessful() && response.body() != null) {
                            List<Room> fakeRooms = new ArrayList<>();
                            for (User user : response.body().getUsers()) {
                                if (user == null) continue;
                                Room room = new Room();
                                // Nếu roomId là chuỗi 000... (như trong JSON bạn gửi), coi như chưa có room
                                String rid = user.getRoomId();
                                if (rid != null && !rid.isEmpty() && !rid.startsWith("00000000")) {
                                    room.setId(rid);
                                }
                                room.setName(user.getName());
                                room.setAvatar(user.getAvatar());
                                room.setGroup(false);
                                List<User> members = new ArrayList<>();
                                members.add(user);
                                room.setMembers(members);
                                fakeRooms.add(room);
                            }
                            adapter.updateRooms(fakeRooms);
                        } else {
                            Toast.makeText(
                                    MainActivity.this,
                                    "Failed to load rooms",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<UserListResponse> call, Throwable t) {
                        binding.swipeRefresh.setRefreshing(false);

                        Toast.makeText(
                                MainActivity.this,
                                "Error: " + t.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                });
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        
        MenuItem notificationItem = menu.findItem(R.id.action_notification);
        if (notificationItem != null) {
            android.view.View actionView = notificationItem.getActionView();
            tvBadge = actionView.findViewById(R.id.tvBadge);
            actionView.setOnClickListener(v -> {
                startActivity(new Intent(this, NotificationActivity.class));
            });
            updateBadge();
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        String token = StorageService.getInstance(this).getFCMToken();
        if (token != null) {
            Map<String, String> body = new java.util.HashMap<>();
            body.put("deviceToken", token);
            RetrofitClient.getApiService(this).deactivateDevice(body).enqueue(new Callback<Map<String, String>>() {
                @Override
                public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {}
                @Override
                public void onFailure(Call<Map<String, String>> call, Throwable t) {}
            });
        }
        StorageService.getInstance(this).clear();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
