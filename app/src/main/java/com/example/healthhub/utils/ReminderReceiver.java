package com.example.healthhub.utils;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import androidx.core.app.NotificationCompat;

import com.example.healthhub.R;
import com.example.healthhub.activities.MainActivity;

/**
 * ReminderReceiver listens for reminder alarms sent by AlarmManager.
 * When triggered, it builds and displays a workout reminder notification and
 * reschedules the reminder for the following day.
 */
public class ReminderReceiver extends BroadcastReceiver {
    // Notification channel ID; must match the channel created in NotificationHelper.
    private static final String CHANNEL_ID = "workout_reminder_channel";
    // Unique notification ID.
    public static final int NOTIFICATION_ID = 1001;

    @Override
    public void onReceive(Context context, Intent intent) {
        // Create an Intent to open MainActivity when the notification is tapped.
        Intent mainIntent = new Intent(context, MainActivity.class);
        // Set flags to ensure a fresh task starts.
        mainIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // Create a PendingIntent from the Intent.
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context,
                0,
                mainIntent,
                PendingIntent.FLAG_IMMUTABLE
        );

        // Create a snooze intent
        Intent snoozeIntent = new Intent(context, SnoozeActionReceiver.class);
        PendingIntent snoozePendingIntent = PendingIntent.getBroadcast(
                context,
                0,
                snoozeIntent,
                PendingIntent.FLAG_IMMUTABLE
        );

        // Create notification action
        NotificationCompat.Action snoozeAction = new NotificationCompat.Action.Builder(
                R.drawable.ic_notification,
                "Snooze",
                snoozePendingIntent
        ).build();

        // Add Wearable-specific extensions
        androidx.core.app.NotificationCompat.WearableExtender wearableExtender =
                new androidx.core.app.NotificationCompat.WearableExtender()
                        .addAction(snoozeAction)
                        .setHintHideIcon(true)
                        .setContentIntentAvailableOffline(true);

        // Build the notification with a small icon, title, and message.
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification) // Replace with your notification icon.
                .setContentTitle("Workout Reminder")
                .setContentText("Time for your daily workout! Let's get moving.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent) // Set the action to be performed when clicked.
                .extend(wearableExtender)
                .setAutoCancel(true); // Automatically clear the notification when tapped.

        // Obtain the NotificationManager system service.
        NotificationManager notificationManager = (NotificationManager)
                context.getSystemService(Context.NOTIFICATION_SERVICE);
        // Issue the notification.
        notificationManager.notify(NOTIFICATION_ID, builder.build());

        // Don't reschedule if this is a snoozed notification
        boolean isSnooze = intent.getBooleanExtra("IS_SNOOZE", false);
        if (!isSnooze) {
            // Reset snooze count for new day
            NotificationHelper.resetSnoozeCount(context);

            // Retrieve the saved reminder time from SharedPreferences.
            SharedPreferences prefs = context.getSharedPreferences("workout_notifications", Context.MODE_PRIVATE);
            int hour = prefs.getInt("reminder_hour", 18); // Default to 6 PM if not set.
            int minute = prefs.getInt("reminder_minute", 0); // Default to :00 minutes if not set.

            // Reschedule the reminder for tomorrow at the same time by calling the helper method.
            NotificationHelper.scheduleReminder(context, hour, minute);
        }
    }
}