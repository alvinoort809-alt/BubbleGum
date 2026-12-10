package com.bubblegum.app;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Warna dan bentuk. Ubah di sini untuk mengganti tema. */
class Ui {
    static final int BLACK = 0xFF05080C;
    static final int NAVY = 0xFF0C2233;
    static final int CARD = 0xFF101A24;
    static final int BLUE = 0xFF7DD3FC;
    static final int WHITE = 0xFFFFFFFF;
    static final int MUTED = 0xFF93A9BA;

    static int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable box(Context c, int fill, int radius, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radius));
        if (stroke != 0) g.setStroke(dp(c, 1), stroke);
        return g;
    }

    static GradientDrawable background(Context c, int radius) {
        GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{NAVY, BLACK, BLACK});
        g.setCornerRadius(dp(c, radius));
        if (radius > 0) g.setStroke(dp(c, 2), BLUE);
        return g;
    }

    static StateListDrawable pressable(Context c, int normal, int pressed, int stroke) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, box(c, pressed, 16, stroke));
        s.addState(new int[]{}, box(c, normal, 16, stroke));
        return s;
    }

    static TextView text(Context c, String value, int size, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    static LinearLayout header(Context c, String subtitle) {
        LinearLayout row = new LinearLayout(c);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(c);
        logo.setImageResource(R.drawable.ic_app);
        row.addView(logo, new LinearLayout.LayoutParams(dp(c, 52), dp(c, 52)));
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(c, 14), 0, 0, 0);
        col.addView(text(c, "Bubble Gum", 22, WHITE, true));
        col.addView(text(c, subtitle, 13, BLUE, false));
        row.addView(col);
        return row;
    }

    static LinearLayout.LayoutParams spaced(Context c, int height, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, height);
        p.topMargin = dp(c, top);
        return p;
    }
          }
