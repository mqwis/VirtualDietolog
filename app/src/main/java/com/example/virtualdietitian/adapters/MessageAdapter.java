package com.example.virtualdietitian.adapters;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.models.Message;

import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private List<Message> messages;
    private int currentUserId;

    public MessageAdapter(List<Message> messages, int currentUserId) {
        this.messages = messages;
        this.currentUserId = currentUserId;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message msg = messages.get(position);
        holder.tvText.setText(msg.text);
        holder.tvTime.setText(msg.timestamp);

        if (msg.senderId == currentUserId) {

            holder.container.setGravity(Gravity.END);
            holder.tvText.setBackgroundResource(R.drawable.bg_message_outgoing);
        } else {

            holder.container.setGravity(Gravity.START);
            holder.tvText.setBackgroundResource(R.drawable.bg_message_incoming);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        LinearLayout container;
        TextView tvText, tvTime;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            container = (LinearLayout) itemView; // Корневой Layout
            tvText = itemView.findViewById(R.id.tvMessageText);
            tvTime = itemView.findViewById(R.id.tvTimestamp);
        }
    }
}