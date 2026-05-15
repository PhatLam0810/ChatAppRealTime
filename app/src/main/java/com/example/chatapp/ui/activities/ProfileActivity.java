package com.example.chatapp.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.chatapp.databinding.ActivityProfileBinding;
import com.example.chatapp.utils.StorageService;

public class ProfileActivity extends AppCompatActivity {
    private ActivityProfileBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        StorageService storage = StorageService.getInstance(this);
        binding.tvUserName.setText(storage.getUserName());
        binding.tvUserId.setText("ID: " + storage.getUserId());

        binding.btnLogout.setOnClickListener(v -> {
            storage.clear();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
