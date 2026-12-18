package com.petsy.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Posts the end-of-day sales summary and schedules the next one. */
public class SummaryReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        PetDBHelper db = new PetDBHelper(context);
        int count = db.todaySalesCount();
        String text = count == 0
                ? "No sales today"
                : "Today: " + Fmt.rupees(db.todayTotal()) + " from " + count + (count == 1 ? " sale" : " sales");
        NotificationHelper.showReminder(context, 5, "Daily sales summary", text);
        ReminderScheduler.scheduleDailySummary(context);
    }
}
