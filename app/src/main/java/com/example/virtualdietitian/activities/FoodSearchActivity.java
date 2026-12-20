package com.example.virtualdietitian.activities;

import android.app.AlertDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.database.DatabaseHelper;
import com.example.virtualdietitian.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FoodSearchActivity extends AppCompatActivity {

    private EditText etSearch;
    private RecyclerView rvFoodList;
    private DatabaseHelper dbHelper;
    private SessionManager session;
    private String currentDate;
    private String mealType = "Завтрак";

    private FoodAdapter adapter;
    private List<FoodItem> allProducts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_search);

        dbHelper = new DatabaseHelper(this);
        session = new SessionManager(this);
        currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        if (getIntent().hasExtra("mealType")) {
            mealType = getIntent().getStringExtra("mealType");
        }

        etSearch = findViewById(R.id.etSearch);
        rvFoodList = findViewById(R.id.rvFoodList);
        Button btnSearch = findViewById(R.id.btnSearch);

        rvFoodList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FoodAdapter();
        rvFoodList.setAdapter(adapter);

        loadAllProducts();


        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });


        btnSearch.setOnClickListener(v -> {
            android.view.inputmethod.InputMethodManager imm = (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
        });
    }

    private void loadAllProducts() {
        allProducts.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id, name, calories, proteins, fats, carbohydrates FROM products", null);
        if (c.moveToFirst()) {
            do {
                allProducts.add(new FoodItem(
                        c.getInt(0), c.getString(1), c.getDouble(2),
                        c.getDouble(3), c.getDouble(4), c.getDouble(5)));
            } while (c.moveToNext());
        }
        c.close();
        db.close();

        adapter.setData(allProducts);
    }

    private void showWeightDialog(FoodItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Вес продукта (г): " + item.name);

        EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("Например: 150");
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        input.setPadding(padding, padding, padding, padding);

        builder.setView(input);

        builder.setPositiveButton("Добавить", (dialog, which) -> {
            try {
                double weight = Double.parseDouble(input.getText().toString());
                saveToDiary(item, weight);
            } catch (Exception e) {
                Toast.makeText(this, "Ошибка ввода", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void saveToDiary(FoodItem item, double weight) {
        double finalCal = item.calories * weight / 100;
        double finalProt = item.proteins * weight / 100;
        double finalFat = item.fats * weight / 100;
        double finalCarb = item.carbs * weight / 100;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put("userId", session.getUserId());
        cv.put("productId", item.id);
        cv.put("productName", item.name);
        cv.put("mealType", mealType);
        cv.put("weight", weight);
        cv.put("calories", finalCal);
        cv.put("proteins", finalProt);
        cv.put("fats", finalFat);
        cv.put("carbohydrates", finalCarb);
        cv.put("date", currentDate);
        // photoPath не сохраняем
        db.insert("food_diary", null, cv);
        db.close();

        Toast.makeText(this, "Добавлено!", Toast.LENGTH_SHORT).show();
        finish();
    }


    private static class FoodItem {
        int id;
        String name;
        double calories, proteins, fats, carbs;
        FoodItem(int id, String name, double calories, double proteins, double fats, double carbs) {
            this.id = id; this.name = name; this.calories = calories; this.proteins = proteins; this.fats = fats; this.carbs = carbs;
        }
    }

    private class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.ViewHolder> {
        private List<FoodItem> displayList = new ArrayList<>();

        public void setData(List<FoodItem> list) {
            displayList = new ArrayList<>(list);
            notifyDataSetChanged();
        }

        public void filter(String query) {
            displayList.clear();
            if (query.isEmpty()) {
                displayList.addAll(allProducts);
            } else {
                for (FoodItem item : allProducts) {
                    if (item.name.toLowerCase().contains(query.toLowerCase())) {
                        displayList.add(item);
                    }
                }
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food_product, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            FoodItem item = displayList.get(position);
            holder.tvName.setText(item.name);
            holder.tvInfo.setText(String.format(Locale.getDefault(), "%.0f ккал | Б: %.1f | Ж: %.1f | У: %.1f", item.calories, item.proteins, item.fats, item.carbs));
            holder.itemView.setOnClickListener(v -> showWeightDialog(item));
        }

        @Override
        public int getItemCount() {
            return displayList.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvInfo;
            ViewHolder(View view) {
                super(view);
                tvName = view.findViewById(R.id.tvFoodName);
                tvInfo = view.findViewById(R.id.tvFoodInfo);
            }
        }
    }
}