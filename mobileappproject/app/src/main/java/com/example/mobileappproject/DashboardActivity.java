package com.example.mobileappproject;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class DashboardActivity extends AppCompatActivity {

    com.google.android.material.card.MaterialCardView card9, card10, card11, card12;
    Button btnView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        card9 = findViewById(R.id.cardSection9);
        card10 = findViewById(R.id.cardSection10);
        card11 = findViewById(R.id.cardSection11);
        card12 = findViewById(R.id.cardSection12);
        btnView = findViewById(R.id.btnView);
        
        // Authorization: Check Role
        android.content.SharedPreferences sp = getSharedPreferences("Session", MODE_PRIVATE);
        String role = sp.getString("role", "TEACHER");
        
        boolean isAdmin = "ADMIN".equals(role);
        
        if (!isAdmin) {
             card9.setAlpha(0.5f);
             card10.setAlpha(0.5f);
             card11.setAlpha(0.5f);
             card12.setAlpha(0.5f);
             card9.setEnabled(false);
             card10.setEnabled(false);
             card11.setEnabled(false);
             card12.setEnabled(false);
        }
        
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        
        if (!isAdmin) {
            bottomNav.getMenu().findItem(R.id.nav_add).setVisible(false);
        }
        
        bottomNav.setSelectedItemId(R.id.nav_home);
        
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_add) {
                Intent intent = new Intent(getApplicationContext(), AddMarkActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_view) {
                Intent intent = new Intent(getApplicationContext(), ViewMarksActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_logout) {
                getSharedPreferences("Session", MODE_PRIVATE).edit().clear().apply();
                Intent intent = new Intent(getApplicationContext(), LandingActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                return true;
            }
            return false;
        });

        card9.setOnClickListener(v -> openAddMarkForSection("9"));
        card10.setOnClickListener(v -> openAddMarkForSection("10"));
        card11.setOnClickListener(v -> openAddMarkForSection("11"));
        card12.setOnClickListener(v -> openAddMarkForSection("12"));

        btnView.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ViewMarksActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            startActivity(intent);
        });
    }

    private void openAddMarkForSection(String section) {
        Intent intent = new Intent(DashboardActivity.this, AddMarkActivity.class);
        intent.putExtra("section", section);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        if (bottomNav.getSelectedItemId() != R.id.nav_home) {
            bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }
}
