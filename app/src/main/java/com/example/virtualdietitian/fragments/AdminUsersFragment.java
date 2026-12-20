package com.example.virtualdietitian.fragments;

import android.app.AlertDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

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

public class AdminUsersFragment extends Fragment {

    private RecyclerView rvUsers;
    private UserAdapter adapter;
    private List<User> userList = new ArrayList<>();
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_users, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        rvUsers = view.findViewById(R.id.rvUsers);
        rvUsers.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new UserAdapter(userList);


        adapter.setOnUserClickListener(user -> openUserDetail(user.id));


        adapter.setOnUserDeleteListener(user -> showDeleteConfirmation(user));

        rvUsers.setAdapter(adapter);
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

    private void openUserDetail(int userId) {
        AdminUserDetailFragment fragment = new AdminUserDetailFragment();
        Bundle args = new Bundle();
        args.putInt("userId", userId);
        fragment.setArguments(args);

        getParentFragmentManager().beginTransaction()
                .replace(R.id.adminContainer, fragment)
                .addToBackStack(null)
                .commit();
    }

    private void showDeleteConfirmation(User user) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Удаление пользователя")
                .setMessage("Вы уверены, что хотите удалить пользователя " + user.name + " " + user.surname + "?\n\nВсе его данные (дневник, вес, сообщения) будут удалены безвозвратно.")
                .setPositiveButton("Удалить", (dialog, which) -> deleteUser(user.id))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void deleteUser(int userId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();


        db.delete("users", "id=?", new String[]{String.valueOf(userId)});
        db.delete("food_diary", "userId=?", new String[]{String.valueOf(userId)});
        db.delete("weight_history", "userId=?", new String[]{String.valueOf(userId)});
        db.delete("messages", "senderId=? OR receiverId=?", new String[]{String.valueOf(userId), String.valueOf(userId)});

        db.close();

        Toast.makeText(requireContext(), "Пользователь удален", Toast.LENGTH_SHORT).show();
        loadUsers(); // Обновляем список
    }
}