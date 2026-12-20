package com.example.virtualdietitian.fragments;

import android.app.AlertDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.database.DatabaseHelper;

public class AdminProductsFragment extends Fragment {

    private RecyclerView rvProducts;
    private Button btnAddProduct;
    private DatabaseHelper dbHelper;
    private ProductAdminAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_products, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        rvProducts = view.findViewById(R.id.rvAdminProducts);
        btnAddProduct = view.findViewById(R.id.btnAddProduct);

        rvProducts.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ProductAdminAdapter();
        rvProducts.setAdapter(adapter);

        btnAddProduct.setOnClickListener(v -> showAddProductDialog());

        return view;
    }

    private void showAddProductDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Новый продукт");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(requireContext());
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);

        EditText etName = new EditText(requireContext()); etName.setHint("Название");
        EditText etCal = new EditText(requireContext()); etCal.setHint("Ккал (на 100г)");
        EditText etProt = new EditText(requireContext()); etProt.setHint("Белки");
        EditText etFat = new EditText(requireContext()); etFat.setHint("Жиры");
        EditText etCarb = new EditText(requireContext()); etCarb.setHint("Углеводы");

        layout.addView(etName);
        layout.addView(etCal);
        layout.addView(etProt);
        layout.addView(etFat);
        layout.addView(etCarb);

        builder.setView(layout);

        builder.setPositiveButton("Добавить", (dialog, which) -> {
            try {
                String name = etName.getText().toString();
                double cal = Double.parseDouble(etCal.getText().toString());
                double prot = Double.parseDouble(etProt.getText().toString());
                double fat = Double.parseDouble(etFat.getText().toString());
                double carb = Double.parseDouble(etCarb.getText().toString());

                SQLiteDatabase db = dbHelper.getWritableDatabase();
                android.content.ContentValues cv = new android.content.ContentValues();
                cv.put("name", name);
                cv.put("calories", cal);
                cv.put("proteins", prot);
                cv.put("fats", fat);
                cv.put("carbohydrates", carb);
                cv.put("category", "Пользовательский");
                db.insert("products", null, cv);
                db.close();

                Toast.makeText(requireContext(), "Продукт добавлен", Toast.LENGTH_SHORT).show();


                adapter.refreshData();

            } catch (Exception e) {
                Toast.makeText(requireContext(), "Ошибка ввода", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private class ProductAdminAdapter extends RecyclerView.Adapter<ProductAdminAdapter.ViewHolder> {
        private Cursor cursor;

        public ProductAdminAdapter() {
            refreshData();
        }


        public void refreshData() {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            if (cursor != null) {
                cursor.close(); // Закрываем старый курсор
            }
            cursor = db.rawQuery("SELECT id, name, calories, proteins, fats, carbohydrates FROM products", null);
            notifyDataSetChanged();

        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_product, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            if (cursor.moveToPosition(position)) {
                int id = cursor.getInt(0);
                String name = cursor.getString(1);
                double cal = cursor.getDouble(2);
                double prot = cursor.getDouble(3);
                double fat = cursor.getDouble(4);
                double carb = cursor.getDouble(5);

                holder.tvName.setText(name);
                holder.tvInfo.setText(String.format("%.0f ккал | Б: %.1f | Ж: %.1f | У: %.1f", cal, prot, fat, carb));

                holder.btnDelete.setOnClickListener(v -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.delete("products", "id=?", new String[]{String.valueOf(id)});
                    db.close();
                    refreshData(); // Обновить список после удаления
                    Toast.makeText(requireContext(), "Удалено", Toast.LENGTH_SHORT).show();
                });
            }
        }

        @Override
        public int getItemCount() {
            return (cursor != null) ? cursor.getCount() : 0;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvInfo;
            ImageButton btnDelete;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvProdName);
                tvInfo = itemView.findViewById(R.id.tvProdInfo);
                btnDelete = itemView.findViewById(R.id.btnDeleteProd);
            }
        }
    }
}