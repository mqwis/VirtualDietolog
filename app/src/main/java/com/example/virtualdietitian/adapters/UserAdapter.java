package com.example.virtualdietitian.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.virtualdietitian.R;
import com.example.virtualdietitian.models.User;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> users;
    private OnUserClickListener clickListener;
    private OnUserDeleteListener deleteListener;

    public interface OnUserClickListener {
        void onUserClick(User user);
    }

    public interface OnUserDeleteListener {
        void onUserDelete(User user);
    }

    public UserAdapter(List<User> users) {
        this.users = users;
    }

    public void setOnUserClickListener(OnUserClickListener listener) {
        this.clickListener = listener;
    }

    public void setOnUserDeleteListener(OnUserDeleteListener listener) {
        this.deleteListener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user_admin, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        holder.tvName.setText(user.name + " " + user.surname);
        holder.tvEmail.setText(user.email);


        if (user.name.endsWith("а") || user.name.endsWith("я")) {
            holder.ivAvatar.setImageResource(R.drawable.avatar_female);
        } else {
            holder.ivAvatar.setImageResource(R.drawable.avatar_male);
        }

        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onUserClick(user);
        });


        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) deleteListener.onUserDelete(user);
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail;
        ImageView ivAvatar;
        ImageButton btnDelete;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvEmail = itemView.findViewById(R.id.tvUserEmail);
            ivAvatar = itemView.findViewById(R.id.ivUserAvatar);
            btnDelete = itemView.findViewById(R.id.btnDeleteUser);
        }
    }
}