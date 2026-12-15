package com.petsy.app;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Groups sales into daily, weekly and monthly totals for the dashboard chart. */
public final class Stats {

    public static final int DAILY = 0;
    public static final int WEEKLY = 1;
    public static final int MONTHLY = 2;

    private Stats() {}

    public static class Series {
        public final List<String> labels = new ArrayList<>();
        public final List<Double> values = new ArrayList<>();
    }

    private static void clearTime(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }

    public static long startOfToday() {
        Calendar c = Calendar.getInstance();
        clearTime(c);
        return c.getTimeInMillis();
    }

    public static long startOfMonth() {
        Calendar c = Calendar.getInstance();
        clearTime(c);
        c.set(Calendar.DAY_OF_MONTH, 1);
        return c.getTimeInMillis();
    }

    /** Start time for the report period spinner: today, last 7 days, this month, all time. */
    public static long periodStart(int index) {
        switch (index) {
            case 0:
                return startOfToday();
            case 1:
                Calendar c = Calendar.getInstance();
                clearTime(c);
                c.add(Calendar.DAY_OF_YEAR, -6);
                return c.getTimeInMillis();
            case 2:
                return startOfMonth();
            default:
                return 0;
        }
    }

    public static double sumBetween(List<Sale> sales, long start, long end) {
        double sum = 0;
        for (Sale s : sales) {
            if (s.createdAt >= start && s.createdAt < end) sum += s.total;
        }
        return sum;
    }

    public static double sumSince(List<Sale> sales, long start) {
        return sumBetween(sales, start, Long.MAX_VALUE);
    }

    public static Series series(List<Sale> sales, int mode) {
        Series s = new Series();
        Locale loc = Locale.getDefault();

        if (mode == DAILY) {
            SimpleDateFormat f = new SimpleDateFormat("EEE", loc);
            for (int i = 6; i >= 0; i--) {
                Calendar start = Calendar.getInstance();
                clearTime(start);
                start.add(Calendar.DAY_OF_YEAR, -i);
                Calendar end = (Calendar) start.clone();
                end.add(Calendar.DAY_OF_YEAR, 1);
                s.labels.add(f.format(start.getTime()));
                s.values.add(sumBetween(sales, start.getTimeInMillis(), end.getTimeInMillis()));
            }
        } else if (mode == WEEKLY) {
            SimpleDateFormat f = new SimpleDateFormat("d MMM", loc);
            for (int k = 7; k >= 0; k--) {
                Calendar end = Calendar.getInstance();
                clearTime(end);
                end.add(Calendar.DAY_OF_YEAR, 1 - k * 7);
                Calendar start = (Calendar) end.clone();
                start.add(Calendar.DAY_OF_YEAR, -7);
                s.labels.add(f.format(start.getTime()));
                s.values.add(sumBetween(sales, start.getTimeInMillis(), end.getTimeInMillis()));
            }
        } else {
            SimpleDateFormat f = new SimpleDateFormat("MMM", loc);
            for (int i = 5; i >= 0; i--) {
                Calendar start = Calendar.getInstance();
                clearTime(start);
                start.set(Calendar.DAY_OF_MONTH, 1);
                start.add(Calendar.MONTH, -i);
                Calendar end = (Calendar) start.clone();
                end.add(Calendar.MONTH, 1);
                s.labels.add(f.format(start.getTime()));
                s.values.add(sumBetween(sales, start.getTimeInMillis(), end.getTimeInMillis()));
            }
        }
        return s;
    }
}
