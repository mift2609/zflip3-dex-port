package com.qiiin.dexbar2;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.hardware.display.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;
import java.util.*;

public class BarService extends Service {
    private WindowManager wm;
    private View bar, drawer;
    private Context dctx;
    private int displayId = -1;
    private TextView clock;
    private Handler handler = new Handler(Looper.getMainLooper());
    private DisplayManager dm;
    private final DisplayManager.DisplayListener listener = new DisplayManager.DisplayListener() {
        public void onDisplayAdded(int id) { refresh(); }
        public void onDisplayRemoved(int id) { refresh(); }
        public void onDisplayChanged(int id) {}
    };
    private final Runnable ticker = new Runnable() {
        public void run() {
            if (clock != null) {
                Intent bi = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                int lvl = bi == null ? 0 : bi.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
                clock.setText(new SimpleDateFormat("HH:mm  EEE dd/MM", Locale.US).format(new Date()) + "   " + lvl + "%");
            }
            handler.postDelayed(this, 10000);
        }
    };

    public IBinder onBind(Intent i) { return null; }

    public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationChannel ch = new NotificationChannel("dexbar", "DexBar2", NotificationManager.IMPORTANCE_LOW);
        ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(ch);
        Notification n = new Notification.Builder(this, "dexbar").setContentTitle("DexBar2 mlaku")
                .setContentText("Ngenteni layar virtual scrcpy").setSmallIcon(android.R.drawable.ic_dialog_info).build();
        startForeground(1, n);
        dm = (DisplayManager) getSystemService(DISPLAY_SERVICE);
        dm.registerDisplayListener(listener, handler);
        refresh();
        handler.post(ticker);
        return START_STICKY;
    }

    private Display findVirtual() {
        for (Display d : dm.getDisplays()) {
            if (d.getDisplayId() > 1) {
                Point p = new Point(); d.getRealSize(p);
                if (p.x > p.y) return d;
            }
        }
        return null;
    }

    private void refresh() {
        Display d = findVirtual();
        if (d == null) { removeViews(); displayId = -1; return; }
        if (d.getDisplayId() == displayId && bar != null) return;
        removeViews();
        displayId = d.getDisplayId();
        dctx = createDisplayContext(d);
        wm = (WindowManager) dctx.getSystemService(WINDOW_SERVICE);
        showBar();
    }

    private int dp(int v) { return (int) (v * dctx.getResources().getDisplayMetrics().density); }

    private WindowManager.LayoutParams params(int h, int gravity, int y) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, h,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        p.gravity = gravity; p.y = y;
        return p;
    }

    private TextView btn(String s, View.OnClickListener c) {
        TextView t = new TextView(dctx);
        t.setText(s); t.setTextColor(Color.WHITE); t.setTextSize(17);
        t.setGravity(Gravity.CENTER); t.setPadding(dp(10), 0, dp(10), 0);
        t.setOnClickListener(c);
        return t;
    }

    private void key(int code) {
        new Thread(() -> {
            try { Runtime.getRuntime().exec(new String[]{"su", "-c", "input keyevent " + code}).waitFor(); }
            catch (Exception ignored) {}
        }).start();
    }

    private void launch(String pkg) {
        Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) return;
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ActivityOptions o = ActivityOptions.makeBasic();
        try {
            Method m = ActivityOptions.class.getMethod("setLaunchDisplayId", int.class);
            m.invoke(o, displayId);
        } catch (Exception ignored) {}
        try {
            Method m = ActivityOptions.class.getMethod("setLaunchWindowingMode", int.class);
            m.invoke(o, 5); // freeform
        } catch (Exception ignored) {}
        dctx.startActivity(i, o.toBundle());
        hideDrawer();
    }

    private void showBar() {
        LinearLayout root = new LinearLayout(dctx);
        root.setOrientation(LinearLayout.HORIZONTAL);
        root.setGravity(Gravity.CENTER_VERTICAL);
        root.setBackgroundColor(Color.argb(242, 17, 19, 24));
        root.setPadding(dp(8), 0, dp(12), 0);

        root.addView(btn("☰", v -> key(187)));   // recents
        root.addView(btn("○", v -> key(3)));     // home
        root.addView(btn("‹", v -> key(4)));     // back

        View spacer1 = new View(dctx);
        root.addView(spacer1, new LinearLayout.LayoutParams(0, 1, 1f));

        root.addView(btn("🔍", v -> toggleDrawer()));
        root.addView(btn("▦", v -> toggleDrawer()));

        String[] pinned = {"com.sec.android.gallery3d", "com.sec.android.app.myfiles",
                "com.android.settings", "com.android.chrome", "com.android.vending"};
        for (String pkg : pinned) {
            try {
                ImageView iv = new ImageView(dctx);
                iv.setImageDrawable(getPackageManager().getApplicationIcon(pkg));
                iv.setPadding(dp(6), dp(6), dp(6), dp(6));
                iv.setOnClickListener(v -> launch(pkg));
                root.addView(iv, new LinearLayout.LayoutParams(dp(42), dp(42)));
            } catch (Exception ignored) {}
        }

        View spacer2 = new View(dctx);
        root.addView(spacer2, new LinearLayout.LayoutParams(0, 1, 1f));

        clock = new TextView(dctx);
        clock.setTextColor(Color.WHITE); clock.setTextSize(14);
        root.addView(clock);

        bar = root;
        wm.addView(bar, params(dp(52), Gravity.BOTTOM, 0));
        handler.post(ticker);
    }

    private void toggleDrawer() {
        if (drawer != null) { hideDrawer(); return; }
        LinearLayout panel = new LinearLayout(dctx);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(Color.argb(245, 24, 26, 32));
        panel.setPadding(dp(16), dp(12), dp(16), dp(12));

        EditText search = new EditText(dctx);
        search.setHint("Golek aplikasi…");
        search.setTextColor(Color.WHITE); search.setHintTextColor(Color.GRAY);
        panel.addView(search);

        GridView grid = new GridView(dctx);
        grid.setNumColumns(6);
        List<ResolveInfo> apps = new ArrayList<>();
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo r : getPackageManager().queryIntentActivities(q, 0)) apps.add(r);
        Collections.sort(apps, (a, b) -> a.loadLabel(getPackageManager()).toString()
                .compareToIgnoreCase(b.loadLabel(getPackageManager()).toString()));
        List<ResolveInfo> shown = new ArrayList<>(apps);

        BaseAdapter adapter = new BaseAdapter() {
            public int getCount() { return shown.size(); }
            public Object getItem(int i) { return shown.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View cv, ViewGroup parent) {
                LinearLayout cell = new LinearLayout(dctx);
                cell.setOrientation(LinearLayout.VERTICAL);
                cell.setGravity(Gravity.CENTER);
                cell.setPadding(dp(6), dp(10), dp(6), dp(10));
                ImageView iv = new ImageView(dctx);
                iv.setImageDrawable(shown.get(i).loadIcon(getPackageManager()));
                cell.addView(iv, new LinearLayout.LayoutParams(dp(46), dp(46)));
                TextView tv = new TextView(dctx);
                tv.setText(shown.get(i).loadLabel(getPackageManager()));
                tv.setTextColor(Color.WHITE); tv.setTextSize(11);
                tv.setMaxLines(1); tv.setEllipsize(android.text.TextUtils.TruncateAt.END);
                tv.setGravity(Gravity.CENTER);
                cell.addView(tv);
                return cell;
            }
        };
        grid.setAdapter(adapter);
        grid.setOnItemClickListener((p, v, pos, id) -> launch(shown.get(pos).activityInfo.packageName));
        panel.addView(grid, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                shown.clear();
                String f = s.toString().toLowerCase();
                for (ResolveInfo r : apps)
                    if (r.loadLabel(getPackageManager()).toString().toLowerCase().contains(f)) shown.add(r);
                adapter.notifyDataSetChanged();
            }
            public void afterTextChanged(android.text.Editable s) {}
        });

        drawer = panel;
        WindowManager.LayoutParams p = params(dp(460), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL, dp(52));
        p.width = dp(760);
        p.flags &= ~WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        wm.addView(drawer, p);
    }

    private void hideDrawer() {
        if (drawer != null && wm != null) { try { wm.removeView(drawer); } catch (Exception ignored) {} }
        drawer = null;
    }

    private void removeViews() {
        hideDrawer();
        if (bar != null && wm != null) { try { wm.removeView(bar); } catch (Exception ignored) {} }
        bar = null; clock = null;
    }

    public void onDestroy() {
        handler.removeCallbacks(ticker);
        if (dm != null) dm.unregisterDisplayListener(listener);
        removeViews();
        super.onDestroy();
    }
}
