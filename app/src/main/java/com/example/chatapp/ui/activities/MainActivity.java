package com.example.chatapp.ui.activities;

import android.content.Intent;
import android.os.Bundle;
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
import com.example.chatapp.ui.adapters.RoomAdapter;
import com.example.chatapp.network.ChatService;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private RoomAdapter adapter;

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

        fetchRooms();
    }

    private void setupStatusListener() {
        ChatService.getInstance().getHubConnection().on("UserStatusChanged", (userId, isOnline, lastSeen) -> {
            runOnUiThread(() -> {
                // Khi có người online/offline, load lại danh sách để cập nhật chấm xanh
                fetchRooms();
            });
        }, String.class, Boolean.class, String.class);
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
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_logout) {
            StorageService.getInstance(this).clear();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
