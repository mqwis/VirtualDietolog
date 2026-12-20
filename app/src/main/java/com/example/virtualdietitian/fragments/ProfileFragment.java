package com.example.virtualdietitian.fragments;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.activities.LoginActivity;
import com.example.virtualdietitian.database.DatabaseHelper;
import com.example.virtualdietitian.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail;
    private ImageView ivAvatar;
    private EditText etAge, etHeight, etWeight;
    private Spinner spinnerGoal;
    private Button btnSaveProfile, btnLogout;

    private DatabaseHelper dbHelper;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        session = new SessionManager(requireContext());

        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        ivAvatar = view.findViewById(R.id.ivAvatar);
        etAge = view.findViewById(R.id.etAge);
        etHeight = view.findViewById(R.id.etHeight);
        etWeight = view.findViewById(R.id.etWeight);
        spinnerGoal = view.findViewById(R.id.spinnerGoal);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);
        btnLogout = view.findViewById(R.id.btnLogout);

        String[] goals = {"Похудение", "Поддержание веса", "Набор массы"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, goals);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGoal.setAdapter(adapter);

        loadProfile();

        btnSaveProfile.setOnClickListener(v -> saveProfile());

        btnLogout.setOnClickListener(v -> {
            session.logout();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
        });

        return view;
    }

    private void loadProfile() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT name, surname, email, age, height, weight, goal, gender FROM users WHERE id=?",
                new String[]{String.valueOf(session.getUserId())});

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

            if (age > 0) etAge.setText(String.valueOf(age));
            if (height > 0) etHeight.setText(String.valueOf(height));
            if (weight > 0) etWeight.setText(String.valueOf(weight));

            if (goal != null) {
                for (int i = 0; i < spinnerGoal.getCount(); i++) {
                    if (spinnerGoal.getItemAtPosition(i).toString().equals(goal)) {
                        spinnerGoal.setSelection(i);
                        break;
                    }
                }
            }

            if ("Женский".equals(gender)) {
                ivAvatar.setImageResource(R.drawable.avatar_female);
            } else {
                ivAvatar.setImageResource(R.drawable.avatar_male);
            }
        }
        c.close();
        db.close();
    }

    private void saveProfile() {
        try {
            int age = Integer.parseInt(etAge.getText().toString().trim());
            double height = Double.parseDouble(etHeight.getText().toString().trim());
            double weight = Double.parseDouble(etWeight.getText().toString().trim());
            String goal = spinnerGoal.getSelectedItem().toString();

            // 1. Обновляем основную информацию в таблице users
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            android.content.ContentValues cvUser = new android.content.ContentValues();
            cvUser.put("age", age);
            cvUser.put("height", height);
            cvUser.put("weight", weight);
            cvUser.put("goal", goal);
            db.update("users", cvUser, "id=?", new String[]{String.valueOf(session.getUserId())});


            String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

            android.content.ContentValues cvHistory = new android.content.ContentValues();
            cvHistory.put("userId", session.getUserId());
            cvHistory.put("weight", weight);
            cvHistory.put("date", currentDate);
            long historyResult = db.insert("weight_history", null, cvHistory);

            db.close();

            if (historyResult > 0) {
                Toast.makeText(requireContext(), "Вес записан в историю!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(requireContext(), "Ошибка записи истории", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(requireContext(), "Ошибка ввода: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }
}