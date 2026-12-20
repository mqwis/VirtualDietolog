package com.example.virtualdietitian.fragments;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.adapters.UserAdapter;
import com.example.virtualdietitian.database.DatabaseHelper;
import com.example.virtualdietitian.models.User;

import java.util.ArrayList;
import java.util.List;

public class AdminChatListFragment extends Fragment {

    private RecyclerView rvChatUsers;
    private UserAdapter adapter;
    private List<User> userList = new ArrayList<>();
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_chat_list, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        rvChatUsers = view.findViewById(R.id.rvChatUsers);
        rvChatUsers.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new UserAdapter(userList);

        // Устанавливаем слушатель, передаем объект User целиком
        adapter.setOnUserClickListener(user -> openChat(user));

        rvChatUsers.setAdapter(adapter);
        loadUsers();
        return view;
    }

    private void loadUsers() {
        userList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, name, surname, email, role FROM users WHERE role='user'", null);
        if (c.moveToFirst()) {
            do {
                User u = new User();
                u.id = c.getInt(0);
                u.name = c.getString(1);
                u.surname = c.getString(2);
                u.email = c.getString(3);
                u.role = c.getString(4);
                userList.add(u);
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        adapter.notifyDataSetChanged();
    }

    private void openChat(User user) {
        ChatFragment chatFragment = new ChatFragment();
        Bundle args = new Bundle();
        args.putInt("otherUserId", user.id);
        args.putString("otherUserName", user.name + " " + user.surname); // Передаем имя для шапки
        chatFragment.setArguments(args);

        getParentFragmentManager().beginTransaction()
                .replace(R.id.adminContainer, chatFragment)
                .addToBackStack(null)
                .commit();
    }
}