package com.petsy.app;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.Map;

/** Posts the shop alerts: low stock per category and pets that still need vaccination. */
public final class NotificationHelper {

    private static final String CHANNEL_ID = "petsy_alerts";
    private static final int LOW_STOCK_LIMIT = 2;
    private static final int ID_LOW_STOCK = 1;
    private static final int ID_VACCINATION = 2;
    private static final int ID_SUPPLIES = 3;
    private static final int ID_HEALTH = 4;

    private NotificationHelper() {}

    @SuppressLint("MissingPermission")
    public static void checkAndNotify(Context ctx, PetDBHelper db) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        createChannel(ctx);
        NotificationManagerCompat nm = NotificationManagerCompat.from(ctx);

        StringBuilder low = new StringBuilder();
        for (Map.Entry<String, Integer> e : db.getCategoryStock().entrySet()) {
            if (e.getValue() <= LOW_STOCK_LIMIT) {
                if (low.length() > 0) low.append(", ");
                low.append(e.getKey()).append(" (").append(e.getValue()).append(" left)");
            }
        }
        if (low.length() > 0) {
            nm.notify(ID_LOW_STOCK, build(ctx, "Low stock", low.toString()));
        } else {
            nm.cancel(ID_LOW_STOCK);
        }

        int unvaccinated = db.unvaccinatedAvailable();
        if (unvaccinated > 0) {
            String text = unvaccinated + (unvaccinated == 1
                    ? " pet in stock is not vaccinated yet"
                    : " pets in stock are not vaccinated yet");
            nm.notify(ID_VACCINATION, build(ctx, "Vaccination due", text));
        } else {
            nm.cancel(ID_VACCINATION);
        }

        StringBuilder supplies = new StringBuilder();
        for (Product p : db.getLowStockProducts()) {
            if (supplies.length() > 0) supplies.append(", ");
            supplies.append(p.name).append(" (").append(p.quantity).append(" left)");
        }
        if (supplies.length() > 0) {
            nm.notify(ID_SUPPLIES, build(ctx, "Supplies running low", supplies.toString()));
        } else {
            nm.cancel(ID_SUPPLIES);
        }

        int due = db.countHealthDue(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000);
        if (due > 0) {
            nm.notify(ID_HEALTH, build(ctx, "Health follow-ups due",
                    due + (due == 1 ? " pet has" : " pets have") + " a vaccination or check-up due within a week"));
        } else {
            nm.cancel(ID_HEALTH);
        }
    }

    /** Appointment reminder; also used by ReminderReceiver. */
    @SuppressLint("MissingPermission")
    public static void showReminder(Context ctx, int id, String title, String text) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx,
                Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        createChannel(ctx);
        NotificationManagerCompat.from(ctx).notify(id, build(ctx, title, text));
    }

    private static Notification build(Context ctx, String title, String text) {
        Intent open = new Intent(ctx, MainActivity.class);
        open.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        return new NotificationCompat.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_paw)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
    }

    private static void createChannel(Context ctx) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Shop alerts", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Low stock and vaccination reminders");
            ctx.getSystemService(NotificationManager.class).createNotificationChannel(channel);
        }
    }
}
