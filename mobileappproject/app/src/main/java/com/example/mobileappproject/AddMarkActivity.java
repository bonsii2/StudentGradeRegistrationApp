package com.example.mobileappproject; // Refreshed package declaration

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class AddMarkActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    StudentAdapter adapter;
    ArrayList<StudentModel> studentList;
    DatabaseHelper db;
    FloatingActionButton fabAddStudent;
    androidx.appcompat.widget.SearchView searchView;
    String filterSection = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_mark);

        db = new DatabaseHelper(this);
        studentList = new ArrayList<>();
        
        filterSection = getIntent().getStringExtra("section");
        if (filterSection != null) {
            setTitle("Section " + filterSection + " Students");
        }
        
        recyclerView = findViewById(R.id.recyclerStudents);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        fabAddStudent = findViewById(R.id.fabAddStudent);
        searchView = findViewById(R.id.searchView);
        
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        
        // Authorization: Security Check
        String role = getSharedPreferences("Session", MODE_PRIVATE).getString("role", "TEACHER");
        if (!"ADMIN".equals(role)) {
            Toast.makeText(this, "Access Denied: Admins Only", Toast.LENGTH_SHORT).show();
            finish();
        }
        
        bottomNav.setSelectedItemId(R.id.nav_add);
        
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                Intent intent = new Intent(getApplicationContext(), DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_add) {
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
        
        loadStudents(""); // Load all initially
        
        fabAddStudent.setOnClickListener(v -> showAddStudentDialog());

        // Search Listener
        searchView.setOnQueryTextListener(new androidx.appcompat.widget.SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadStudents(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadStudents(newText);
                return false;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        com.google.android.material.bottomnavigation.BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        if (bottomNav.getSelectedItemId() != R.id.nav_add) {
            bottomNav.setSelectedItemId(R.id.nav_add);
        }
    }

    private void loadStudents(String query) {
        Cursor c;
        if (filterSection != null) {
            if (query.isEmpty()) {
                c = db.getStudentsBySection(filterSection);
            } else {
                c = db.getStudentsBySectionAndSearch(filterSection, query);
            }
        } else if(query.isEmpty()){
            c = db.getAllStudents();
        } else {
            c = db.getStudentsBySearch(query);
        }

        studentList.clear();
        if (c != null && c.getCount() > 0) {
            while(c.moveToNext()) {
                studentList.add(new StudentModel(
                    c.getInt(0), // id
                    c.getString(1), // name
                    c.getString(2), // roll
                    c.getString(3)  // section
                ));
            }
        }
        
        adapter = new StudentAdapter(this, studentList);
        recyclerView.setAdapter(adapter);
    }

    private void showAddStudentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Student");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_mark, null); // Reusing layout for consistency
        builder.setView(view);

        // Hide Subject and Mark fields, only show ID and Name
        EditText edtName = view.findViewById(R.id.edtEditName);
        EditText edtId = view.findViewById(R.id.edtEditStudentId);
        
        view.findViewById(R.id.tilSubject).setVisibility(View.GONE);
        view.findViewById(R.id.tilMark).setVisibility(View.GONE);
        
        // Fix hints if necessary or relying on layout hints

        builder.setPositiveButton("Add", (dialog, which) -> {
             String name = edtName.getText().toString();
             String id = edtId.getText().toString(); // This is the ID field in dialog
             
             if(name.isEmpty() || id.isEmpty()) {
                 Toast.makeText(this, "Required fields missing", Toast.LENGTH_SHORT).show();
                 return;
             }
             
             // Use current filterSection if available, else default to "General" or similar
             String sect = (filterSection != null) ? filterSection : "9"; 
             
             boolean success = db.addStudent(name, id, sect);
             if(success) {
                 Toast.makeText(this, "Student Added to Section " + sect, Toast.LENGTH_SHORT).show();
                 loadStudents("");
             } else {
                 Toast.makeText(this, "Failed", Toast.LENGTH_SHORT).show();
             }
        });
        
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
