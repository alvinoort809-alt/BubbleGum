package com.bubblegum.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.provider.Settings;
import android.view.WindowManager;

/** Notifikasi tetap, plus gelembung bila izin overlay tersedia. */
public class BubbleService extends Service {
    private Bubble bubble;

    static boolean canOverlay(Context c) {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(c);
    }

    @Override
    @SuppressWarnings("deprecation")
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(1, buildNotification());
        if (bubble == null && canOverlay(this) && !AccessBubbleService.running) {
            int type = Build.VERSION.SDK_INT >= 26
                    ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                    : WindowManager.LayoutParams.TYPE_PHONE;
            Bubble b = new Bubble(this, type);
            if (b.isAttached()) bubble = b;
        }
        return START_STICKY;
    }

    @SuppressWarnings("deprecation")
    private Notification buildNotification() {
        Notification.Builder n;
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(
                    "bubble", "Bubble Gum", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
            n = new Notification.Builder(this, "bubble");
        } else {
            n = new Notification.Builder(this);
        }
        int pi = Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0;
        PendingIntent open = PendingIntent.getActivity(this, 0,
                new Intent(this, PanelActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), pi);
        return n.setSmallIcon(R.drawable.ic_small)
                .setContentTitle("Bubble Gum aktif")
                .setContentText("Ketuk untuk membuka semua aplikasi")
                .setContentIntent(open)
                .setOngoing(true)
                .build();
    }

    @Override
    public void onDestroy() {
        if (bubble != null) bubble.remove();
        bubble = null;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
              }
