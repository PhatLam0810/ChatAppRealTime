package com.example.chatapp.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.chatapp.databinding.ActivityNotificationBinding;
import com.example.chatapp.models.Notification;
import com.example.chatapp.network.NotificationListResponse;
import com.example.chatapp.network.RetrofitClient;
import com.example.chatapp.ui.adapters.NotificationAdapter;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NotificationActivity extends AppCompatActivity {
    private ActivityNotificationBinding binding;
    private NotificationAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNotificationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Notifications");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        adapter = new NotificationAdapter(this::onNotificationClick);
        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(this));
        binding.rvNotifications.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(this::fetchNotifications);
        
        fetchNotifications();
    }

    private void fetchNotifications() {
        binding.swipeRefresh.setRefreshing(true);
        RetrofitClient.getApiService(this).getNotifications(0, 50).enqueue(new Callback<NotificationListResponse>() {
            @Override
            public void onResponse(Call<NotificationListResponse> call, Response<NotificationListResponse> response) {
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    List<Notification> notifications = response.body().getNotifications();
                    adapter.setNotifications(notifications);
                    binding.tvEmpty.setVisibility(notifications.isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onFailure(Call<NotificationListResponse> call, Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(NotificationActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onNotificationClick(Notification notification) {
        if (!notification.isRead()) {
            markAsRead(notification.getId());
        }

        if ("Message".equalsIgnoreCase(notification.getType()) && notification.getRoomId() != null) {
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra("roomId", notification.getRoomId());
            intent.putExtra("roomName", notification.getTitle());
            startActivity(intent);
        }
    }

    private void markAsRead(String notificationId) {
        RetrofitClient.getApiService(this).markNotificationRead(notificationId).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    fetchNotifications();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {}
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
