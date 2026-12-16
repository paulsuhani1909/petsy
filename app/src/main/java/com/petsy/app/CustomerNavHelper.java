package com.petsy.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

/** Bottom bar for customers: Browse, Wishlist, Bookings, Account. */
public final class CustomerNavHelper {

    private CustomerNavHelper() {}

    public static void setup(Activity activity, int activeId) {
        int[] ids = {R.id.cnavBrowse, R.id.cnavWishlist, R.id.cnavBookings, R.id.cnavAccount};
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
        if (target == R.id.cnavBrowse) {
            intent = new Intent(from, CustomerHomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        } else if (target == R.id.cnavWishlist) {
            intent = new Intent(from, WishlistActivity.class);
        } else if (target == R.id.cnavBookings) {
            intent = new Intent(from, RequestsActivity.class);
        } else {
            intent = new Intent(from, AccountActivity.class);
        }
        from.startActivity(intent);
        if (active != R.id.cnavBrowse && target != R.id.cnavBrowse) {
            from.finish();
        }
    }
}
