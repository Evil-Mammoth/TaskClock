package io.github.evilmammoth.taskclock;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.RemoteViews;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;
import org.json.JSONObject;

/**
 * Home screen widget: shows the 3 hottest tasks (most overdue first).
 * Reads the same data the app saves with Capacitor Preferences
 * (SharedPreferences "CapacitorStorage", key "taskclock.v2").
 * The time maths mirrors dueAt()/st() in www/index.html.
 */
public class SimmerWidget extends AppWidgetProvider {

    static final long DAY = 86400000L;
    static final int[] ROWS = { R.id.row1, R.id.row2, R.id.row3 };
    static final int[] NAMES = { R.id.name1, R.id.name2, R.id.name3 };
    static final int[] TIMES = { R.id.time1, R.id.time2, R.id.time3 };

    static class Item {
        String name; long elapsed; boolean over; int lvl; double r; boolean prio; String when = "";
        boolean hot() { return prio && (over || r >= 0.5); }
    }

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) mgr.updateAppWidget(id, build(ctx));
    }

    /** Called by the app after tasks change. */
    public static void refresh(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, SimmerWidget.class));
        for (int id : ids) mgr.updateAppWidget(id, build(ctx));
    }

    static RemoteViews build(Context ctx) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.simmer_widget);
        Intent open = new Intent(ctx, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(ctx, 0, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.widget_root, pi);

        List<Item> items = new ArrayList<>();
        boolean paused = false;
        try {
            SharedPreferences sp = ctx.getSharedPreferences("CapacitorStorage", Context.MODE_PRIVATE);
            String raw = sp.getString("taskclock.v2", null);
            if (raw != null) {
                JSONObject root = new JSONObject(raw);
                JSONObject cfg = root.optJSONObject("cfg");
                long pausedAt = cfg == null ? 0 : num(cfg, "pausedAt");
                paused = pausedAt > 0;
                JSONObject tasks = root.optJSONObject("tasks");
                if (tasks != null) {
                    Iterator<String> keys = tasks.keys();
                    while (keys.hasNext()) {
                        JSONObject t = tasks.optJSONObject(keys.next());
                        if (t == null) continue;
                        String freq = t.optString("freq", "daily");
                        if (freq.equals("oneoff") || num(t, "done") > 0 || num(t, "paused") > 0) continue;
                        long now = pausedAt > 0 ? pausedAt : System.currentTimeMillis();
                        if (num(t, "snooze") > now) continue;
                        long last = num(t, "last");
                        long due = dueAt(t, freq, last);
                        long step = freq.equals("weekly") ? 2 * DAY : freq.equals("monthly") ? 7 * DAY : DAY;
                        Item it = new Item();
                        it.name = t.optString("name", "");
                        it.prio = t.optBoolean("prio", false);
                        it.when = t.isNull("when") ? "" : t.optString("when", "");
                        it.elapsed = Math.max(0, now - last);
                        it.r = (double) it.elapsed / Math.max(1, due - last);
                        it.over = it.r >= 1;
                        it.lvl = it.over ? (int) Math.min(3, (now - due) / step) : -1;
                        items.add(it);
                    }
                }
            }
        } catch (Exception ignored) { }

        items.sort((a, b) -> {
            if (a.hot() != b.hot()) return a.hot() ? -1 : 1;
            if (a.over != b.over) return a.over ? -1 : 1;
            if (a.lvl != b.lvl) return b.lvl - a.lvl;
            return Double.compare(b.r, a.r);
        });

        int overCount = 0;
        for (Item it : items) if (it.over) overCount++;
        v.setTextViewText(R.id.status, paused ? "Burners off" : overCount > 0 ? overCount + " overdue" : items.isEmpty() ? "" : "All simmering");
        v.setViewVisibility(R.id.empty, items.isEmpty() ? View.VISIBLE : View.GONE);

        for (int i = 0; i < 3; i++) {
            if (i < items.size()) {
                Item it = items.get(i);
                v.setViewVisibility(ROWS[i], View.VISIBLE);
                v.setTextViewText(NAMES[i], (it.prio ? "\uD83D\uDD25 " : "") + (it.when.equals("am") ? "\u2600\uFE0F " : it.when.equals("pm") ? "\uD83C\uDF19 " : "") + it.name);
                v.setTextViewText(TIMES[i], dh(it.elapsed));
                v.setInt(ROWS[i], "setBackgroundResource", bg(it));
            } else {
                v.setViewVisibility(ROWS[i], View.GONE);
            }
        }
        return v;
    }

    static long num(JSONObject o, String k) {
        if (!o.has(k) || o.isNull(k)) return 0;
        return o.optLong(k, 0);
    }

    static int bg(Item it) {
        if (!it.over) return it.r < 0.5 ? R.drawable.widget_row_green : R.drawable.widget_row_lime;
        if (it.lvl <= 0) return R.drawable.widget_row_yellow;
        if (it.lvl == 1) return R.drawable.widget_row_orange;
        return R.drawable.widget_row_red;
    }

    static String dh(long ms) {
        long m = ms / 60000, d = m / 1440, h = (m % 1440) / 60;
        return d + "d " + (h < 10 ? "0" : "") + h + "h";
    }

    static long dueAt(JSONObject t, String freq, long last) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(last);
        if (freq.equals("daily")) {
            long every = Math.max(1, num(t, "every"));
            return last + every * DAY;
        }
        if (freq.equals("monthly")) {
            int md = (int) num(t, "monthDay");
            if (md <= 0) {
                int day = c.get(Calendar.DAY_OF_MONTH);
                c.set(Calendar.DAY_OF_MONTH, 1);
                c.add(Calendar.MONTH, 1);
                c.set(Calendar.DAY_OF_MONTH, Math.min(day, c.getActualMaximum(Calendar.DAY_OF_MONTH)));
                return c.getTimeInMillis();
            }
            Calendar m = Calendar.getInstance();
            m.clear();
            m.set(c.get(Calendar.YEAR), c.get(Calendar.MONTH), 1);
            for (int i = 0; i < 3; i++) {
                Calendar e = (Calendar) m.clone();
                e.set(Calendar.DAY_OF_MONTH, Math.min(md, m.getActualMaximum(Calendar.DAY_OF_MONTH)));
                e.add(Calendar.DAY_OF_MONTH, 1);
                if (e.getTimeInMillis() > last + DAY) return e.getTimeInMillis();
                m.add(Calendar.MONTH, 1);
            }
            return last + 30 * DAY;
        }
        // weekly
        if (!t.has("weekday") || t.isNull("weekday")) return last + 7 * DAY;
        int wd = t.optInt("weekday", 0); // 0 = Sunday, like JavaScript
        int today = c.get(Calendar.DAY_OF_WEEK) - 1;
        int n = (wd - today + 7) % 7;
        if (n == 0) n = 7;
        Calendar e = Calendar.getInstance();
        e.clear();
        e.set(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        e.add(Calendar.DAY_OF_MONTH, n + 1);
        return e.getTimeInMillis();
    }
}
