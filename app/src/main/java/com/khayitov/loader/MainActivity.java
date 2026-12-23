package com.khayitov.loader;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private final List<String> gamePkgs = new ArrayList<>();
    private final List<String> gameNames = new ArrayList<>();
    private int selected = 0;

    private int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density); }

    private GradientDrawable round(int color, int radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private Bitmap loadLogo() {
        try {
            InputStream is = getAssets().open("logo.png");
            Bitmap b = BitmapFactory.decodeStream(is);
            is.close();
            return b;
        } catch (Exception e) { return null; }
    }

    private Bitmap makeFallbackLogo(int size) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xFF4FA3FF); c.drawCircle(size/2f, size/2f, size/2f, p);
        p.setColor(Color.WHITE); p.setTextSize(size/2f); p.setTextAlign(Paint.Align.CENTER);
        p.setFakeBoldText(true);
        c.drawText("K", size/2f, size/2f + size/6f, p);
        return bmp;
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        loadGames();
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(0xFF0B1220);
        sv.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));

        ImageView logo = new ImageView(this);
        Bitmap lb = loadLogo();
        logo.setImageBitmap(lb != null ? lb : makeFallbackLogo(dp(80)));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(dp(80), dp(80));
        llp.gravity = Gravity.CENTER_HORIZONTAL;
        logo.setLayoutParams(llp);
        root.addView(logo);

        TextView title = new TextView(this);
        title.setText("❄ KHAYITOV");
        title.setTextColor(0xFF4FA3FF);
        title.setTextSize(30);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("UNIVERSAL GAME CONTROL v2.0");
        sub.setTextColor(0xFF9FB0C9);
        sub.setTextSize(12);
        sub.setGravity(Gravity.CENTER);
        root.addView(sub);

        TextView ed = new TextView(this);
        ed.setText("WINTER GAMING EDITION");
        ed.setTextColor(0xFFFFFFFF);
        ed.setTextSize(22);
        ed.setTypeface(null, Typeface.BOLD);
        ed.setPadding(0, dp(16), 0, dp(12));
        ed.setGravity(Gravity.CENTER);
        root.addView(ed);

        addBtn(root, "+ ADD MY GAME", v -> {
            loadGames();
            Toast.makeText(this, "Topilgan o'yinlar: " + gamePkgs.size(), Toast.LENGTH_SHORT).show();
        });
        addBtn(root, "MODULE MANAGER", v -> showModules());
        addBtn(root, "GAME LIST", v -> showGameList());
        addBtn(root, "ACTIVATE FLOATING MENU", v -> {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
                Toast.makeText(this, "Overlay ruxsatini bering", Toast.LENGTH_LONG).show();
                return;
            }
            Intent si = new Intent(this, FloatingService.class);
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(si);
            else startService(si);
        });
        addBtn(root, "OPEN SELECTED GAME", v -> launchGame());
        addBtn(root, "STOP FLOATING MENU", v -> {
            stopService(new Intent(this, FloatingService.class));
            Toast.makeText(this, "To'xtatildi", Toast.LENGTH_SHORT).show();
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

    private void loadGames() {
        gamePkgs.clear(); gameNames.clear();
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        for (ApplicationInfo ai : apps) {
            String p = ai.packageName;
            boolean isGame = (ai.flags & ApplicationInfo.FLAG_IS_GAME) != 0
                || p.contains("tencent") || p.contains("pubg")
                || p.contains("game") || p.contains("freefire")
                || p.contains("mihoyo") || p.contains("supercell");
            if (isGame) {
                gamePkgs.add(p);
                gameNames.add(pm.getApplicationLabel(ai).toString() + "\n" + p);
            }
        }
        if (gamePkgs.isEmpty()) {
            gamePkgs.add("com.tencent.ig");
            gameNames.add("PUBG Mobile (Global)\ncom.tencent.ig");
        }
        if (selected >= gamePkgs.size()) selected = 0;
    }

    private void showGameList() {
        loadGames();
        String[] arr = gameNames.toArray(new String[0]);
        new AlertDialog.Builder(this)
            .setTitle("GAME LIST (" + arr.length + ")")
            .setSingleChoiceItems(arr, selected, (d, which) -> selected = which)
            .setPositiveButton("OPEN", (d, w) -> launchGame())
            .setNegativeButton("CLOSE", null)
            .show();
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

    private void launchGame() {
        if (gamePkgs.isEmpty()) loadGames();
        String pkg = gamePkgs.get(selected);
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) {
            Toast.makeText(this, "O'yin topilmadi: " + pkg, Toast.LENGTH_LONG).show();
            return;
        }
        try { startActivity(i); }
        catch (Exception e) { Toast.makeText(this, "Xato: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
    }
}
