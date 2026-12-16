package com.petsy.app;

/** Holds the logged-in user so every screen (and the bottom bar) can read it. */
public final class Session {
    private Session() {}

    public static String username = "";
    public static String role = "staff";
    public static long customerId = 0; // set only for customer logins

    public static void clear() {
        username = "";
        role = "staff";
        customerId = 0;
    }
}
