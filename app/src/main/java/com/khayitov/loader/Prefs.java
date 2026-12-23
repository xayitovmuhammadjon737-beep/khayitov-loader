package com.khayitov.loader;
import android.content.Context;
import android.content.SharedPreferences;
public class Prefs {
    public static final String KEY_ESP = "esp";
    public static final String KEY_AIM = "aim";
    public static final String KEY_SKIN = "skin";
    public static final String KEY_DEV = "dev";
    public static final String KEY_SPEED = "speed";
    public static SharedPreferences get(Context c) {
        return c.getSharedPreferences("khayitov", Context.MODE_PRIVATE);
    }
    public static boolean isOn(Context c, String k) {
        return get(c).getBoolean(k, false);
    }
    public static void set(Context c, String k, boolean v) {
        get(c).edit().putBoolean(k, v).apply();
    }
}
