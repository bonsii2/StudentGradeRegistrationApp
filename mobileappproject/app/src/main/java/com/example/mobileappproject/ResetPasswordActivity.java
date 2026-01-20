package com.example.mobileappproject;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class ResetPasswordActivity extends AppCompatActivity {

    EditText edtUsername, edtNewPass, edtConfirmPass;
    com.google.android.material.textfield.TextInputLayout tilUsername, tilNewPass, tilConfirmPass;
    Button btnReset;
    TextView txtBack;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        db = new DatabaseHelper(this);

        edtUsername = findViewById(R.id.edtResetUsername);
        edtNewPass = findViewById(R.id.edtNewPass);
        edtConfirmPass = findViewById(R.id.edtConfirmPass);
        
        tilUsername = findViewById(R.id.tilResetUsername);
        tilNewPass = findViewById(R.id.tilNewPass);
        tilConfirmPass = findViewById(R.id.tilConfirmPass);
        
        btnReset = findViewById(R.id.btnResetPass);
        txtBack = findViewById(R.id.txtBackToLogin);

        // Clear errors
        android.text.TextWatcher watcher = new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                tilUsername.setError(null);
                tilNewPass.setError(null);
                tilConfirmPass.setError(null);
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        };
        edtUsername.addTextChangedListener(watcher);
        edtNewPass.addTextChangedListener(watcher);
        edtConfirmPass.addTextChangedListener(watcher);

        btnReset.setOnClickListener(v -> {
            String user = edtUsername.getText().toString().trim();
            String newPass = edtNewPass.getText().toString().trim();
            String confirmPass = edtConfirmPass.getText().toString().trim();

            if (user.isEmpty()) {
                tilUsername.setError("Username required");
                return;
            }
            if (newPass.isEmpty()) {
                tilNewPass.setError("Required");
                return;
            }
            if (!newPass.equals(confirmPass)) {
                tilConfirmPass.setError("Passwords do not match");
                return;
            }

            if (db.userExists(user)) {
                boolean success = db.updatePassword(user, newPass);
                if (success) {
                    Toast.makeText(this, "Password Updated Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Update Failed", Toast.LENGTH_SHORT).show();
                }
            } else {
                tilUsername.setError("Username does not exist");
            }
        });

        txtBack.setOnClickListener(v -> finish());
    }
}
