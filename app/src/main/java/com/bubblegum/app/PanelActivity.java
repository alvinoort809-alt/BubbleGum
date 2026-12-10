package com.bubblegum.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Jendela kecil berisi semua aplikasi. Tekan lama = info aplikasi. */
public class PanelActivity extends Activity {
    private static class App {
        String label, pkg, cls;
        Drawable icon;
    }

    private final List<App> all = new ArrayList<App>();
    private final List<App> shown = new ArrayList<App>();
    private EditText search;
    private BaseAdapter adapter;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        final float d = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 16);
        root.setPadding(pad, pad, pad, pad);
        root.addView(Ui.header(this, "Pilih aplikasi"));

        search = new EditText(this);
        search.setTextColor(Ui.WHITE);
        search.setHintTextColor(Ui.MUTED);
        search.setTextSize(15);
        search.setPadding(pad, Ui.dp(this, 12), pad, Ui.dp(this, 12));
        search.setBackgroundDrawable(Ui.box(this, Ui.CARD, 24, Ui.BLUE));
        search.setHint("Cari aplikasi…");
        search.setSingleLine(true);
        root.addView(search, Ui.spaced(this, -2, 14));

        GridView grid = new GridView(this);
        grid.setNumColumns(GridView.AUTO_FIT);
        grid.setColumnWidth((int) (76 * d));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setVerticalSpacing(Ui.dp(this, 8));
        grid.setHorizontalSpacing(Ui.dp(this, 8));
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(-1, 0, 1);
        gp.topMargin = Ui.dp(this, 12);
        root.addView(grid, gp);
        setContentView(root);
        getWindow().setBackgroundDrawable(Ui.background(this, 24));

        DisplayMetrics dm = getResources().getDisplayMetrics();
        getWindow().setLayout((int) (dm.widthPixels * 0.92f), (int) (dm.heightPixels * 0.75f));

        adapter = new BaseAdapter() {
            public int getCount() { return shown.size(); }
            public Object getItem(int i) { return shown.get(i); }
            public long getItemId(int i) { return i; }

            public View getView(int i, View old, ViewGroup parent) {
                TextView t = (TextView) old;
                if (t == null) {
                    t = new TextView(PanelActivity.this);
                    t.setGravity(Gravity.CENTER_HORIZONTAL);
                    t.setTextSize(11);
                    t.setTextColor(Ui.WHITE);
                    t.setBackgroundDrawable(Ui.pressable(PanelActivity.this,
                            Ui.CARD, 0xFF1C4A66, 0x337DD3FC));
                    t.setLines(2);
                    t.setEllipsize(TextUtils.TruncateAt.END);
                    t.setPadding((int) (4 * d), (int) (8 * d), (int) (4 * d), (int) (8 * d));
                }
                App a = shown.get(i);
                int s = (int) (48 * d);
                a.icon.setBounds(0, 0, s, s);
                t.setCompoundDrawables(null, a.icon, null, null);
                t.setText(a.label);
                return t;
            }
        };
        grid.setAdapter(adapter);

        grid.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> p, View v, int i, long id) {
                App a = shown.get(i);
                launch(new Intent(Intent.ACTION_MAIN)
                        .addCategory(Intent.CATEGORY_LAUNCHER)
                        .setComponent(new ComponentName(a.pkg, a.cls))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
            }
        });
        grid.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            public boolean onItemLongClick(AdapterView<?> p, View v, int i, long id) {
                launch(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + shown.get(i).pkg)));
                return true;
            }
        });
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { filter(); }
            public void afterTextChanged(Editable s) { }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        new Thread(new Runnable() {
            public void run() {
                PackageManager pm = getPackageManager();
                Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
                final List<App> found = new ArrayList<App>();
                for (ResolveInfo r : pm.queryIntentActivities(q, 0)) {
                    App a = new App();
                    a.label = r.loadLabel(pm).toString();
                    a.pkg = r.activityInfo.packageName;
                    a.cls = r.activityInfo.name;
                    a.icon = r.loadIcon(pm);
                    found.add(a);
                }
                Collections.sort(found, new Comparator<App>() {
                    public int compare(App x, App y) { return x.label.compareToIgnoreCase(y.label); }
                });
                runOnUiThread(new Runnable() {
                    public void run() {
                        all.clear();
                        all.addAll(found);
                        filter();
                    }
                });
            }
        }).start();
    }

    private void filter() {
        String q = search.getText().toString().toLowerCase(Locale.getDefault()).trim();
        shown.clear();
        for (App a : all) {
            if (a.label.toLowerCase(Locale.getDefault()).contains(q)) shown.add(a);
        }
        adapter.notifyDataSetChanged();
    }

    private void launch(Intent i) {
        try {
            startActivity(i);
            finish();
        } catch (RuntimeException e) {
            Toast.makeText(this, "Tidak bisa dibuka", Toast.LENGTH_SHORT).show();
        }
    }
}
