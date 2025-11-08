package com.foodsuggestionai.app.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class OnboardingHelper {
    private static final String ONBOARDING_PREF = "onboarding";
    private static final String KEY_COMPLETED = "completed";
    
    /**
     * Reset onboarding to show it again on next app launch
     */
    public static void resetOnboarding(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(ONBOARDING_PREF, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_COMPLETED, false).apply();
    }
    
    /**
     * Check if onboarding is completed
     */
    public static boolean isOnboardingCompleted(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(ONBOARDING_PREF, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_COMPLETED, false);
    }
    
    /**
     * Clear all user preferences (will reset onboarding and user data)
     */
    public static void clearAllData(Context context) {
        // Clear onboarding status
        SharedPreferences onboardingPrefs = context.getSharedPreferences(ONBOARDING_PREF, Context.MODE_PRIVATE);
        onboardingPrefs.edit().clear().apply();
        
        // Clear user preferences
        SharedPreferences userPrefs = context.getSharedPreferences("user_preferences", Context.MODE_PRIVATE);
        userPrefs.edit().clear().apply();
        
        // Clear user data
        SharedPreferences userData = context.getSharedPreferences("user_data", Context.MODE_PRIVATE);
        userData.edit().clear().apply();
    }

    public static String getUserPreference(Context context, String key) {
        SharedPreferences prefs = context.getSharedPreferences("user_preferences", Context.MODE_PRIVATE);
        Object value = prefs.getAll().get(key);

        if (value instanceof String) {
            // Nếu là chuỗi đơn
            return (String) value;

        } else if (value instanceof java.util.Set) {
            // Nếu là Set<String> (ví dụ [kimchi, pho])
            java.util.Set<String> set = (java.util.Set<String>) value;
            return String.join(", ", set); // 👉 Nối bằng dấu phẩy

        } else if (value instanceof Number) {
            // Nếu là số
            return String.valueOf(value);

        } else if (value != null) {
            // Kiểu khác
            return value.toString();

        } else {
            return null;
        }
    }

    public static void logAllData(Context context) {
        Log.d("OnboardingHelper", "---- Onboarding Status ----");

        SharedPreferences onboardingPrefs = context.getSharedPreferences(ONBOARDING_PREF, Context.MODE_PRIVATE);
        Log.d("OnboardingHelper", "completed = " + onboardingPrefs.getBoolean(KEY_COMPLETED, false));

        SharedPreferences userPrefs = context.getSharedPreferences("user_preferences", Context.MODE_PRIVATE);
        Log.d("OnboardingHelper", "---- User Preferences ----");
        for (String key : userPrefs.getAll().keySet()) {
            Log.d("OnboardingHelper", key + " = " + userPrefs.getAll().get(key));
        }

        SharedPreferences userData = context.getSharedPreferences("user_data", Context.MODE_PRIVATE);
        Log.d("OnboardingHelper", "---- User Data ----");
        for (String key : userData.getAll().keySet()) {
            Log.d("OnboardingHelper", key + " = " + userData.getAll().get(key));
        }

        Log.d("OnboardingHelper", "-----------------------------");
    }
}
