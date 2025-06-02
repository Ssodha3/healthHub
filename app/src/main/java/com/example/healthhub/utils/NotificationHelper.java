package com.example.healthhub.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.Toast;

import java.util.Calendar;

/**
 * NotificationHelper is a utility class that provides methods to manage workout reminder notifications.
 * It allows the app to save user reminder preferences, schedule exact alarms for reminders,
 * cancel reminders, and create a notification channel for workout reminders.
 */
public class NotificationHelper {
    // SharedPreferences filename for storing reminder preferences.
    private static final String PREF_NAME = "workout_notifications";
    // Keys used to store reminder settings.
    private static final String KEY_REMINDER_SET = "reminder_set";
    private static final String KEY_REMINDER_HOUR = "reminder_hour";
    private static final String KEY_REMINDER_MINUTE = "reminder_minute";
    // Channel ID used for notifications.
    private static final String CHANNEL_ID = "workout_reminder_channel";
    // IDs for notification and alarm requests.
    private static final int NOTIFICATION_ID = 1001;
    private static final int ALARM_REQUEST_CODE = 2001;

    // Snooze functionality
    private static final String KEY_SNOOZE_COUNT = "snooze_count";
    private static final String KEY_SNOOZE_INTERVAL = "snooze_interval";
    private static final int DEFAULT_SNOOZE_INTERVAL = 10; // minutes
    private static final int MAX_SNOOZE_COUNT = 3;

    /**
     * Checks whether a reminder is currently set.
     *
     * @param context the application context used to access SharedPreferences.
     * @return true if a reminder is enabled, false otherwise.
     */
    public static boolean isReminderSet(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_REMINDER_SET, false);
    }

    /**
     * Saves the reminder preference in SharedPreferences and schedules (or cancels) the alarm.
     * If reminders are enabled, this saves the reminder time (hour and minute) and calls scheduleReminder.
     * Otherwise, it cancels any existing reminder.
     *
     * @param context the application context.
     * @param isEnabled true to enable reminders; false to disable.
     * @param hour the hour (24-hour format) for the reminder.
     * @param minute the minute for the reminder.
     */
    public static void saveReminderPreference(Context context, boolean isEnabled, int hour, int minute) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean(KEY_REMINDER_SET, isEnabled);

        if (isEnabled) {
            // Save the reminder time.
            editor.putInt(KEY_REMINDER_HOUR, hour);
            editor.putInt(KEY_REMINDER_MINUTE, minute);
            // Schedule the reminder alarm at the specified time.
            scheduleReminder(context, hour, minute);
        } else {
            // If reminders are disabled, cancel any existing alarm.
            cancelReminder(context);
        }

        editor.apply();
    }

    /**
     * Schedules an exact reminder alarm using AlarmManager.
     * If the specified reminder time for today has already passed, the alarm will be set for tomorrow.
     *
     * @param context the application context.
     * @param hour the hour (24-hour format) at which the alarm should trigger.
     * @param minute the minute at which the alarm should trigger.
     */
    public static void scheduleReminder(Context context, int hour, int minute) {
        // Get the system's AlarmManager.
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        // Create an intent to trigger the ReminderReceiver broadcast.
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Set up the calendar to the specified reminder time.
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // If this time has already passed today, add one day to schedule for tomorrow.
        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        // Schedule an exact alarm that fires even if the device is idle.
        try {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
        } catch (SecurityException e) {
            // Handle potential SecurityExceptions (e.g., missing alarm permission)
            e.printStackTrace();
            Toast.makeText(context, "Permission denied for setting alarm", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Cancels any scheduled reminder alarms.
     *
     * @param context the application context.
     */
    public static void cancelReminder(Context context) {
        // Get the AlarmManager service.
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        // Create an intent matching the one used when scheduling the alarm.
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        // Cancel the alarm using the PendingIntent.
        alarmManager.cancel(pendingIntent);
    }

    /**
     * Creates a notification channel for workout reminders.
     * Notification channels are required for displaying notifications on Android O (API level 26) and above.
     *
     * @param context the application context.
     */
    public static void createNotificationChannel(Context context) {
        // Only create the channel if the OS version is Oreo (API 26) or higher.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Workout Reminders";
            String description = "Daily workout reminder notifications";
            int importance = NotificationManager.IMPORTANCE_HIGH;

            // Create the NotificationChannel with the provided properties.
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            // Get NotificationManager and create the channel.
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    /**
     * Schedules a snoozed reminder alarm after the specified number of minutes.
     * Increments the snooze count and checks if max snoozes have been reached.
     *
     * @param context the application context.
     * @param snoozeMinutes the number of minutes to snooze.
     */
    public static void snoozeReminder(Context context, int snoozeMinutes) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int currentSnoozeCount = prefs.getInt(KEY_SNOOZE_COUNT, 0);

        if (currentSnoozeCount >= MAX_SNOOZE_COUNT) {
            // Max snoozes reached, don't reschedule
            Toast.makeText(context, "Maximum snooze limit reached", Toast.LENGTH_SHORT).show();
            return;
        }

        // Increment snooze count
        prefs.edit().putInt(KEY_SNOOZE_COUNT, currentSnoozeCount + 1).apply();

        // Get current time and add snooze minutes
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, snoozeMinutes);

        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        // Schedule the alarm
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.putExtra("IS_SNOOZE", true);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        try {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
            Toast.makeText(context, "Reminder snoozed for " + snoozeMinutes + " minutes", Toast.LENGTH_SHORT).show();
        } catch (SecurityException e) {
            e.printStackTrace();
            Toast.makeText(context, "Permission denied for setting alarm", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Saves the snooze interval preference.
     *
     * @param context the application context.
     * @param minutes the number of minutes to snooze.
     */
    public static void saveSnoozeInterval(Context context, int minutes) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_SNOOZE_INTERVAL, minutes).apply();
    }

    /**
     * Gets the current snooze interval preference.
     *
     * @param context the application context.
     * @return the snooze interval in minutes.
     */
    public static int getSnoozeInterval(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_SNOOZE_INTERVAL, DEFAULT_SNOOZE_INTERVAL);
    }

    /**
     * Resets the snooze count to zero.
     * This should be called when a new day starts.
     *
     * @param context the application context.
     */
    public static void resetSnoozeCount(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putInt(KEY_SNOOZE_COUNT, 0).apply();
    }

    public static void triggerTestReminder(Context context) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        context.sendBroadcast(intent);
    }
}