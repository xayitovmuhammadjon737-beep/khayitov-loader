package com.khayitov.loader;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import java.io.File;

public class LuaLauncher {
    public static final String GG_PKG = "catch_.me_.if_.you_.can_";

    public static void runLua(Context c, String luaName) {
        File base = new File("/sdcard/luas/" + luaName);
        if (!base.exists()) {
            Toast.makeText(c, "Skript topilmadi: " + luaName + "\n/sdcard/luas/ ga qo'ying", Toast.LENGTH_LONG).show();
            return;
        }
        Intent i = c.getPackageManager().getLaunchIntentForPackage(GG_PKG);
        if (i == null) {
            Toast.makeText(c, "GameGuardian o'rnatilmagan", Toast.LENGTH_LONG).show();
            return;
        }
        i.putExtra("script", base.getAbsolutePath());
        c.startActivity(i);
        Toast.makeText(c, "GG ishga tushdi: " + luaName, Toast.LENGTH_SHORT).show();
    }
}
