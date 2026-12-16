package com.petsy.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

/** Schedules a notification one hour before an appointment (or in a minute if it is sooner than that). */
public final class ReminderScheduler {
    private static final long HOUR = 60 * 60 * 1000L;

    private ReminderScheduler() {}

    public static void schedule(Context ctx, Appointment a) {
        long now = System.currentTimeMillis();
        if (a.scheduledAt <= now) return;
        long remindAt = a.scheduledAt - HOUR;
        if (remindAt <= now) remindAt = now + 60 * 1000L;

        Intent intent = new Intent(ctx, ReminderReceiver.class);
        intent.putExtra("id", a.id);
        intent.putExtra("title", "Appointment reminder");
        intent.putExtra("text", a.type + " on " + Fmt.date(a.scheduledAt));
        PendingIntent pi = PendingIntent.getBroadcast(ctx, (int) a.id, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, remindAt, pi);
    }

    public static void cancel(Context ctx, long appointmentId) {
        PendingIntent pi = PendingIntent.getBroadcast(ctx, (int) appointmentId,
                new Intent(ctx, ReminderReceiver.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_NO_CREATE);
        if (pi != null) {
            ctx.getSystemService(AlarmManager.class).cancel(pi);
            pi.cancel();
        }
    }
}
