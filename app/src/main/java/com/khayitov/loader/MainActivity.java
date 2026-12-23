package com.khayitov.loader;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final String[] GAMES = {
        "com.tencent.ig", "com.pubg.krmobile", "com.reveny.nativecheck", "com.tencent.tmgp.pubgmhd"
    };
    private static final String[] GAME_NAMES = {
        "PUBG Mobile (Global)", "PUBG Mobile (KR)", "NativeCheck", "PUBG Mobile (CN)"
    };
    private int selected = 0;

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    private GradientDrawable round(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFF0B1220);
        sv.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));

        TextView title = new TextView(this);
        title.setText("❄ KHAYITOV");
        title.setTextColor(0xFF4FA3FF);
        title.setTextSize(30);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("UNIVERSAL GAME CONTROL v2.0");
        sub.setTextColor(0xFF9FB0C9);
        sub.setTextSize(12);
        root.addView(sub);

        TextView ed = new TextView(this);
        ed.setText("WINTER GAMING EDITION");
        ed.setTextColor(0xFFFFFFFF);
        ed.setTextSize(22);
        ed.setTypeface(null, Typeface.BOLD);
        ed.setPadding(0, dp(16), 0, dp(12));
        root.addView(ed);

        addBtn(root, "+ ADD MY GAME", v ->
            Toast.makeText(this, "O'yin paketini tanlang: GAME LIST", Toast.LENGTH_SHORT).show());
        addBtn(root, "MODULE MANAGER", v -> showModules());
        addBtn(root, "GAME LIST", v -> new AlertDialog.Builder(this)
            .setTitle("GAME LIST")
            .setSingleChoiceItems(GAME_NAMES, selected, (d, which) -> selected = which)
            .setPositiveButton("OK", (d, w) -> {})
            .show());
        addBtn(root, "ACTIVATE FLOATING MENU", v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
                Toast.makeText(this, "Overlay ruxsatini bering", Toast.LENGTH_LONG).show();
                return;
            }
            startService(new Intent(this, FloatingService.class));
        });
        addBtn(root, "OPEN SELECTED GAME", v -> launchGame(GAMES[selected]));
        addBtn(root, "STOP FLOATING MENU", v -> {
            stopService(new Intent(this, FloatingService.class));
            Toast.makeText(this, "Floating menu to'xtatildi", Toast.LENGTH_SHORT).show();
        });

        TextView foot = new TextView(this);
        foot.setText("❄ SNOW EFFECTS\nRGB CONTROL\nFLOATING DEVELOPER MENU\nGAME SDK CONNECTION");
        foot.setTextColor(0xFF9FB0C9);
        foot.setTextSize(13);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(24), 0, 0);
        root.addView(foot);

        TextView foot2 = new TextView(this);
        foot2.setText("KHAYITOV • 2026");
        foot2.setTextColor(0xFF4FA3FF);
        foot2.setTextSize(13);
        foot2.setGravity(Gravity.CENTER);
        foot2.setPadding(0, dp(14), 0, 0);
        root.addView(foot2);

        sv.addView(root);
        setContentView(sv);
    }

    private void addBtn(LinearLayout root, String text, View.OnClickListener l) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(0xFFFFFFFF);
        btn.setTextSize(15);
        btn.setTypeface(null, Typeface.BOLD);
        btn.setBackground(round(0xFF1B2A4A, 18));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        lp.bottomMargin = dp(12);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(l);
        root.addView(btn);
    }

    private void showModules() {
        final boolean[] checked = {
            Prefs.isOn(this, Prefs.KEY_ESP), Prefs.isOn(this, Prefs.KEY_AIM),
            Prefs.isOn(this, Prefs.KEY_SKIN), Prefs.isOn(this, "speed")
        };
        final String[] names = {"ESP / Developer Vision", "Aim Assist / Training", "Skin Manager", "Speed Control"};
        new AlertDialog.Builder(this)
            .setTitle("KHAYITOV MODULE MANAGER")
            .setMultiChoiceItems(names, checked, (d, which, isChecked) -> checked[which] = isChecked)
            .setPositiveButton("SAVE", (d, w) -> {
                Prefs.set(this, Prefs.KEY_ESP, checked[0]);
                Prefs.set(this, Prefs.KEY_AIM, checked[1]);
                Prefs.set(this, Prefs.KEY_SKIN, checked[2]);
                Prefs.set(this, "speed", checked[3]);
            })
            .setNegativeButton("CLOSE", null)
            .show();
    }

    private void launchGame(String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) {
            Toast.makeText(this, "O'yin topilmadi: " + pkg, Toast.LENGTH_LONG).show();
            return;
        }
        startActivity(i);
    }
}
