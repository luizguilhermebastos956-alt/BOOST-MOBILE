package com.boostmobile.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.net.Uri;
import android.content.Context;
import android.app.ActivityManager;
import android.os.StatFs;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.io.File;

public class MainActivity extends Activity {
    private final int BG = Color.rgb(11,17,24);
    private final int PANEL = Color.rgb(25,36,48);
    private final int GREEN = Color.rgb(53,211,153);
    private final int WHITE = Color.WHITE;
    private LinearLayout root;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        buildScreen();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private void buildScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 22, 22, 22);
        root.setBackgroundColor(BG);

        TextView brand = text("BOOST MOBILE", 25, WHITE, true);
        root.addView(brand);
        TextView subtitle = text("CENTRAL DE DESEMPENHO", 11, GREEN, true);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.bottomMargin = 22;
        root.addView(subtitle, sp);

        addInfoCard("SEU DISPOSITIVO", android.os.Build.MANUFACTURER + " " +
                android.os.Build.MODEL + "\nAndroid " + android.os.Build.VERSION.RELEASE);

        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        ActivityManager am = (ActivityManager)getSystemService(ACTIVITY_SERVICE);
        am.getMemoryInfo(mi);
        long totalRam = mi.totalMem / (1024 * 1024);
        long availableRam = mi.availMem / (1024 * 1024);
        long usedRam = Math.max(0, totalRam - availableRam);
        addInfoCard("MEMÓRIA RAM", usedRam + " MB em uso (estimado) de " + totalRam + " MB");

        try {
            StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
            long total = stat.getTotalBytes() / (1024 * 1024 * 1024);
            long free = stat.getAvailableBytes() / (1024 * 1024 * 1024);
            addInfoCard("ARMAZENAMENTO", free + " GB livres de " + total + " GB");
        } catch (Exception e) {
            addInfoCard("ARMAZENAMENTO", "Não foi possível consultar neste aparelho.");
        }

        addButton("⚡  MODO GAMER", v -> openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        addButton("🔋  CONFIGURAÇÕES DE BATERIA", v -> openSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS));
        addButton("🧹  GERENCIAR APLICATIVOS", v -> openSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS));
        addButton("⚙  CONFIGURAÇÕES DO ANDROID", v -> openSettings(Settings.ACTION_SETTINGS));

        TextView note = text("Ferramentas seguras: o app abre configurações do Android. "
                + "Não força encerramento de processos nem promete aumento artificial de FPS.", 11,
                Color.rgb(155,169,183), false);
        LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
        np.topMargin = 18;
        root.addView(note, np);

        setContentView(root);
    }

    private void addInfoCard(String title, String value) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 14, 16, 14);
        card.setBackground(shape(PANEL, 22));
        TextView h = text(title, 11, GREEN, true);
        TextView v = text(value, 16, WHITE, true);
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-1, -2);
        vp.topMargin = 7;
        card.addView(h);
        card.addView(v, vp);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.bottomMargin = 12;
        root.addView(card, cp);
    }

    private void addButton(String label, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(WHITE);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setGravity(Gravity.CENTER_VERTICAL);
        b.setBackground(shape(PANEL, 18));
        b.setOnClickListener(listener);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 58);
        p.bottomMargin = 9;
        root.addView(b, p);
    }

    private void openSettings(String action) {
        try {
            startActivity(new Intent(action));
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }
}
