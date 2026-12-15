package com.petsy.app;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class Fmt {
    private Fmt() {}

    public static String rupees(double v) {
        return String.format(Locale.getDefault(), "₹%,.2f", v);
    }

    public static String date(long millis) {
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date(millis));
    }

    public static String invoiceNo(long id) {
        return String.format(Locale.US, "INV-%04d", id);
    }

    /** Short money text for chart labels, for example 950 or 18.5k. */
    public static String compact(double v) {
        if (v >= 1000) {
            String t = String.format(Locale.US, "%.1f", v / 1000.0);
            if (t.endsWith(".0")) t = t.substring(0, t.length() - 2);
            return "₹" + t + "k";
        }
        return String.format(Locale.US, "₹%.0f", v);
    }
}
