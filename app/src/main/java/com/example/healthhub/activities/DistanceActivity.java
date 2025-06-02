package com.example.healthhub.activities;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Chronometer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import androidx.wear.ambient.AmbientModeSupport;

import com.example.healthhub.R;
import com.example.healthhub.databinding.ActivityDistanceBinding;
import com.example.healthhub.databinding.StatPageDistanceBinding;
import com.example.healthhub.databinding.StatPageSpeedBinding;
import com.example.healthhub.databinding.StatPageTimeBinding;
import com.example.healthhub.databinding.StatPageVitalsBinding;
import com.example.healthhub.models.WorkoutDataModel;
import com.example.healthhub.utils.WearDataSender;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapFragment;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MapStyleOptions;
import com.google.android.gms.maps.model.PolylineOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * DistanceActivity tracks distance-based workouts, displays a map with the route,
 * and shows stats (time, distance, speed, vitals) on separate pages.
 *
 * This version uses View Binding to access layout elements and includes detailed comments
 * to explain what each section does.
 */
public class DistanceActivity extends AppCompatActivity implements OnMapReadyCallback,
        AmbientModeSupport.AmbientCallbackProvider {

    private static final String TAG = "DistanceActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private static final long LOCATION_UPDATE_INTERVAL = 5000;    // 5 seconds
    private static final long FASTEST_LOCATION_INTERVAL = 2000;     // 2 seconds

    // View binding for the activity_distance layout.
    private ActivityDistanceBinding binding;

    // Google Map used for displaying the route.
    private GoogleMap mMap;
    // The type of activity (e.g., Running, Walking) passed by intent.
    private String activityType;
    // Location client and callback.
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private LocationRequest locationRequest;
    // List to keep track of the route points.
    private final List<LatLng> routePoints = new ArrayList<>();
    // Helper object to send workout data to a paired device.
    private WearDataSender wearDataSender;

    // Pager to display workout statistics in separate pages.
    private ViewPager2 statsPager;
    private CustomStatsPagerAdapter pagerAdapter;
    // Dot indicators are defined in the activity layout.
    // (They are referenced via binding.dot1, binding.dot2, etc.)

    // UI buttons for starting, stopping, and going back.
    // (Now accessed via binding.startButton, binding.stopButton, binding.backButton)

    // Tracking data fields.
    private float totalDistance = 0;
    private Location lastLocation;
    private boolean trackingActive = false;
    // Used to store the elapsed time when tracking stops.
    private long elapsedTimeWhenStopped = 0;
    private float currentSpeed = 0;
    private int calories = 0;
    private int heartRate = 0;
    // Ambient mode controller for low-power display mode.
    private AmbientModeSupport.AmbientController ambientController;

    // Reference to the Chronometer in the Time stat page.
    // It is set when the time page is bound in the adapter.
    private Chronometer timeChronometer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Inflate the layout using View Binding.
        binding = ActivityDistanceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get the activity type from the intent (default if not provided).
        activityType = getIntent().getStringExtra("type");
        if (activityType == null) {
            activityType = "Activity";
        }
        // Set the title for the workout.
        binding.activityTitle.setText(activityType);

        // Set up UI button listeners.
        binding.startButton.setOnClickListener(v -> {
            if (checkLocationPermission()) {
                startTracking();
                updateButtonVisibility(true);
            }
        });
        binding.stopButton.setOnClickListener(v -> {
            stopTracking();
            updateButtonVisibility(false);
            saveWorkoutLocally();
        });
        binding.backButton.setOnClickListener(v -> finish());

        // Initialize the ViewPager that shows the stats pages.
        statsPager = binding.statsPager;
        setupPager();

        // Attach Ambient Mode support for Wear OS low power mode.
        ambientController = AmbientModeSupport.attach(this);

        // Initialize the fused location client to get location updates.
        fusedLocationClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(this);
        // Initialize the data sender for communicating with the companion device.
        wearDataSender = new WearDataSender(this);

        // Create a location request with specified intervals.
        locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, LOCATION_UPDATE_INTERVAL)
                .setWaitForAccurateLocation(false)
                .setMinUpdateIntervalMillis(FASTEST_LOCATION_INTERVAL)
                .setMaxUpdateDelayMillis(LOCATION_UPDATE_INTERVAL)
                .build();

        // Define a location callback that handles new location updates.
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for (Location location : locationResult.getLocations()) {
                    onNewLocation(location);
                }
            }
        };

        // Initialize the Google Map by obtaining a reference from the MapFragment.
        MapFragment mapFragment = (MapFragment) getFragmentManager().findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Set the initial button states.
        updateButtonVisibility(false);
    }

    /**
     * Sets up the statistics ViewPager and the dot indicators.
     */
    private void setupPager() {
        // Create and set the custom adapter for the stats pages.
        pagerAdapter = new CustomStatsPagerAdapter();
        statsPager.setAdapter(pagerAdapter);

        // The dot indicators are assumed to be defined in the activity layout.
        // Here we do not assign them to fields since we can access them via binding.
        // Register a callback to update the dots when page changes.
        statsPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDotIndicators(position);
            }
        });
    }

    /**
     * Updates the dot indicators based on the selected page.
     */
    private void updateDotIndicators(int selectedPosition) {
        // Update each dot’s background using the drawable resources.
        binding.dot1.setBackground(getDrawable(
                selectedPosition == 0 ? R.drawable.dot_selected : R.drawable.dot_unselected));
        binding.dot2.setBackground(getDrawable(
                selectedPosition == 1 ? R.drawable.dot_selected : R.drawable.dot_unselected));
        binding.dot3.setBackground(getDrawable(
                selectedPosition == 2 ? R.drawable.dot_selected : R.drawable.dot_unselected));
        binding.dot4.setBackground(getDrawable(
                selectedPosition == 3 ? R.drawable.dot_selected : R.drawable.dot_unselected));
    }

    /**
     * Toggles the visibility of the start and stop buttons.
     *
     * @param isTracking true when tracking is active; false otherwise.
     */
    private void updateButtonVisibility(boolean isTracking) {
        binding.startButton.setVisibility(isTracking ? View.GONE : View.VISIBLE);
        binding.stopButton.setVisibility(isTracking ? View.VISIBLE : View.GONE);
    }

    /**
     * Checks if ACCESS_FINE_LOCATION permission has been granted.
     *
     * @return true if permission is granted; otherwise false.
     */
    private boolean checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return false;
        }
        return true;
    }

    /**
     * Called when the map is ready to be used.
     *
     * @param googleMap the GoogleMap object.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        // Apply a dark map style (assumes you have a raw resource file map_dark_style.json).
        try {
            boolean success = mMap.setMapStyle(
                    MapStyleOptions.loadRawResourceStyle(this, R.raw.map_dark_style));
            if (!success) {
                Log.e(TAG, "Map style parsing failed");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting map style", e);
        }
        // Customize the map UI for Wear OS.
        mMap.getUiSettings().setZoomControlsEnabled(false);
        mMap.getUiSettings().setCompassEnabled(false);
        mMap.getUiSettings().setRotateGesturesEnabled(true);
        mMap.getUiSettings().setTiltGesturesEnabled(false);
    }

    /**
     * Handles the result from permission requests.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            // If location permission is granted, enable the “My Location” layer on the map.
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED && mMap != null) {
                    mMap.setMyLocationEnabled(true);
                }
            }
        }
    }

    /**
     * Starts the tracking session by resetting data, starting the chronometer,
     * and beginning location updates.
     */
    private void startTracking() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        // Reset tracking data.
        totalDistance = 0;
        routePoints.clear();
        lastLocation = null;
        currentSpeed = 0;
        calories = 0;

        // Reset and start the chronometer (if the time page has been bound).
        if (timeChronometer != null) {
            timeChronometer.setBase(SystemClock.elapsedRealtime());
            timeChronometer.start();
        }

        // Update stats pages by notifying the adapter.
        updateStatsDisplay();

        // Request location updates.
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
        trackingActive = true;
    }

    /**
     * Stops tracking by halting location updates and stopping the chronometer.
     */
    private void stopTracking() {
        if (trackingActive) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
            if (timeChronometer != null) {
                timeChronometer.stop();
                // Save the elapsed time so that it may be resumed.
                elapsedTimeWhenStopped = SystemClock.elapsedRealtime() - timeChronometer.getBase();
            }
            trackingActive = false;
        }
    }

    /**
     * Called on new location updates.
     *
     * @param location the new location.
     */
    private void onNewLocation(Location location) {
        if (location != null) {
            LatLng currentPoint = new LatLng(location.getLatitude(), location.getLongitude());
            // Add the new point to the route list.
            routePoints.add(currentPoint);

            // If there is a previous location, update distance, speed, calories, and simulate heart rate.
            if (lastLocation != null) {
                float distance = location.distanceTo(lastLocation);
                totalDistance += distance;
                // Update speed in km/h if available.
                currentSpeed = location.hasSpeed() ? location.getSpeed() * 3.6f : 0;
                updateCalories(distance);
                simulateHeartRate();

                // Draw a polyline between the previous point and the current point on the map.
                if (routePoints.size() >= 2) {
                    LatLng previousPoint = routePoints.get(routePoints.size() - 2);
                    mMap.addPolyline(new PolylineOptions()
                            .add(previousPoint, currentPoint)
                            .width(5)
                            .color(Color.BLUE));
                }
            }
            // Update all stats pages.
            updateStatsDisplay();
            // Move the camera to follow the user.
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(currentPoint, 17));
            // Store the current location.
            lastLocation = location;
        }
    }

    /**
     * Updates the calories burned based on the distance traveled.
     *
     * @param distanceMeters distance traveled in meters.
     */
    private void updateCalories(float distanceMeters) {
        // Calculate calories using a per-kilometer constant based on activity type.
        float caloriesPerKm = getCaloriesPerKmForActivity();
        float incrementalCalories = distanceMeters * caloriesPerKm / 1000;
        calories += incrementalCalories;
    }

    /**
     * Returns the approximate calories burned per kilometer for the given activity.
     */
    private float getCaloriesPerKmForActivity() {
        // Approximate values for a 70 kg person.
        switch (activityType.toLowerCase(Locale.ROOT)) {
            case "running":
                return 70.0f;
            case "walking":
                return 45.0f;
            case "cycling":
                return 33.0f;
            case "hiking":
                return 60.0f;
            default:
                return 50.0f;
        }
    }

    /**
     * Notifies the adapter to update the stats views.
     */
    private void updateStatsDisplay() {
        // In this example we simply notify the adapter so that the new values (distance, speed,
        // heart rate, calories) are re-bound in the individual stat pages.
        if (pagerAdapter != null) {
            pagerAdapter.notifyDataSetChanged();
        }
    }

    /**
     * Simulates a heart rate value based on speed and activity type.
     */
    private void simulateHeartRate() {
        int baseHeartRate = 70;
        int maxAdditional = 110;
        float activityFactor;
        switch (activityType.toLowerCase(Locale.ROOT)) {
            case "running":
                activityFactor = 1.0f;
                break;
            case "cycling":
                activityFactor = 0.8f;
                break;
            case "walking":
                activityFactor = 0.6f;
                break;
            default:
                activityFactor = 0.7f;
        }
        float speedFactor = Math.min(currentSpeed / 20f, 1f);
        heartRate = baseHeartRate + (int) (maxAdditional * speedFactor * activityFactor);
    }

    /**
     * Saves the workout summary locally and sends the workout data to the companion device.
     */
    private void saveWorkoutLocally() {
        try {
            long startTime = SystemClock.elapsedRealtime() - elapsedTimeWhenStopped;
            long endTime = System.currentTimeMillis();

            // Format a summary string of the workout.
            String workoutSummary = String.format(Locale.getDefault(),
                    "Activity: %s\nDistance: %.2f km\nDuration: %s\nCalories: %d kcal",
                    activityType,
                    totalDistance / 1000,
                    formatElapsedTime(elapsedTimeWhenStopped),
                    Math.round(calories));

            // Save the summary locally using SharedPreferences.
            SharedPreferences prefs = getSharedPreferences("WorkoutHistory", MODE_PRIVATE);
            String key = "workout_" + System.currentTimeMillis();
            prefs.edit().putString(key, workoutSummary).apply();

            // Create a workout data model.
            WorkoutDataModel workoutData = new WorkoutDataModel(
                    activityType,                                 // activityType
                    System.currentTimeMillis() - elapsedTimeWhenStopped, // startTime
                    System.currentTimeMillis(),                   // endTime
                    0,                                            // squatCount (not applicable)
                    calories,                                     // calories
                    totalDistance,                                // totalDistance (meters)
                    currentSpeed,                                 // speed in km/h
                    heartRate,                                    // heartRate
                    0,                                            // sets (not applicable)
                    0,                                            // repsPerSet (not applicable)
                    0                                             // totalReps (not applicable)
            );
            // Send workout data to the companion device.
            wearDataSender.sendWorkoutData(workoutData);
            Log.d(TAG, "Sending workout data to companion device");
            Log.i(TAG, "Workout saved locally: " + workoutSummary);
        } catch (Exception e) {
            Log.e(TAG, "Failed to save workout", e);
        }
    }

    /**
     * Formats elapsed time (in milliseconds) into HH:MM:SS.
     */
    private String formatElapsedTime(long elapsedMillis) {
        long seconds = (elapsedMillis / 1000) % 60;
        long minutes = (elapsedMillis / (1000 * 60)) % 60;
        long hours = (elapsedMillis / (1000 * 60 * 60));
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Resume location updates and chronometer (if tracking is active).
        if (trackingActive) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
            }
            if (timeChronometer != null) {
                timeChronometer.setBase(SystemClock.elapsedRealtime() - elapsedTimeWhenStopped);
                timeChronometer.start();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Stop location updates and chronometer if tracking is active.
        if (trackingActive) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
            if (timeChronometer != null) {
                timeChronometer.stop();
                elapsedTimeWhenStopped = SystemClock.elapsedRealtime() - timeChronometer.getBase();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTracking();
    }

    // Ambient mode callback provider implementation.
    @Override
    public AmbientModeSupport.AmbientCallback getAmbientCallback() {
        return new MyAmbientCallback();
    }

    /**
     * Custom ambient callback handling entering and exiting ambient mode.
     */
    private class MyAmbientCallback extends AmbientModeSupport.AmbientCallback {
        @Override
        public void onEnterAmbient(Bundle ambientDetails) {
            // Stop the chronometer and disable map gestures in ambient mode.
            if (timeChronometer != null) {
                timeChronometer.stop();
                elapsedTimeWhenStopped = SystemClock.elapsedRealtime() - timeChronometer.getBase();
            }
            if (mMap != null) {
                mMap.getUiSettings().setAllGesturesEnabled(false);
            }
        }

        @Override
        public void onExitAmbient() {
            // Restart the chronometer and re-enable certain map gestures.
            if (trackingActive && timeChronometer != null) {
                timeChronometer.setBase(SystemClock.elapsedRealtime() - elapsedTimeWhenStopped);
                timeChronometer.start();
            }
            if (mMap != null) {
                mMap.getUiSettings().setRotateGesturesEnabled(true);
            }
        }

        @Override
        public void onUpdateAmbient() {
            // Update the UI while in ambient mode, if necessary.
        }
    }

    /**
     * Custom adapter for the stats pages that inflates the proper layout and binds data.
     * There are four pages: Time, Distance, Speed, and Vitals.
     */
    private class CustomStatsPagerAdapter extends RecyclerView.Adapter<CustomStatsPagerAdapter.StatViewHolder> {
        // Define constants for the page types.
        private static final int PAGE_TIME = 0;
        private static final int PAGE_DISTANCE = 1;
        private static final int PAGE_SPEED = 2;
        private static final int PAGE_VITALS = 3;

        @NonNull
        @Override
        public StatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LayoutInflater inflater = LayoutInflater.from(parent.getContext());
            // Inflate different layouts for each page type using View Binding.
            switch (viewType) {
                case PAGE_DISTANCE: {
                    StatPageDistanceBinding bindingDistance = StatPageDistanceBinding.inflate(inflater, parent, false);
                    return new DistanceViewHolder(bindingDistance);
                }
                case PAGE_SPEED: {
                    StatPageSpeedBinding bindingSpeed = StatPageSpeedBinding.inflate(inflater, parent, false);
                    return new SpeedViewHolder(bindingSpeed);
                }
                case PAGE_VITALS: {
                    StatPageVitalsBinding bindingVitals = StatPageVitalsBinding.inflate(inflater, parent, false);
                    return new VitalsViewHolder(bindingVitals);
                }
                case PAGE_TIME:
                default: {
                    StatPageTimeBinding bindingTime = StatPageTimeBinding.inflate(inflater, parent, false);
                    return new TimeViewHolder(bindingTime);
                }
            }
        }

        @Override
        public void onBindViewHolder(@NonNull StatViewHolder holder, int position) {
            holder.bind();
        }

        @Override
        public int getItemCount() {
            return 4; // Four stat pages.
        }

        @Override
        public int getItemViewType(int position) {
            return position;
        }

        /**
         * Base ViewHolder for a stat page.
         */
        abstract class StatViewHolder extends RecyclerView.ViewHolder {
            public StatViewHolder(@NonNull View itemView) {
                super(itemView);
            }
            abstract void bind();
        }

        /**
         * ViewHolder for the Time stat page.
         */
        class TimeViewHolder extends StatViewHolder {
            private final StatPageTimeBinding bindingTime;

            public TimeViewHolder(@NonNull StatPageTimeBinding binding) {
                super(binding.getRoot());
                this.bindingTime = binding;
                // Store the reference to the chronometer so the activity can control it.
                timeChronometer = bindingTime.chronometer;
            }

            @Override
            void bind() {
                // The chronometer is controlled by the activity so no additional binding is needed.
            }
        }

        /**
         * ViewHolder for the Distance stat page.
         */
        class DistanceViewHolder extends StatViewHolder {
            private final StatPageDistanceBinding bindingDistance;

            public DistanceViewHolder(@NonNull StatPageDistanceBinding binding) {
                super(binding.getRoot());
                this.bindingDistance = binding;
            }

            @Override
            void bind() {
                // Bind the distance (in kilometers) to the text view.
                bindingDistance.distanceText.setText(String.format(Locale.getDefault(), "%.2f km", totalDistance / 1000));
            }
        }

        /**
         * ViewHolder for the Speed stat page.
         */
        class SpeedViewHolder extends StatViewHolder {
            private final StatPageSpeedBinding bindingSpeed;

            public SpeedViewHolder(@NonNull StatPageSpeedBinding binding) {
                super(binding.getRoot());
                this.bindingSpeed = binding;
            }

            @Override
            void bind() {
                // Bind the current speed (in km/h) to the text view.
                bindingSpeed.speedText.setText(String.format(Locale.getDefault(), "%.1f km/h", currentSpeed));
            }
        }

        /**
         * ViewHolder for the Vitals stat page.
         */
        class VitalsViewHolder extends StatViewHolder {
            private final StatPageVitalsBinding bindingVitals;

            public VitalsViewHolder(@NonNull StatPageVitalsBinding binding) {
                super(binding.getRoot());
                this.bindingVitals = binding;
            }

            @Override
            void bind() {
                // Bind the heart rate and calories values.
                bindingVitals.heartRateText.setText(heartRate + " bpm");
                bindingVitals.caloriesText.setText(Math.round(calories) + " kcal");
            }
        }
    }
}
