package com.example.collegenews;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvErrorMessage;
    private int loginAttempts = 0;
    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCKOUT_DURATION = 20000; // 20 seconds
    private boolean isLocked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvErrorMessage = findViewById(R.id.tv_error_message);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isLocked) return;
                handleLogin();
            }
        });
    }

    private void handleLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Empty fields");
            return;
        }

        // Simple hardcoded credentials for demonstration
        if (username.equals("tima688") && password.equals("Zz13121976")) {
            // Successful login
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            loginAttempts++;
            if (loginAttempts >= MAX_ATTEMPTS) {
                lockSystem();
            } else {
                showError("Incorrect username or password. Attempts left: " + (MAX_ATTEMPTS - loginAttempts));
            }
        }
    }

    private void lockSystem() {
        isLocked = true;
        btnLogin.setEnabled(false);
        showError("Too many login attempts. System locked for 20 seconds.");
        
        new android.os.Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                isLocked = false;
                loginAttempts = 0;
                btnLogin.setEnabled(true);
                tvErrorMessage.setVisibility(View.GONE);
                Toast.makeText(LoginActivity.this, "System unlocked. Try again.", Toast.LENGTH_SHORT).show();
            }
        }, LOCKOUT_DURATION);
    }

    private void showError(String message) {
        tvErrorMessage.setText(message);
        tvErrorMessage.setVisibility(View.VISIBLE);
    }
}
