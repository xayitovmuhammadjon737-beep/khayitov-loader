package com.khayitov.loader;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.*;
import android.widget.*;

public class FloatingService extends Service {
    private WindowManager wm;
    private View bubble;
    private View panel;
    private boolean panelShown = false;

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    private GradientDrawable round(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        addBubble();
    }

    private WindowManager.LayoutParams lp(int w, int h, int gravity) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            w, h,
            Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        p.gravity = gravity;
        return p;
    }

    private void addBubble() {
        TextView tv = new TextView(this);
        tv.setText("K");
        tv.setTextColor(0xFFFFFFFF);
        tv.setTextSize(22);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setBackground(round(0xFF4FA3FF, 50));

        WindowManager.LayoutParams p = lp(dp(56), dp(56), Gravity.START | Gravity.TOP);
        p.x = dp(12); p.y = dp(120);
        tv.setOnClickListener(v -> togglePanel());
        tv.setOnTouchListener(new DragTouchListener(p));
        bubble = tv;
        wm.addView(bubble, p);
    }

    private void togglePanel() {
        if (panelShown) { wm.removeView(panel); panel = null; panelShown = false; return; }
        panel = buildPanel();
        WindowManager.LayoutParams p = lp(dp(300), WindowManager.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        wm.addView(panel, p);
        panelShown = true;
    }

    private View buildPanel() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(round(0xEE0B1220, 16));
        root.setPadding(dp(18), dp(18), dp(18), dp(18));

        TextView title = new TextView(this);
        title.setText("❄ KHAYITOV CONTROL");
        title.setTextColor(0xFF4FA3FF);
        title.setTextSize(18);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        root.addView(makeBtn("ESP : " + on(Prefs.KEY_ESP), v -> toggle(Prefs.KEY_ESP, (Button)v)));
        root.addView(makeBtn("DEVELOPER VISION : " + on("dev"), v -> toggle("dev", (Button)v)));
        root.addView(makeBtn("AIM ASSIST : " + on(Prefs.KEY_AIM), v -> toggle(Prefs.KEY_AIM, (Button)v)));
        root.addView(makeBtn("SKIN MANAGER : " + on(Prefs.KEY_SKIN), v -> toggle(Prefs.KEY_SKIN, (Button)v)));

        TextView sp = new TextView(this);
        sp.setText("SPEED CONTROL");
        sp.setTextColor(0xFFFFFFFF);
        sp.setGravity(Gravity.CENTER);
        root.addView(sp);

        SeekBar sb = new SeekBar(this);
        sb.setMax(100);
        sb.setProgress(Prefs.get(this).getInt(Prefs.KEY_SPEED, 50));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean f) {
                Prefs.get(FloatingService.this).edit().putInt(Prefs.KEY_SPEED, v).apply();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(sb);

        Button close = new Button(this);
        close.setText("CLOSE MENU");
        close.setTextColor(0xFFFFFFFF);
        close.setBackground(round(0xFF8B5CF6, 14));
        close.setOnClickListener(v -> togglePanel());
        root.addView(close);

        return root;
    }

    private boolean on(String k) { return Prefs.isOn(this, k); }

    private void toggle(String k, Button b) {
        boolean v = !Prefs.isOn(this, k);
        Prefs.set(this, k, v);
        b.setText(label(k) + " : " + (v ? "ON" : "OFF"));
    }

    private String label(String k) {
        if (k.equals(Prefs.KEY_ESP)) return "ESP";
        if (k.equals(Prefs.KEY_AIM)) return "AIM ASSIST";
        if (k.equals(Prefs.KEY_SKIN)) return "SKIN MANAGER";
        return "DEVELOPER VISION";
    }

    private Button makeBtn(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(0xFFFFFFFF);
        b.setBackground(round(0xFF1E6F6A, 14));
        b.setOnClickListener(l);
        return b;
    }

    private class DragTouchListener implements View.OnTouchListener {
        private final WindowManager.LayoutParams p;
        private int dx, dy;
        DragTouchListener(WindowManager.LayoutParams p) { this.p = p; }
        public boolean onTouch(View v, MotionEvent e) {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    dx = (int)e.getRawX() - p.x; dy = (int)e.getRawY() - p.y; return false;
                case MotionEvent.ACTION_MOVE:
                    p.x = (int)e.getRawX() - dx; p.y = (int)e.getRawY() - dy;
                    wm.updateViewLayout(v, p); return true;
            }
            return false;
        }
    }

    @Override public IBinder onBind(Intent i) { return null; }
    @Override public void onDestroy() {
        if (bubble != null) wm.removeView(bubble);
        if (panel != null) wm.removeView(panel);
        super.onDestroy();
    }
}
