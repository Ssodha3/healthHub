package com.example.healthhub.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthhub.R;
import com.example.healthhub.auth.AuthManager;

/**
 * RegisterActivity handles user registration and provides an interface for new users
 * to create an account with basic information.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText nameEditText, emailEditText, passwordEditText, confirmPasswordEditText;
    private EditText heightEditText, weightEditText, ageEditText;
    private Spinner genderDropdown;
    private Button registerButton;
    private ProgressBar progressBar;
    private ImageView backButton;

    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize views
        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        heightEditText = findViewById(R.id.heightEditText);
        weightEditText = findViewById(R.id.weightEditText);
        ageEditText = findViewById(R.id.ageEditText);
        genderDropdown = findViewById(R.id.genderDropdown);
        registerButton = findViewById(R.id.registerButton);
        progressBar = findViewById(R.id.progressBar);
        backButton = findViewById(R.id.backButton);

        // Initialize the authentication manager
        authManager = new AuthManager(this);

        setupUI();
        setupListeners();
    }

    /**
     * Sets up the UI components.
     */
    private void setupUI() {
        // Set up gender dropdown
        String[] genderOptions = new String[]{"Male", "Female", "Other", "Prefer not to say"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, genderOptions);
        genderDropdown.setAdapter(adapter);
    }

    /**
     * Sets up click listeners for interactive UI elements.
     */
    private void setupListeners() {
        // Back button click listener
        backButton.setOnClickListener(v -> onBackPressed());

        // Register button click listener
        registerButton.setOnClickListener(v -> attemptRegistration());
    }

    /**
     * Attempts to register a new user with the provided information.
     */
    private void attemptRegistration() {
        // Get required input values
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        // Validate required inputs
        if (TextUtils.isEmpty(name)) {
            nameEditText.setError("This field is required");
            nameEditText.requestFocus();
            return;
        }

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

        if (password.length() < 6) {
            passwordEditText.setError("Password must be at least 6 characters");
            passwordEditText.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Passwords don't match");
            confirmPasswordEditText.requestFocus();
            return;
        }

        // Show progress indicator
        showProgress(true);

        // Attempt registration
        authManager.registerUser(email, password, name, new AuthManager.AuthCallback() {
            @Override
            public void onSuccess() {
                showProgress(false);
                Toast.makeText(RegisterActivity.this, "Registration successful", Toast.LENGTH_LONG).show();
                navigateToLoginActivity();
            }

            @Override
            public void onError(String errorMessage) {
                showProgress(false);
                Toast.makeText(RegisterActivity.this, errorMessage, Toast.LENGTH_LONG).show();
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
        registerButton.setEnabled(!show);
    }

    /**
     * Navigates back to the login activity.
     */
    private void navigateToLoginActivity() {
        finish();
    }
}