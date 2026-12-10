package com.bubblegum.app;

import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.widget.ImageView;

/** Gelembung yang bisa digeser. Diketuk = buka panel aplikasi. */
class Bubble {
    private final WindowManager wm;
    private final ImageView view;
    private boolean attached;

    Bubble(final Context ctx, int windowType) {
        wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
        final DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        final int size = (int) (56 * dm.density);
        final int slop = ViewConfiguration.get(ctx).getScaledTouchSlop();

        view = new ImageView(ctx);
        view.setImageResource(R.drawable.ic_app);
        view.setContentDescription("Bubble Gum");

        final WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                size, size, windowType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT;
        lp.x = 0;
        lp.y = dm.heightPixels / 3;

        view.setOnTouchListener(new View.OnTouchListener() {
            private float downX, downY;
            private int startX, startY;
            private boolean moved;

            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        downX = e.getRawX();
                        downY = e.getRawY();
                        startX = lp.x;
                        startY = lp.y;
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = e.getRawX() - downX, dy = e.getRawY() - downY;
                        if (Math.abs(dx) > slop || Math.abs(dy) > slop) moved = true;
                        if (moved && attached) {
                            lp.x = startX + (int) dx;
                            lp.y = startY + (int) dy;
                            wm.updateViewLayout(view, lp);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!moved) {
                            openPanel(ctx);
                        } else if (attached) {
                            int width = ctx.getResources().getDisplayMetrics().widthPixels;
                            lp.x = lp.x + size / 2 < width / 2 ? 0 : width - size;
                            wm.updateViewLayout(view, lp);
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });

        try {
            wm.addView(view, lp);
            attached = true;
        } catch (RuntimeException e) {
            attached = false;
        }
    }

    boolean isAttached() {
        return attached;
    }

    void remove() {
        if (attached) {
            wm.removeView(view);
            attached = false;
        }
    }

    static void openPanel(Context ctx) {
        ctx.startActivity(new Intent(ctx, PanelActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }
          }
