package com.example.virtualdietitian.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.virtualdietitian.R;
import com.example.virtualdietitian.fragments.AdminChatListFragment;
import com.example.virtualdietitian.fragments.AdminProductsFragment;
import com.example.virtualdietitian.fragments.AdminUsersFragment;
import com.example.virtualdietitian.utils.SessionManager;
import com.google.android.material.tabs.TabLayout;

public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);


        ImageButton btnBack = findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            });
        }

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        Button btnLogout = findViewById(R.id.btnAdminLogout);

        tabLayout.addTab(tabLayout.newTab().setText("Пользователи"));
        tabLayout.addTab(tabLayout.newTab().setText("Продукты"));
        tabLayout.addTab(tabLayout.newTab().setText("Чаты"));

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.adminContainer, new AdminUsersFragment())
                    .commit();
        }

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Fragment fragment = null;
                switch (tab.getPosition()) {
                    case 0: fragment = new AdminUsersFragment(); break;
                    case 1: fragment = new AdminProductsFragment(); break;
                    case 2: fragment = new AdminChatListFragment(); break;
                }
                if (fragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.adminContainer, fragment)
                            .commit();
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        btnLogout.setOnClickListener(v -> {
            SessionManager session = new SessionManager(this);
            session.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }


    @Override
    public void onBackPressed() {
        super.onBackPressed();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}