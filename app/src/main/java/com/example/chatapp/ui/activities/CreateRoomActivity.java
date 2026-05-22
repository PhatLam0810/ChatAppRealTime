package com.example.chatapp.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.chatapp.databinding.ActivityCreateRoomBinding;
import com.example.chatapp.models.Room;
import com.example.chatapp.models.User;
import com.example.chatapp.network.RetrofitClient;
import com.example.chatapp.ui.adapters.UserAdapter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateRoomActivity extends AppCompatActivity {
    private ActivityCreateRoomBinding binding;
    private UserAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateRoomBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        binding.rvUsers.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UserAdapter(new ArrayList<>(), this::onUserClick);
        binding.rvUsers.setAdapter(adapter);

    }



    private void onUserClick(User user) {
        if (user.getRoomId() != null) {
            openChat(user.getRoomId(), user.getName());
        } else {
            createOrGetRoom(user.getId(), user.getName());
        }
    }

    private void createOrGetRoom(String targetUserId, String name) {
        Map<String, String> body = new HashMap<>();
        body.put("targetUserId", targetUserId);

        RetrofitClient.getApiService(this).createOrGetRoom(body).enqueue(new Callback<Room>() {
            @Override
            public void onResponse(Call<Room> call, Response<Room> response) {
                if (response.isSuccessful() && response.body() != null) {
                    openChat(response.body().getId(), name);
                }
            }

            @Override
            public void onFailure(Call<Room> call, Throwable t) {
                Toast.makeText(CreateRoomActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openChat(String roomId, String roomName) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("roomId", roomId);
        intent.putExtra("roomName", roomName);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
