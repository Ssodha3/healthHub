package com.example.healthhub.fragments;

import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.healthhub.utils.NotificationHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;


/**
 * ReminderDialogFragment displays a dialog that allows the user to set
 * a workout reminder time. The dialog shows the current reminder time if already set,
 * and provides options to change the time or disable reminders.
 * <p>
 * This implementation uses view binding to inflate a custom layout for the dialog.
 */
public class ReminderDialogFragment extends DialogFragment {

    // SharedPreferences keys for saving reminder settings.
    private static final String PREF_NAME = "workout_notifications";
    private static final String KEY_REMINDER_HOUR = "reminder_hour";
    private static final String KEY_REMINDER_MINUTE = "reminder_minute";

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Use a full-screen style (full width but we'll wrap the content height)
        setStyle(DialogFragment.STYLE_NORMAL, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        // Obtain a valid context from the fragment.
        Context context = requireContext();

        // Check if a reminder is already set.
        boolean isSet = NotificationHelper.isReminderSet(context);

        // Retrieve saved reminder hour/minute from SharedPreferences.
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int currentHour = prefs.getInt(KEY_REMINDER_HOUR, 18);
        int currentMinute = prefs.getInt(KEY_REMINDER_MINUTE, 0);

        // Inflate the custom dialog layout.
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(context);
        if (isSet) {
            builder
                    .setMessage("Set at " + formatTime(currentHour, currentMinute))
                    .setPositiveButton("Change", (dialog, which) -> showTimePicker(context, currentHour, currentMinute))
                    .setNeutralButton("Off", (dialog, which) ->
                            NotificationHelper.saveReminderPreference(context, false, 0, 0))
                    .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        } else {
            builder
                    .setMessage("Enable reminders?")
                    .setPositiveButton("Yes", (dialog, which) -> showTimePicker(context, currentHour, currentMinute))
                    .setNegativeButton("No", (dialog, which) ->
                            NotificationHelper.saveReminderPreference(context, false, 0, 0));
        }
        // Create and return the configured dialog.
        return builder.create();
    }

    /**
     * Shows a TimePickerDialog to allow the user to select a reminder time.
     * When a time is selected, the preference is saved via NotificationHelper.
     *
     * @param context       the context to use for displaying the dialog.
     * @param defaultHour   the default hour to display.
     * @param defaultMinute the default minute to display.
     */
    private void showTimePicker(Context context, int defaultHour, int defaultMinute) {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                context,
                (view, hourOfDay, minute) ->
                        NotificationHelper.saveReminderPreference(context, true, hourOfDay, minute),
                defaultHour,
                defaultMinute,
                false);
        timePickerDialog.show();
    }

    /**
     * Formats the provided time in a readable format with AM/PM.
     *
     * @param hour   the hour in 24-hour format.
     * @param minute the minute.
     * @return a formatted time string (e.g., "6:00 PM").
     */
    private String formatTime(int hour, int minute) {
        String amPm = (hour >= 12) ? "PM" : "AM";
        int displayHour = (hour > 12) ? hour - 12 : (hour == 0 ? 12 : hour);
        return String.format("%d:%02d %s", displayHour, minute, amPm);
    }
}

