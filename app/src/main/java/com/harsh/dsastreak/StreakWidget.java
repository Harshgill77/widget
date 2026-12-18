package com.harsh.dsastreak;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

public class StreakWidget extends AppWidgetProvider {

    public static final String ACTION_TICK = "com.harsh.dsastreak.ACTION_TICK";

    /**
     * Where the LeetCode button goes. If the LeetCode app is installed and has verified this
     * domain, Android opens the app; otherwise it opens in the browser. Change the path here
     * if you'd rather land on, say, the daily question or your own list.
     */
    private static final String LEETCODE_URL = "https://leetcode.com/problemset/";

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            render(ctx, mgr, id);
        }
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        String action = intent.getAction();
        if (ACTION_TICK.equals(action)) {
            Streak.toggleToday(ctx);
            updateAll(ctx);
        } else if (Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_BOOT_COMPLETED.equals(action)) {
            // Midnight rollover, clock change or reboot: redraw so the tick resets.
            updateAll(ctx);
        }
    }

    public static void updateAll(Context ctx) {
        AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
        int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, StreakWidget.class));
        for (int id : ids) {
            render(ctx, mgr, id);
        }
    }

    private static void render(Context ctx, AppWidgetManager mgr, int widgetId) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_2x2);

        int streak = Streak.currentStreak(ctx);
        boolean done = Streak.isDoneToday(ctx);

        v.setTextViewText(R.id.streak_count, String.valueOf(streak));
        v.setTextViewText(R.id.streak_label, streak == 1 ? "DAY STREAK" : "DAY STREAK");

        v.setTextViewText(R.id.tick_btn, done ? "\u2713  DONE" : "MARK DONE");
        v.setInt(R.id.tick_btn, "setBackgroundResource",
                done ? R.drawable.bg_tick_done : R.drawable.bg_tick_todo);
        v.setTextColor(R.id.tick_btn, done ? 0xFF0D1117 : 0xFFE6EDF3);

        // Dim the flame when today isn't done yet.
        v.setTextColor(R.id.streak_count, done ? 0xFFFF8A3D : 0xFF8B949E);

        Intent tick = new Intent(ctx, StreakWidget.class).setAction(ACTION_TICK);
        v.setOnClickPendingIntent(R.id.tick_btn, PendingIntent.getBroadcast(
                ctx, 0, tick,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        Intent leetcode = new Intent(Intent.ACTION_VIEW, Uri.parse(LEETCODE_URL))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        v.setOnClickPendingIntent(R.id.lc_btn, PendingIntent.getActivity(
                ctx, 1, leetcode,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        mgr.updateAppWidget(widgetId, v);
    }
}
