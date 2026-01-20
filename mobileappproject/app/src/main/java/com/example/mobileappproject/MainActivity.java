package com.example.mobileappproject;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    EditText edtUsername, edtPassword;
    com.google.android.material.textfield.TextInputLayout tilUsername, tilPassword;
    Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);
        tilUsername = findViewById(R.id.tilUsername);
        tilPassword = findViewById(R.id.tilPassword);
        btnLogin = findViewById(R.id.btnLogin);

        DatabaseHelper db = new DatabaseHelper(this);

        // Clear errors as user types
        edtUsername.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                tilUsername.setError(null);
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        edtPassword.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                tilPassword.setError(null);
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });

        btnLogin.setOnClickListener(v -> {

            String user = edtUsername.getText().toString().trim();
            String pass = edtPassword.getText().toString().trim();

            if(user.isEmpty()){
                tilUsername.setError("Please enter username");
                return;
            }
            if(pass.isEmpty()){
                tilPassword.setError("Please enter password");
                return;
            }

            // Database Auth
            if (!db.userExists(user)) {
                tilUsername.setError("Username not found");
                return;
            }

            String role = db.checkUser(user, pass);
            
            if(role != null) {
                // Save session/role in SharedPreferences
                getSharedPreferences("Session", MODE_PRIVATE)
                    .edit()
                    .putString("username", user)
                    .putString("role", role)
                    .apply();

                Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, DashboardActivity.class));
                finish();
            } else {
                tilPassword.setError("Incorrect password");
            }
        });

        findViewById(R.id.txtForgotPassword).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ResetPasswordActivity.class));
        });
    }
}
