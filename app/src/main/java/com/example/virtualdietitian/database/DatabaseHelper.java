package com.example.virtualdietitian.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.virtualdietitian.utils.AuthManager;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "dietitian.db";
    public static final int DB_VERSION = 2; // Обновили версию с 1 на 2

    public static final String T_USERS = "users";
    public static final String T_PRODUCTS = "products";
    public static final String T_DIARY = "food_diary";
    public static final String T_MESSAGES = "messages";
    public static final String T_WEIGHT = "weight_history";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE " + T_USERS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "surname TEXT," +
                "email TEXT UNIQUE," +
                "passwordHash TEXT," +
                "passwordSalt TEXT," +
                "role TEXT," +
                "age INTEGER," +
                "height REAL," +
                "weight REAL," +
                "targetWeight REAL," +
                "goal TEXT," +
                "gender TEXT," +
                "createdAt TEXT)");

        db.execSQL("CREATE TABLE " + T_PRODUCTS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "name TEXT," +
                "calories REAL," +
                "proteins REAL," +
                "fats REAL," +
                "carbohydrates REAL," +
                "category TEXT)");

        db.execSQL("CREATE TABLE " + T_DIARY + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "userId INTEGER," +
                "productId INTEGER," +
                "productName TEXT," +
                "mealType TEXT," +
                "weight REAL," +
                "calories REAL," +
                "proteins REAL," +
                "fats REAL," +
                "carbohydrates REAL," +
                "photoPath TEXT," +
                "date TEXT)");

        db.execSQL("CREATE TABLE " + T_MESSAGES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "senderId INTEGER," +
                "receiverId INTEGER," +
                "text TEXT," +
                "imagePath TEXT," +
                "timestamp TEXT," +
                "isRead INTEGER)");

        db.execSQL("CREATE TABLE " + T_WEIGHT + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "userId INTEGER," +
                "weight REAL," +
                "date TEXT)");

        seedProducts(db);
        createDefaultAdmin(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + T_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + T_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + T_DIARY);
        db.execSQL("DROP TABLE IF EXISTS " + T_MESSAGES);
        db.execSQL("DROP TABLE IF EXISTS " + T_WEIGHT);
        onCreate(db);
    }

    private void seedProducts(SQLiteDatabase db) {
        Object[][] products = {
                {"Яблоко", 52.0, 0.3, 0.2, 13.8, "Фрукты"},
                {"Банан", 89.0, 1.1, 0.3, 22.8, "Фрукты"},
                {"Апельсин", 47.0, 0.9, 0.1, 11.8, "Фрукты"},
                {"Груша", 57.0, 0.4, 0.1, 15.2, "Фрукты"},
                {"Куриная грудка", 165.0, 31.0, 3.6, 0.0, "Мясо"},
                {"Говядина", 250.0, 26.0, 16.0, 0.0, "Мясо"},
                {"Свинина", 263.0, 27.0, 16.0, 0.0, "Мясо"},
                {"Индейка", 189.0, 29.0, 7.0, 0.0, "Мясо"},
                {"Рис", 130.0, 2.7, 0.3, 28.0, "Крупы"},
                {"Гречка", 343.0, 13.0, 3.4, 71.5, "Крупы"},
                {"Овсянка", 389.0, 16.9, 6.9, 66.3, "Крупы"},
                {"Макароны", 371.0, 13.0, 1.5, 75.0, "Крупы"},
                {"Яйца", 155.0, 13.0, 11.0, 1.1, "Яйца"},
                {"Творог", 98.0, 11.0, 4.3, 3.4, "Молочные"},
                {"Молоко", 42.0, 3.4, 1.0, 5.0, "Молочные"},
                {"Кефир", 40.0, 3.4, 1.0, 4.7, "Молочные"},
                {"Сыр твёрдый", 364.0, 25.0, 29.0, 0.0, "Молочные"},
                {"Картофель", 77.0, 2.0, 0.1, 17.0, "Овощи"},
                {"Огурцы", 15.0, 0.7, 0.1, 3.6, "Овощи"},
                {"Помидоры", 18.0, 0.9, 0.2, 3.9, "Овощи"},
                {"Морковь", 41.0, 0.9, 0.2, 9.6, "Овощи"},
                {"Капуста", 25.0, 1.3, 0.1, 5.8, "Овощи"},
                {"Лук", 40.0, 1.1, 0.1, 9.3, "Овощи"},
                {"Хлеб белый", 265.0, 9.0, 3.2, 49.0, "Хлеб"},
                {"Хлеб чёрный", 210.0, 7.0, 1.2, 43.0, "Хлеб"},
                {"Рыба лосось", 208.0, 20.0, 13.0, 0.0, "Рыба"},
                {"Рыба треска", 82.0, 18.0, 0.7, 0.0, "Рыба"},
                {"Масло сливочное", 717.0, 0.8, 81.0, 0.1, "Жиры"},
                {"Масло растительное", 884.0, 0.0, 100.0, 0.0, "Жиры"},
                {"Сахар", 387.0, 0.0, 0.0, 100.0, "Сладкое"},
                {"Шоколад", 546.0, 4.9, 31.0, 61.0, "Сладкое"},
                {"Орехи грецкие", 654.0, 15.0, 65.0, 14.0, "Орехи"},
                {"Мёд", 304.0, 0.3, 0.0, 82.0, "Сладкое"},
                {"Кофе", 2.0, 0.1, 0.0, 0.0, "Напитки"},
                {"Чай", 1.0, 0.0, 0.0, 0.2, "Напитки"}
        };
        for (Object[] p : products) {
            ContentValues cv = new ContentValues();
            cv.put("name", (String) p[0]);
            cv.put("calories", (Double) p[1]);
            cv.put("proteins", (Double) p[2]);
            cv.put("fats", (Double) p[3]);
            cv.put("carbohydrates", (Double) p[4]);
            cv.put("category", (String) p[5]);
            db.insert(T_PRODUCTS, null, cv);
        }
    }

    private void createDefaultAdmin(SQLiteDatabase db) {
        String adminEmail = "admin@dietitian.ru";
        Cursor c = db.rawQuery("SELECT id FROM " + T_USERS + " WHERE email=?", new String[]{adminEmail});
        if (c.getCount() == 0) {
            String salt = AuthManager.generateSalt();
            String hash = AuthManager.hashPassword("admin123", salt);
            ContentValues cv = new ContentValues();
            cv.put("name", "Админ");
            cv.put("surname", "Диетолог");
            cv.put("email", adminEmail);
            cv.put("passwordHash", hash);
            cv.put("passwordSalt", salt);
            cv.put("role", "admin");
            cv.put("gender", "Мужской");
            cv.put("createdAt", String.valueOf(System.currentTimeMillis()));
            db.insert(T_USERS, null, cv);
        }
        c.close();
    }

    public void updateUserProfile(int userId, int age, double height, double weight, double targetWeight, String goal) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("age", age);
        cv.put("height", height);
        cv.put("weight", weight);
        cv.put("targetWeight", targetWeight);
        cv.put("goal", goal);
        db.update("users", cv, "id=?", new String[]{String.valueOf(userId)});
        db.close();
    }
}