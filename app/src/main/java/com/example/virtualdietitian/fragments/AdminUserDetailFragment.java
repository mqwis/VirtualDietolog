package com.example.virtualdietitian.fragments;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.database.DatabaseHelper;

public class AdminUserDetailFragment extends Fragment {

    private int userId;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_user_detail, container, false);

        dbHelper = new DatabaseHelper(requireContext());

        if (getArguments() != null) {
            userId = getArguments().getInt("userId", -1);
        }

        ImageView ivAvatar = view.findViewById(R.id.ivDetailAvatar);
        TextView tvName = view.findViewById(R.id.tvDetailName);
        TextView tvEmail = view.findViewById(R.id.tvDetailEmail);
        TextView tvAge = view.findViewById(R.id.tvDetailAge);
        TextView tvHeight = view.findViewById(R.id.tvDetailHeight);
        TextView tvWeight = view.findViewById(R.id.tvDetailWeight);
        TextView tvGoal = view.findViewById(R.id.tvDetailGoal);
        ImageButton btnBack = view.findViewById(R.id.btnBackToUsers);

        btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());

        loadUserData(userId, ivAvatar, tvName, tvEmail, tvAge, tvHeight, tvWeight, tvGoal);

        return view;
    }

    private void loadUserData(int id, ImageView ivAvatar, TextView tvName, TextView tvEmail,
                              TextView tvAge, TextView tvHeight, TextView tvWeight, TextView tvGoal) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT name, surname, email, age, height, weight, goal, gender FROM users WHERE id=?",
                new String[]{String.valueOf(id)});

        if (c.moveToFirst()) {
            String name = c.getString(0);
            String surname = c.getString(1);
            String email = c.getString(2);
            int age = c.getInt(3);
            double height = c.getDouble(4);
            double weight = c.getDouble(5);
            String goal = c.getString(6);
            String gender = c.getString(7);

            tvName.setText(name + " " + surname);
            tvEmail.setText(email);
            tvAge.setText(String.valueOf(age));
            tvHeight.setText((int)height + " см");
            tvWeight.setText((int)weight + " кг");
            tvGoal.setText(goal != null ? goal : "Не указана");

            if ("Женский".equals(gender)) {
                ivAvatar.setImageResource(R.drawable.avatar_female);
            } else {
                ivAvatar.setImageResource(R.drawable.avatar_male);
            }
        }
        c.close();
        db.close();
    }
}