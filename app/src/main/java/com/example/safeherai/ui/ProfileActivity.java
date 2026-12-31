package com.example.safeherai.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.safeherai.MainActivity;
import com.example.safeherai.R;
import com.example.safeherai.security.TokenManager;
import com.example.safeherai.ui.auth.LoginActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ProfileActivity extends AppCompatActivity {
    private TokenManager tokenManager;
    private TextInputEditText etFullName, etPhone;
    private TextView tvProfileEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tokenManager = new TokenManager(this);

        ImageButton btnBack = findViewById(R.id.btnBack);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        MaterialButton btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        btnBack.setOnClickListener(v -> {
            startActivity(new Intent(ProfileActivity.this, MainActivity.class));
            finish();
        });

        tvProfileEmail.setText(tokenManager.getEmail() != null ? tokenManager.getEmail() : "user@supabase.co");
        etFullName.setText(tokenManager.getName());

        btnUpdateProfile.setOnClickListener(v -> {
            String name = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
            String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

            if (!name.isEmpty()) {
                tokenManager.saveAuthToken(tokenManager.getToken(), tokenManager.getEmail(), name);
                Toast.makeText(this, "Profile synchronized successfully.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Please enter a valid name.", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(v -> {
            tokenManager.clear();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
