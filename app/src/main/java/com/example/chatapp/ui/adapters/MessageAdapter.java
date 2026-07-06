package com.example.chatapp.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.chatapp.databinding.ItemMessageReceivedBinding;
import com.example.chatapp.databinding.ItemMessageSentBinding;
import com.example.chatapp.models.Message;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_SENT = 1;
    private static final int TYPE_RECEIVED = 2;

    private List<Message> messages;
    private String senderId;

    public MessageAdapter(List<Message> messages, String currentUserId) {
        this.messages = messages != null ? messages : new java.util.ArrayList<>();
        this.senderId = currentUserId;
    }

    public void addMessage(Message message) {
        if (messages == null) {
            messages = new java.util.ArrayList<>();
        }
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages != null ? messages : new java.util.ArrayList<>();
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        // Nếu là tôi (senderId khớp với currentUserId) -> bên PHẢI (SENT layout)
        // Nếu là người khác -> bên TRÁI (RECEIVED layout)
        if (Objects.equals(messages.get(position).getSenderId(), senderId)) {
            return TYPE_SENT;
        } else {
            return TYPE_RECEIVED;
        }
    }

    private String formatTime(String dateStr) {
        if (dateStr == null || dateStr.isEmpty()) return "";
        try {
            // Hỗ trợ nhiều định dạng ISO 8601 phổ biến
            String pattern = dateStr.contains(".") ? "yyyy-MM-dd'T'HH:mm:ss.SSS" : "yyyy-MM-dd'T'HH:mm:ss";
            if (dateStr.endsWith("Z")) {
                pattern += "'Z'";
            }
            
            SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date date = sdf.parse(dateStr);
            
            SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm", Locale.getDefault());
            timeFmt.setTimeZone(TimeZone.getDefault());
            return timeFmt.format(date);
        } catch (Exception e) {
            if (dateStr.length() >= 16) {
                return dateStr.substring(11, 16);
            }
            return dateStr;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_SENT) {
            ItemMessageSentBinding binding = ItemMessageSentBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new SentViewHolder(binding);
        } else {
            ItemMessageReceivedBinding binding = ItemMessageReceivedBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
            return new ReceivedViewHolder(binding);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message message = messages.get(position);
        if (holder instanceof SentViewHolder) {
            ((SentViewHolder) holder).bind(message);
        } else {
            ((ReceivedViewHolder) holder).bind(message);
        }
    }

    @Override
    public int getItemCount() {
        return messages != null ? messages.size() : 0;
    }

    class SentViewHolder extends RecyclerView.ViewHolder {
        private ItemMessageSentBinding binding;

        public SentViewHolder(ItemMessageSentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Message message) {
            android.util.Log.d("CHAT_DEBUG", "SentViewHolder bind: " + message.getContent());
            if ("Image".equalsIgnoreCase(message.getType())) {
                binding.tvMessage.setVisibility(View.GONE);
                binding.ivImage.setVisibility(View.VISIBLE);
                Glide.with(itemView.getContext()).load(message.getContent()).into(binding.ivImage);
            } else {
                binding.tvMessage.setVisibility(View.VISIBLE);
                binding.ivImage.setVisibility(View.GONE);
                binding.tvMessage.setText(message.getContent());
            }
            binding.tvTime.setText(formatTime(message.getCreatedAt()));
        }
    }

    class ReceivedViewHolder extends RecyclerView.ViewHolder {
        private ItemMessageReceivedBinding binding;

        public ReceivedViewHolder(ItemMessageReceivedBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Message message) {
            android.util.Log.d("CHAT_DEBUG", "ReceivedViewHolder bind: " + message.getContent());
            binding.tvSenderName.setText(message.getSenderName() != null ? message.getSenderName() : "Unknown");
            if ("Image".equalsIgnoreCase(message.getType())) {
                binding.tvMessage.setVisibility(View.GONE);
                binding.ivImage.setVisibility(View.VISIBLE);
                Glide.with(itemView.getContext()).load(message.getContent()).into(binding.ivImage);
            } else {
                binding.tvMessage.setVisibility(View.VISIBLE);
                binding.ivImage.setVisibility(View.GONE);
                binding.tvMessage.setText(message.getContent());
            }
            binding.tvTime.setText(formatTime(message.getCreatedAt()));

            if (message.getSender() != null) {
                Glide.with(itemView.getContext()).load(message.getSender().getAvatar()).circleCrop().into(binding.ivSender);
            }
        }
    }
}
