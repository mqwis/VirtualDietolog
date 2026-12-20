package com.example.virtualdietitian.fragments;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.activities.FoodSearchActivity;
import com.example.virtualdietitian.database.DatabaseHelper;
import com.example.virtualdietitian.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DiaryFragment extends Fragment {

    private LinearLayout containerBreakfast, containerLunch, containerDinner, containerSnack;
    private TextView tvTotalCalories, tvTotalMacros;
    private DatabaseHelper dbHelper;
    private SessionManager session;
    private String currentDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_diary, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        session = new SessionManager(requireContext());
        currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        containerBreakfast = view.findViewById(R.id.containerBreakfast);
        containerLunch = view.findViewById(R.id.containerLunch);
        containerDinner = view.findViewById(R.id.containerDinner);
        containerSnack = view.findViewById(R.id.containerSnack);
        tvTotalCalories = view.findViewById(R.id.tvTotalCalories);
        tvTotalMacros = view.findViewById(R.id.tvTotalMacros);


        view.findViewById(R.id.btnAddBreakfast).setOnClickListener(v -> openSearch("Завтрак"));
        view.findViewById(R.id.btnAddLunch).setOnClickListener(v -> openSearch("Обед"));
        view.findViewById(R.id.btnAddDinner).setOnClickListener(v -> openSearch("Ужин"));
        view.findViewById(R.id.btnAddSnack).setOnClickListener(v -> openSearch("Перекус"));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDiary();
    }

    private void openSearch(String mealType) {
        Intent intent = new Intent(requireContext(), FoodSearchActivity.class);
        intent.putExtra("mealType", mealType);
        startActivity(intent);
    }

    private void loadDiary() {

        containerBreakfast.removeAllViews();
        containerLunch.removeAllViews();
        containerDinner.removeAllViews();
        containerSnack.removeAllViews();

        double totalCal = 0, totalProt = 0, totalFat = 0, totalCarb = 0;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, productName, mealType, weight, calories, proteins, fats, carbohydrates FROM food_diary WHERE userId=? AND date=?",
                new String[]{String.valueOf(session.getUserId()), currentDate});

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                String mealType = cursor.getString(2);
                double weight = cursor.getDouble(3);
                double cal = cursor.getDouble(4);
                double prot = cursor.getDouble(5);
                double fat = cursor.getDouble(6);
                double carb = cursor.getDouble(7);

                totalCal += cal;
                totalProt += prot;
                totalFat += fat;
                totalCarb += carb;


                addFoodView(id, name, mealType, weight, cal);

            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();


        tvTotalCalories.setText((int) totalCal + " ккал");
        tvTotalMacros.setText("Б: " + Math.round(totalProt) + " г | Ж: " + Math.round(totalFat) + " г | У: " + Math.round(totalCarb) + " г");
    }

    private void addFoodView(int entryId, String name, String mealType, double weight, double cal) {
        View itemView = getLayoutInflater().inflate(R.layout.item_food_entry, null);

        TextView tvName = itemView.findViewById(R.id.tvProductName);
        TextView tvWeight = itemView.findViewById(R.id.tvWeight);
        TextView tvCal = itemView.findViewById(R.id.tvCalories);
        View btnDelete = itemView.findViewById(R.id.btnDelete);

        tvName.setText(name);
        tvWeight.setText((int) weight + " г");
        tvCal.setText((int) cal + " ккал");


        btnDelete.setOnClickListener(v -> deleteEntry(entryId));

        switch (mealType) {
            case "Завтрак": containerBreakfast.addView(itemView); break;
            case "Обед": containerLunch.addView(itemView); break;
            case "Ужин": containerDinner.addView(itemView); break;
            case "Перекус": containerSnack.addView(itemView); break;
        }
    }

    private void deleteEntry(int entryId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("food_diary", "id=?", new String[]{String.valueOf(entryId)});
        db.close();
        Toast.makeText(requireContext(), "Удалено", Toast.LENGTH_SHORT).show();
        loadDiary(); // Обновляем список
    }
}