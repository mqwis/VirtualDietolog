package com.example.virtualdietitian.fragments;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.database.DatabaseHelper;
import com.example.virtualdietitian.utils.SessionManager;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StatisticsFragment extends Fragment {

    private LineChart lineChartCalories, lineChartWeight;
    private DatabaseHelper dbHelper;
    private SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistics, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        session = new SessionManager(requireContext());

        lineChartCalories = view.findViewById(R.id.lineChartCalories);
        lineChartWeight = view.findViewById(R.id.lineChartWeight);

        setupChart(lineChartCalories);
        setupChart(lineChartWeight);

        loadCaloriesData();
        loadWeightData();

        return view;
    }

    private void setupChart(LineChart chart) {
        chart.getDescription().setEnabled(false);
        chart.getAxisRight().setEnabled(false);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chart.getXAxis().setGranularity(1f);
        chart.getXAxis().setDrawGridLines(false);
        chart.getAxisLeft().setDrawGridLines(true);
        chart.setTouchEnabled(true);
        chart.setDragEnabled(true);
        chart.setScaleEnabled(true);
        chart.setNoDataText("Пока нет данных для отображения");
    }

    private void loadCaloriesData() {
        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat displaySdf = new SimpleDateFormat("dd.MM", Locale.getDefault());

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        for (int i = 6; i >= 0; i--) {
            Calendar day = Calendar.getInstance();
            day.add(Calendar.DAY_OF_YEAR, -i);
            String dateStr = sdf.format(day.getTime());
            labels.add(displaySdf.format(day.getTime()));

            Cursor cursor = db.rawQuery("SELECT SUM(calories) FROM food_diary WHERE userId=? AND date=?",
                    new String[]{String.valueOf(session.getUserId()), dateStr});

            float calories = 0;
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                calories = cursor.getFloat(0);
            }
            cursor.close();
            entries.add(new Entry(6 - i, calories));
        }
        db.close();

        LineDataSet dataSet = new LineDataSet(entries, "Калории (ккал)");
        dataSet.setColor(Color.parseColor("#43A047"));
        dataSet.setCircleColor(Color.parseColor("#43A047"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setValueTextSize(10f);

        LineData lineData = new LineData(dataSet);
        lineChartCalories.setData(lineData);
        lineChartCalories.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        lineChartCalories.invalidate();
    }

    private void loadWeightData() {
        List<Entry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT weight, date FROM weight_history WHERE userId=? ORDER BY date ASC LIMIT 10",
                new String[]{String.valueOf(session.getUserId())});

        int index = 0;
        if (cursor.moveToFirst()) {
            do {
                float weight = cursor.getFloat(0);
                String date = cursor.getString(1);
                // Для подписи берем только день и месяц (например, "07.12")
                labels.add(date.length() > 5 ? date.substring(5) : date);
                entries.add(new Entry(index++, weight));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        if (entries.isEmpty()) {
            lineChartWeight.clear();
            return;
        }

        LineDataSet dataSet = new LineDataSet(entries, "Вес (кг)");
        dataSet.setColor(Color.parseColor("#F57C00"));
        dataSet.setCircleColor(Color.parseColor("#F57C00"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);

        LineData lineData = new LineData(dataSet);
        lineChartWeight.setData(lineData);
        lineChartWeight.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        lineChartWeight.invalidate();
    }
}