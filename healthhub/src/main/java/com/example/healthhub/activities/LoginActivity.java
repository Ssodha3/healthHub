package com.example.healthhub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthhub.R;
import com.example.healthhub.auth.AuthManager;

/**
 * LoginActivity handles user authentication and provides an interface for users
 * to sign in to their accounts. It also provides options to register new accounts
 * or reset forgotten passwords.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText emailEditText, passwordEditText;
    private Button loginButton;
    private TextView forgotPasswordTextView, registerPromptTextView;
    private ProgressBar progressBar;

    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize views
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        forgotPasswordTextView = findViewById(R.id.forgotPasswordTextView);
        registerPromptTextView = findViewById(R.id.registerPromptTextView);
        progressBar = findViewById(R.id.progressBar);

        // Initialize the authentication manager
        authManager = new AuthManager(this);

        // Check if user is already logged in
        if (authManager.isLoggedIn()) {
            navigateToMainActivity();
            return;
        }

        setupListeners();
    }

    /**
     * Sets up click listeners for interactive UI elements.
     */
    private void setupListeners() {
        // Login button click listener
        loginButton.setOnClickListener(v -> attemptLogin());

        // Register text click listener
        registerPromptTextView.setOnClickListener(v -> navigateToRegisterActivity());

        // Forgot password text click listener
        forgotPasswordTextView.setOnClickListener(v -> showForgotPasswordDialog());
    }

    /**
     * Attempts to log in the user with the provided credentials.
     */
    private void attemptLogin() {
        // Get input values
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        // Validate inputs
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("This field is required");
            emailEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("This field is required");
            passwordEditText.requestFocus();
            return;
        }

        // Show progress indicator
        showProgress(true);

        // Attempt login
        authManager.loginUser(email, password, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess() {
                showProgress(false);
                navigateToMainActivity();
            }

            @Override
            public void onError(String errorMessage) {
                showProgress(false);
                Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    /**
     * Shows or hides the progress spinner.
     *
     * @param show true to show the progress spinner, false to hide it
     */
    private void showProgress(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!show);
    }

    /**
     * Navigates to the registration activity.
     */
    private void navigateToRegisterActivity() {
        Intent intent = new Intent(this, RegisterActivity.class);
        startActivity(intent);
    }

    /**
     * Navigates to the main activity.
     */
    private void navigateToMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Shows the forgot password dialog.
     * This is a simple implementation - in a real app, you might want to
     * create a separate activity or fragment for password reset.
     */
    private void showForgotPasswordDialog() {
        // In a real app, you would implement password reset functionality here
        Toast.makeText(this, "Password reset functionality not implemented", Toast.LENGTH_SHORT).show();
    }
}