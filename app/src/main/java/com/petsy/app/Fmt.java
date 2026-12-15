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
}
