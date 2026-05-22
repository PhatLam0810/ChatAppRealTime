package com.example.chatapp.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.chatapp.R;
import com.example.chatapp.databinding.ItemRoomBinding;
import com.example.chatapp.models.Room;
import com.example.chatapp.models.User;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {
    private List<Room> rooms;
    private OnRoomClickListener listener;
    private String currentUserId;

    public interface OnRoomClickListener {
        void onRoomClick(Room room);
    }

    public RoomAdapter(List<Room> rooms, String currentUserId, OnRoomClickListener listener) {
        this.rooms = rooms != null ? rooms : new java.util.ArrayList<>();
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void updateRooms(List<Room> newRooms) {
        this.rooms = newRooms != null ? newRooms : new java.util.ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRoomBinding binding = ItemRoomBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new RoomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = rooms.get(position);
        holder.bind(room);
    }

    @Override
    public int getItemCount() {
        return rooms != null ? rooms.size() : 0;
    }

    class RoomViewHolder extends RecyclerView.ViewHolder {
        private ItemRoomBinding binding;

        public RoomViewHolder(ItemRoomBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Room room) {
            String displayName = room.getName();
            boolean isOnline = false;

            // Tìm đối phương trong list members (cho chat 1-1)
            User otherUser = null;
            if (room.getMembers() != null) {
                for (User member : room.getMembers()) {
                    if (!member.getId().equals(currentUserId)) {
                        otherUser = member;
                        break;
                    }
                }
            }

            if (displayName == null || displayName.isEmpty()) {
                if (otherUser != null) {
                    displayName = otherUser.getName();
                    isOnline = otherUser.isOnline();
                }
            } else if (!room.isGroup() && otherUser != null) {
                isOnline = otherUser.isOnline();
            }

            binding.tvRoomName.setText(displayName != null ? displayName : "Unnamed Room");
            binding.tvMemberCount.setText(room.getParticipantCount() + " members");
            binding.tvMemberCount.setVisibility(room.isGroup() ? View.VISIBLE : View.GONE);
            
            // Hiển thị chấm xanh nếu là chat 1-1 và đối phương online
            if (!room.isGroup() && isOnline) {
                binding.viewOnlineStatus.setVisibility(View.VISIBLE);
            } else {
                binding.viewOnlineStatus.setVisibility(View.GONE);
            }

            if (room.getUnreadCount() > 0) {
                binding.tvUnreadCount.setVisibility(View.VISIBLE);
                binding.tvUnreadCount.setText(String.valueOf(room.getUnreadCount()));
            } else {
                binding.tvUnreadCount.setVisibility(View.GONE);
            }
            
            if (room.getLastMessage() != null) {
                String prefix = "";
                if (room.isGroup() && room.getLastMessage().getSenderName() != null) {
                    prefix = room.getLastMessage().getSenderName() + ": ";
                }
                binding.tvLastMessage.setText(prefix + room.getLastMessage().getContent());
                binding.tvTime.setText(room.getLastMessage().getCreatedAt());
            } else {
                // Nếu không có tin nhắn, hiển thị trạng thái online/offline cho chat 1-1
                if (!room.isGroup() && otherUser != null) {
                    binding.tvLastMessage.setText(otherUser.isOnline() ? "Active now" : "Offline");
                } else {
                    binding.tvLastMessage.setText("No messages yet");
                }
                binding.tvTime.setText("");
            }

            String avatarUrl = room.getAvatar();
            if ((avatarUrl == null || avatarUrl.isEmpty()) && otherUser != null) {
                avatarUrl = otherUser.getAvatar();
            }

            Glide.with(itemView.getContext())
                    .load(avatarUrl)
                    .placeholder(R.mipmap.ic_launcher)
                    .circleCrop()
                    .into(binding.ivRoom);

            itemView.setOnClickListener(v -> listener.onRoomClick(room));
        }
    }
}
