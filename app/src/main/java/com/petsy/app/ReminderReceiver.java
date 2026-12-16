package com.petsy.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        long id = intent.getLongExtra("id", 0);
        String title = intent.getStringExtra("title");
        String text = intent.getStringExtra("text");
        NotificationHelper.showReminder(context, (int) (1000 + id),
                title == null ? "Appointment reminder" : title, text == null ? "" : text);
    }
}
