package com.example.collegenews;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/**
 * LoginActivity: Handles user authentication with hardcoded credentials.
 * Includes security features like login attempt limits and temporary lockout.
 */
public class LoginActivity extends AppCompatActivity {

    // UI elements for username, password, login button and error messages
    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvErrorMessage;

    // Login security variables
    private int loginAttempts = 0;
    private static final int MAX_ATTEMPTS = 3;
    private static final long LOCKOUT_DURATION = 20000; // Lockout for 20 seconds
    private boolean isLocked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize UI components from layout
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvErrorMessage = findViewById(R.id.tv_error_message);

        // Set click listener for the login button
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Prevent login if the system is currently locked
                if (isLocked) return;
                handleLogin();
            }
        });
    }

    /**
     * Logic to process login attempt
     */
    private void handleLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Check for empty input fields
        if (username.isEmpty() || password.isEmpty()) {
            showError("Empty fields");
            return;
        }

        // Validate credentials against hardcoded values
        if (username.equals("tima688") && password.equals("Zz13121976")) {
            // Success: navigate to MainActivity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            // Failure: track attempts and handle lockout if necessary
            loginAttempts++;
            if (loginAttempts >= MAX_ATTEMPTS) {
                lockSystem();
            } else {
                showError("Incorrect username or password. Attempts left: " + (MAX_ATTEMPTS - loginAttempts));
            }
        }
    }

    /**
     * Temporarily disables login after too many failed attempts
     */
    private void lockSystem() {
        isLocked = true;
        btnLogin.setEnabled(false);
        showError("Too many login attempts. System locked for 20 seconds.");
        
        // Timer to unlock the system after the lockout duration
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

    /**
     * Helper method to display error messages to the user
     */
    private void showError(String message) {
        tvErrorMessage.setText(message);
        tvErrorMessage.setVisibility(View.VISIBLE);
    }
}
