package com.bubblegum.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.os.Build;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

/** Gelembung tanpa izin overlay. Tidak membaca isi layar. */
public class AccessBubbleService extends AccessibilityService {
    static boolean running;
    private Bubble bubble;

    @Override
    protected void onServiceConnected() {
        if (Build.VERSION.SDK_INT >= 22 && bubble == null) {
            stopService(new Intent(this, BubbleService.class));
            bubble = new Bubble(this,
                    WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);
            running = bubble.isAttached();
        }
    }

    @Override
    public boolean onUnbind(Intent intent) {
        if (bubble != null) bubble.remove();
        bubble = null;
        running = false;
        return super.onUnbind(intent);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) { }

    @Override
    public void onInterrupt() { }
}
