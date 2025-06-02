package com.example.healthhub.utils;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * SnoozeActionReceiver handles the snooze action from workout reminders.
 * It cancels the current notification and schedules a new reminder after the snooze interval.
 */
public class SnoozeActionReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        // Clear the notification
        NotificationManager notificationManager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        notificationManager.cancel(ReminderReceiver.NOTIFICATION_ID);

        // Get snooze interval from preferences
        int snoozeInterval = NotificationHelper.getSnoozeInterval(context);

        // Schedule a snoozed reminder
        NotificationHelper.snoozeReminder(context, snoozeInterval);
    }
}