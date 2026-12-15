package com.petsy.app;

/** Holds the logged-in user so every screen (and the bottom bar) can read it. */
public final class Session {
    private Session() {}

    public static String username = "";
    public static String role = "staff";
}
