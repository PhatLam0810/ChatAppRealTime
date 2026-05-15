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
import com.example.chatapp.network.RetrofitClient;
import com.example.chatapp.utils.StorageService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.example.chatapp.network.RoomListResponse;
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

        fetchRooms();
    }

    private void onRoomClick(Room room) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("roomId", room.getId());
        intent.putExtra("roomName", room.getName());
        startActivity(intent);
    }

    private void fetchRooms() {
        binding.swipeRefresh.setRefreshing(true);

        RetrofitClient.getApiService(this)
                .getAllRooms()
                .enqueue(new Callback<RoomListResponse>() {

                    @Override
                    public void onResponse(Call<RoomListResponse> call,
                                           Response<RoomListResponse> response) {

                        binding.swipeRefresh.setRefreshing(false);

                        if (response.isSuccessful() && response.body() != null) {
                            adapter.updateRooms(response.body().getRooms());
                        } else {
                            Toast.makeText(
                                    MainActivity.this,
                                    "Failed to load rooms",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<RoomListResponse> call, Throwable t) {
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
