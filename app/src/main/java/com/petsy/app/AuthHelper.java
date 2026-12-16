package com.petsy.app;

import android.app.Activity;
import android.content.Intent;

public final class AuthHelper {
    private AuthHelper() {}

    /** Sends the person to the login screen if nobody is signed in. Returns true when signed in. */
    public static boolean requireLogin(Activity a) {
        if (!Session.username.isEmpty()) return true;
        Intent intent = new Intent(a, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        a.startActivity(intent);
        a.finish();
        return false;
    }

    public static void logout(Activity a) {
        Session.clear();
        Intent intent = new Intent(a, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        a.startActivity(intent);
        a.finish();
    }
}
