package com.example.virtualdietitian.fragments;

import android.app.AlertDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.database.DatabaseHelper;
import com.example.virtualdietitian.utils.CalorieCalculator;
import com.example.virtualdietitian.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView tvGreeting, tvDate, tvCalories, tvProteins, tvFats, tvCarbs, tvAdvice;
    private TextView tvWaterProgress, tvBfCal, tvLunchCal, tvDinnerCal, tvSnackCal;
    private ProgressBar pbCalories;
    private Button btnFillProfile, btnAddWater;
    private SessionManager session;
    private DatabaseHelper dbHelper;
    private double dailyWaterGoal = 2.0; // 2 литра

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        session = new SessionManager(requireContext());
        dbHelper = new DatabaseHelper(requireContext());

        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvDate = view.findViewById(R.id.tvDate);
        tvCalories = view.findViewById(R.id.tvCalories);
        tvProteins = view.findViewById(R.id.tvProteins);
        tvFats = view.findViewById(R.id.tvFats);
        tvCarbs = view.findViewById(R.id.tvCarbs);
        tvAdvice = view.findViewById(R.id.tvAdvice);
        pbCalories = view.findViewById(R.id.pbCalories);
        btnFillProfile = view.findViewById(R.id.btnFillProfile);

        // Новые поля
        tvWaterProgress = view.findViewById(R.id.tvWaterProgress);
        btnAddWater = view.findViewById(R.id.btnAddWater);
        tvBfCal = view.findViewById(R.id.tvBfCal);
        tvLunchCal = view.findViewById(R.id.tvLunchCal);
        tvDinnerCal = view.findViewById(R.id.tvDinnerCal);
        tvSnackCal = view.findViewById(R.id.tvSnackCal);

        tvDate.setText(new SimpleDateFormat("d MMMM yyyy", new Locale("ru")).format(new Date()));

        btnFillProfile.setOnClickListener(v -> showProfileDialog());
        btnAddWater.setOnClickListener(v -> addWater());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        int userId = session.getUserId();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor c = db.rawQuery("SELECT name, age, height, weight, goal, gender FROM users WHERE id=?", new String[]{String.valueOf(userId)});
        if (c.moveToFirst()) {
            String name = c.getString(0);
            int age = c.getInt(1);
            double height = c.getDouble(2);
            double weight = c.getDouble(3);
            String goal = c.getString(4);
            String gender = c.getString(5);

            if (goal == null || goal.isEmpty()) goal = "Поддержание веса";
            if (gender == null || gender.isEmpty()) gender = "Женский";

            tvGreeting.setText("Привет, " + name + "!");

            if (height == 0 || weight == 0 || age == 0) {
                tvCalories.setText("Заполните профиль");
                tvProteins.setText("Б: 0");
                tvFats.setText("Ж: 0");
                tvCarbs.setText("У: 0");
                pbCalories.setProgress(0);
                c.close();
                db.close();
                return;
            }

            double[] norms = CalorieCalculator.calculateAll(gender, age, height, weight, 1, goal);
            double normCal = norms[0];
            double normProt = norms[1];
            double normFat = norms[2];
            double normCarb = norms[3];

            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());


            Cursor cFood = db.rawQuery("SELECT SUM(calories), SUM(proteins), SUM(fats), SUM(carbohydrates) FROM food_diary WHERE userId=? AND date=?",
                    new String[]{String.valueOf(userId), today});

            double eaten = 0, prot = 0, fat = 0, carb = 0;
            if (cFood.moveToFirst() && !cFood.isNull(0)) {
                eaten = cFood.getDouble(0);
                prot = cFood.getDouble(1);
                fat = cFood.getDouble(2);
                carb = cFood.getDouble(3);
            }
            cFood.close();

            tvCalories.setText((int)eaten + " / " + (int)normCal);
            tvProteins.setText("Б: " + Math.round(prot) + " / " + (int)normProt);
            tvFats.setText("Ж: " + Math.round(fat) + " / " + (int)normFat);
            tvCarbs.setText("У: " + Math.round(carb) + " / " + (int)normCarb);

            int progress = (int) ((eaten / normCal) * 100);
            pbCalories.setProgress(Math.min(progress, 100));


            loadMealCalories(db, userId, today);


            loadWater(db, userId, today);

            if (eaten > normCal) {
                tvAdvice.setText("Совет: Вы превысили норму калорий. Постарайтесь быть активнее.");
            } else if (eaten == 0) {
                tvAdvice.setText("Совет: Добавьте завтрак в дневник, чтобы начать отслеживание!");
            } else {
                tvAdvice.setText("Совет: Отличное начало! Не забывайте пить воду.");
            }
        }
        c.close();
        db.close();
    }

    private void loadMealCalories(SQLiteDatabase db, int userId, String today) {
        String[] meals = {"Завтрак", "Обед", "Ужин", "Перекус"};
        TextView[] views = {tvBfCal, tvLunchCal, tvDinnerCal, tvSnackCal};

        for (int i = 0; i < meals.length; i++) {
            Cursor c = db.rawQuery("SELECT SUM(calories) FROM food_diary WHERE userId=? AND date=? AND mealType=?",
                    new String[]{String.valueOf(userId), today, meals[i]});
            double cal = 0;
            if (c.moveToFirst() && !c.isNull(0)) {
                cal = c.getDouble(0);
            }
            c.close();
            views[i].setText((int)cal + " ккал");
        }
    }

    private void loadWater(SQLiteDatabase db, int userId, String today) {

        android.content.SharedPreferences prefs = requireContext().getSharedPreferences("water_pref", 0);
        float waterMl = prefs.getFloat("water_" + today, 0);
        tvWaterProgress.setText(String.format("Выпито: %.1f / %.1f л", waterMl/1000, dailyWaterGoal));
    }

    private void addWater() {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        android.content.SharedPreferences prefs = requireContext().getSharedPreferences("water_pref", 0);
        float waterMl = prefs.getFloat("water_" + today, 0);
        waterMl += 250;
        prefs.edit().putFloat("water_" + today, waterMl).apply();

        Toast.makeText(requireContext(), "Добавлен стакан воды (250 мл)", Toast.LENGTH_SHORT).show();
        loadData();
    }

    private void showProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Данные профиля");

        View view = getLayoutInflater().inflate(R.layout.dialog_profile_input, null);
        EditText etAge = view.findViewById(R.id.etAge);
        EditText etHeight = view.findViewById(R.id.etHeight);
        EditText etWeight = view.findViewById(R.id.etWeight);
        Spinner spinnerGoal = view.findViewById(R.id.spinnerGoal);

        String[] goals = {"Похудение", "Поддержание веса", "Набор массы"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, goals);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGoal.setAdapter(adapter);

        builder.setView(view);
        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            try {
                int age = Integer.parseInt(etAge.getText().toString());
                double height = Double.parseDouble(etHeight.getText().toString());
                double weight = Double.parseDouble(etWeight.getText().toString());
                String goal = spinnerGoal.getSelectedItem().toString();

                dbHelper.updateUserProfile(session.getUserId(), age, height, weight, weight, goal);
                Toast.makeText(requireContext(), "Данные сохранены", Toast.LENGTH_SHORT).show();
                loadData();
            } catch (Exception e) {
                Toast.makeText(requireContext(), "Ошибка ввода", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }
}