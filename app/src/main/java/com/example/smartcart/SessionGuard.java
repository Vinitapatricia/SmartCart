package com.example.smartcart;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.auth.FirebaseAuth;


public class SessionGuard {
    public static final String KEY_REMEMBER = "remember_me";
    public static final String KEY_EMAIL = "remembered_email";

    // True once the user logged in during the current app process
    private static boolean loggedInThisProcess = false;

    public static void markLoggedIn() {
        loggedInThisProcess = true;
    }

    public static boolean shouldAutoLogin(Context context) {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return false;

        SharedPreferences sp = context.getApplicationContext()
                .getSharedPreferences(PreferencesActivity.PREFS, Context.MODE_PRIVATE);
        boolean remember = sp.getBoolean(KEY_REMEMBER, true);

        if (remember || loggedInThisProcess) return true;

        FirebaseAuth.getInstance().signOut(); // fresh start and "Remember me" was off
        return false;
    }

    public static String getRememberedEmail(Context context) {
        if (context == null) return null;
        SharedPreferences sp = context.getApplicationContext()
                .getSharedPreferences(PreferencesActivity.PREFS, Context.MODE_PRIVATE);
        return sp.getString(KEY_EMAIL, null);
    }
}
