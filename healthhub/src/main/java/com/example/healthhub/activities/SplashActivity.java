package com.example.healthhub.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.healthhub.R;
import com.example.healthhub.auth.AuthManager;

/**
 * SplashActivity serves as the entry point of the application.
 * It displays the app logo and name while checking if a user is logged in
 * and decides which activity to launch next.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 1500; // 1.5 seconds
    private ImageView logoImageView;
    private TextView appNameTextView, taglineTextView;
    private AuthManager authManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Initialize views
        logoImageView = findViewById(R.id.logoImageView);
        appNameTextView = findViewById(R.id.appNameTextView);
        taglineTextView = findViewById(R.id.taglineTextView);

        // Initialize the authentication manager
        authManager = new AuthManager(this);

        // Delay navigation to give time for the splash screen to be visible
        new Handler(Looper.getMainLooper()).postDelayed(this::checkAuthAndNavigate, SPLASH_DELAY);
    }

    /**
     * Checks if the user is logged in and navigates to the appropriate activity.
     */
    private void checkAuthAndNavigate() {
        if (authManager.isLoggedIn()) {
            // User is logged in, navigate to MainActivity
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
        } else {
            // User is not logged in, navigate to LoginActivity
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        }

        // Close the splash activity
        finish();
    }
}