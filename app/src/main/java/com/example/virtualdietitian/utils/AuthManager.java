package com.example.virtualdietitian.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.virtualdietitian.database.DatabaseHelper;
import com.example.virtualdietitian.models.User;

import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class AuthManager {

    private static final int ITERATIONS = 10000;
    private static final int KEY_LENGTH = 256;


    public static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }


    public static String hashPassword(String password, String salt) {
        try {
            byte[] saltBytes = Base64.getDecoder().decode(salt);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            return "";
        }
    }


    public static boolean registerUser(Context ctx, String name, String surname,
                                       String email, String password, String gender) {
        DatabaseHelper helper = new DatabaseHelper(ctx);
        SQLiteDatabase db = helper.getWritableDatabase();


        Cursor c = db.rawQuery("SELECT id FROM users WHERE email=?", new String[]{email});
        boolean exists = c.getCount() > 0;
        c.close();
        if (exists) {
            db.close();
            return false;
        }

        String salt = generateSalt();
        String hash = hashPassword(password, salt);

        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("surname", surname);
        cv.put("email", email);
        cv.put("passwordHash", hash);
        cv.put("passwordSalt", salt);
        cv.put("role", "user");
        cv.put("gender", gender); // Сохраняем пол!
        cv.put("createdAt", String.valueOf(System.currentTimeMillis()));

        long id = db.insert("users", null, cv);
        db.close();
        return id > 0;
    }


    public static User loginUser(Context ctx, String email, String password) {
        DatabaseHelper helper = new DatabaseHelper(ctx);
        SQLiteDatabase db = helper.getReadableDatabase();

        Cursor c = db.rawQuery(
                "SELECT id, name, surname, role, passwordHash, passwordSalt, age, height, weight, targetWeight, goal " +
                        "FROM users WHERE email=?", new String[]{email});

        if (c.getCount() == 0) {
            c.close();
            db.close();
            return null;
        }

        c.moveToFirst();
        String storedHash = c.getString(c.getColumnIndexOrThrow("passwordHash"));
        String salt = c.getString(c.getColumnIndexOrThrow("passwordSalt"));
        String inputHash = hashPassword(password, salt);

        if (!storedHash.equals(inputHash)) {
            c.close();
            db.close();
            return null;
        }

        User u = new User();
        u.id = c.getInt(c.getColumnIndexOrThrow("id"));
        u.name = c.getString(c.getColumnIndexOrThrow("name"));
        u.surname = c.getString(c.getColumnIndexOrThrow("surname"));
        u.role = c.getString(c.getColumnIndexOrThrow("role"));
        u.email = email;
        u.age = c.getInt(c.getColumnIndexOrThrow("age"));
        u.height = c.getDouble(c.getColumnIndexOrThrow("height"));
        u.weight = c.getDouble(c.getColumnIndexOrThrow("weight"));
        u.targetWeight = c.getDouble(c.getColumnIndexOrThrow("targetWeight"));
        u.goal = c.getString(c.getColumnIndexOrThrow("goal"));

        c.close();
        db.close();
        return u;
    }
}