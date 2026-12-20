package com.example.virtualdietitian.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.example.virtualdietitian.MainActivity;
import androidx.appcompat.app.AppCompatActivity;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.models.User;
import com.example.virtualdietitian.utils.AuthManager;
import com.example.virtualdietitian.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvToRegister = findViewById(R.id.tvToRegister);

        btnLogin.setOnClickListener(v -> doLogin());
        tvToRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
    }

    private void doLogin() {
        String email = etEmail.getText().toString().trim();
        String pass = etPassword.getText().toString();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
            Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        User user = AuthManager.loginUser(this, email, pass);
        if (user != null) {
            SessionManager session = new SessionManager(this);
            session.saveSession(user.id, user.role, user.email);

            Toast.makeText(this, "Успешный вход", Toast.LENGTH_SHORT).show();

            if ("admin".equals(user.role)) {
                startActivity(new Intent(this, AdminActivity.class));
                finish();
            } else {
                startActivity(new Intent(this, MainActivity.class));
                finish();
            }
        } else {
            Toast.makeText(this, "Неверная почта или пароль", Toast.LENGTH_SHORT).show();
        }
    }
}