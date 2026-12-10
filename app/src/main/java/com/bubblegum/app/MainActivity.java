package com.bubblegum.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 20);
        root.setPadding(p, p, p, p);
        root.addView(Ui.header(this, "Semua aplikasi dalam satu gelembung"));

        View line = new View(this);
        line.setBackgroundDrawable(Ui.box(this, Ui.BLUE, 2, 0));
        root.addView(line, Ui.spaced(this, Ui.dp(this, 3), 16));

        status = Ui.text(this, "", 14, Ui.BLUE, false);
        status.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        status.setBackgroundDrawable(Ui.box(this, Ui.CARD, 16, 0x557DD3FC));
        root.addView(status, Ui.spaced(this, -2, 16));

        button("1. Beri izin tampil di atas aplikasi lain", new View.OnClickListener() {
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT < 23) {
                    toast("Izin sudah otomatis di Android ini");
                    return;
                }
                open(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
            }
        });
        button("2. Aktifkan Bubble Gum", new View.OnClickListener() {
            public void onClick(View v) { start(); }
        });
        button("3. Tidak bisa? Pakai mode Aksesibilitas", new View.OnClickListener() {
            public void onClick(View v) {
                open(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        });
        button("Buka daftar aplikasi", new View.OnClickListener() {
            public void onClick(View v) { Bubble.openPanel(MainActivity.this); }
        });
        button("Matikan", new View.OnClickListener() {
            public void onClick(View v) {
                stopService(new Intent(MainActivity.this, BubbleService.class));
                toast(AccessBubbleService.running
                        ? "Matikan juga Bubble Gum di menu Aksesibilitas"
                        : "Bubble Gum dimatikan");
            }
        });

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        scroll.setFillViewport(true);
        scroll.setBackgroundDrawable(Ui.background(this, 0));
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(Ui.BLACK);
            getWindow().setNavigationBarColor(Ui.BLACK);
        }
        setContentView(scroll);

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        String mode = AccessBubbleService.running ? "gelembung lewat Aksesibilitas"
                : BubbleService.canOverlay(this) ? "gelembung mengambang"
                : "notifikasi / Setelan Cepat (belum ada izin gelembung)";
        status.setText("Mode tersedia: " + mode);
    }

    private void start() {
        Intent i = new Intent(this, BubbleService.class);
        stopService(i);
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(i);
        else startService(i);
        toast("Bubble Gum aktif");
    }

    private void button(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setOnClickListener(l);
        boolean primary = text.startsWith("2.");
        b.setTextColor(primary ? Ui.BLACK : Ui.WHITE);
        b.setBackgroundDrawable(primary
                ? Ui.pressable(this, Ui.BLUE, 0xFFBAE6FD, 0)
                : Ui.pressable(this, Ui.CARD, Ui.NAVY, Ui.BLUE));
        b.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        root.addView(b, Ui.spaced(this, -2, 12));
    }

    private void open(Intent i) {
        try {
            startActivity(i);
        } catch (RuntimeException e) {
            toast("Menu ini tidak tersedia di perangkat Anda");
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
    }
