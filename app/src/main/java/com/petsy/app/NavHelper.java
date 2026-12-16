package com.petsy.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

/** Wires up the shared bottom bar (Pets, Sales, Customers, Dashboard). */
public final class NavHelper {

    private NavHelper() {}

    public static void setup(Activity activity, int activeId) {
        int[] ids = {R.id.navPets, R.id.navSales, R.id.navCustomers, R.id.navRequests, R.id.navDashboard};
        for (int id : ids) {
            TextView tab = activity.findViewById(id);
            boolean active = id == activeId;
            tab.setTextColor(ContextCompat.getColor(activity, active ? R.color.accent : R.color.muted));
            tab.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
            tab.setOnClickListener(v -> go(activity, id, activeId));
        }
    }

    private static void go(Activity from, int target, int active) {
        if (target == active) return;

        Intent intent;
        if (target == R.id.navPets) {
            intent = new Intent(from, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        } else if (target == R.id.navSales) {
            intent = new Intent(from, SalesActivity.class);
        } else if (target == R.id.navCustomers) {
            intent = new Intent(from, CustomersActivity.class);
        } else if (target == R.id.navRequests) {
            intent = new Intent(from, RequestsActivity.class);
        } else {
            intent = new Intent(from, DashboardActivity.class);
        }
        intent.putExtra(Keys.USERNAME, Session.username);
        intent.putExtra(Keys.ROLE, Session.role);
        from.startActivity(intent);

        // The other tabs replace each other, so Back always returns to the pet list.
        if (active != R.id.navPets && target != R.id.navPets) {
            from.finish();
        }
    }
}
