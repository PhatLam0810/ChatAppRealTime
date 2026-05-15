package com.example.chatapp.ui.adapters;

import android.view.LayoutInflater;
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
        this.rooms = rooms;
        this.currentUserId = currentUserId;
        this.listener = listener;
    }

    public void updateRooms(List<Room> newRooms) {
        this.rooms = newRooms;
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
        return rooms.size();
    }

    class RoomViewHolder extends RecyclerView.ViewHolder {
        private ItemRoomBinding binding;

        public RoomViewHolder(ItemRoomBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Room room) {
            String displayName = room.getName();
            if (displayName == null || displayName.isEmpty()) {
                // For 1-to-1 chat, find the other participant
                if (room.getMembers() != null) {
                    for (User member : room.getMembers()) {
                        if (!member.getId().equals(currentUserId)) {
                            displayName = member.getName();
                            break;
                        }
                    }
                }
            }
            if (displayName == null) displayName = "Unnamed Room";
            
            binding.tvRoomName.setText(displayName);
            
            if (room.getLastMessage() != null) {
                String prefix = "";
                if (room.getLastMessage().getSenderName() != null) {
                    prefix = room.getLastMessage().getSenderName() + ": ";
                }
                binding.tvLastMessage.setText(prefix + room.getLastMessage().getContent());
                // TODO: Format date correctly
                binding.tvTime.setText(room.getLastMessage().getCreatedAt());
            } else {
                binding.tvLastMessage.setText("No messages yet");
                binding.tvTime.setText("");
            }

            Glide.with(itemView.getContext())
                    .load(room.getAvatar())
                    .placeholder(R.mipmap.ic_launcher)
                    .into(binding.ivRoom);

            itemView.setOnClickListener(v -> listener.onRoomClick(room));
        }
    }
}
