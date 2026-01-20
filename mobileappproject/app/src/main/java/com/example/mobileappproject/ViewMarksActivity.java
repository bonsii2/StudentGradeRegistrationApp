package com.example.mobileappproject;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.content.Intent;

import android.database.Cursor;
import android.os.Bundle;

import java.util.ArrayList;

public class ViewMarksActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    ArrayList<MarkModel> list;
    MarksAdapter adapter;
    DatabaseHelper db;
    androidx.appcompat.widget.SearchView searchView;
    com.google.android.material.tabs.TabLayout tabLayout;
    String selectedSection = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_marks);

        recyclerView = findViewById(R.id.recyclerMarks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        searchView = findViewById(R.id.searchView);
        tabLayout = findViewById(R.id.tabLayoutSection);
        
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        
        // Authorization: Hide Add for Teachers
        String role = getSharedPreferences("Session", MODE_PRIVATE).getString("role", "TEACHER");
        if ("TEACHER".equals(role)) {
            bottomNav.getMenu().findItem(R.id.nav_add).setVisible(false);
        }
        
        bottomNav.setSelectedItemId(R.id.nav_view);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(getApplicationContext(), DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_add) {
                Intent intent = new Intent(getApplicationContext(), AddMarkActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_view) {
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

        db = new DatabaseHelper(this);

        list = new ArrayList<>();
        loadMarks("", "All"); // Load all initially

        adapter = new MarksAdapter(this, list);
        recyclerView.setAdapter(adapter);

        // Tab Listener
        tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                selectedSection = tab.getText().toString();
                loadMarks(searchView.getQuery().toString(), selectedSection);
            }

            @Override
            public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });

        // Search Listener
        searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadMarks(query, selectedSection);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadMarks(newText, selectedSection);
                return false;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        if (bottomNav.getSelectedItemId() != R.id.nav_view) {
            bottomNav.setSelectedItemId(R.id.nav_view);
        }
        // Refresh data every time the page appears
        loadMarks(searchView.getQuery().toString(), selectedSection);
    }

    private void loadMarks(String query, String section) {
        Cursor cursor;
        if (!section.equals("All")) {
            if (query.isEmpty()) {
                cursor = db.getMarksBySection(section);
            } else {
                cursor = db.getMarksBySectionAndSearch(section, query);
            }
        } else if (query.isEmpty()) {
            cursor = db.getAllMarks();
        } else {
            cursor = db.getMarksBySearch(query);
        }

        list.clear();

        if (cursor == null || cursor.getCount() == 0) {
            if (adapter != null) adapter.notifyDataSetChanged();
            return;
        }

        while (cursor.moveToNext()) {
            list.add(new MarkModel(
                    cursor.getInt(0),      // id
                    cursor.getString(1),   // student_name
                    cursor.getString(2),   // subject
                    cursor.getInt(3),      // mark
                    cursor.getString(4)    // student_id
            ));
        }
        
        if (adapter != null) adapter.notifyDataSetChanged();
    }
}
