package com.harsh.dsastreak;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

import java.time.LocalDate;

public class StreakWidget extends AppWidgetProvider {

    public static final String ACTION_TICK = "com.harsh.dsastreak.ACTION_TICK";

    /**
     * Where the LeetCode button goes. If the LeetCode app is installed and has verified this
     * domain, Android opens the app; otherwise it opens in the browser.
     */
    private static final String LEETCODE_URL = "https://leetcode.com/problemset/";

    /** Oldest day on the left, today on the far right. */
    private static final int[] DOT_IDS = {
            R.id.dot_0, R.id.dot_1, R.id.dot_2, R.id.dot_3, R.id.dot_4, R.id.dot_5, R.id.dot_6,
            R.id.dot_7, R.id.dot_8, R.id.dot_9, R.id.dot_10, R.id.dot_11, R.id.dot_12, R.id.dot_13
    };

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
            // Midnight rollover, clock change or reboot: redraw so the dots shift along.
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
        boolean doneToday = Streak.isDoneToday(ctx);

        v.setTextViewText(R.id.streak_count, String.valueOf(streak));
        v.setTextColor(R.id.streak_count, doneToday ? 0xFFFF8A3D : 0xFF8B949E);

        v.setTextViewText(R.id.tick_btn, doneToday ? "\u2713  DONE" : "MARK DONE");
        v.setInt(R.id.tick_btn, "setBackgroundResource",
                doneToday ? R.drawable.bg_tick_done : R.drawable.bg_tick_todo);
        v.setTextColor(R.id.tick_btn, doneToday ? 0xFF0D1117 : 0xFFE6EDF3);

        // Last 14 days, ending with today on the right.
        LocalDate today = LocalDate.now();
        for (int i = 0; i < DOT_IDS.length; i++) {
            LocalDate day = today.minusDays(DOT_IDS.length - 1 - i);
            int drawable;
            if (Streak.isDone(ctx, day)) {
                drawable = R.drawable.dot_done;
            } else if (day.equals(today)) {
                drawable = R.drawable.dot_today;
            } else {
                drawable = R.drawable.dot_empty;
            }
            v.setInt(DOT_IDS[i], "setBackgroundResource", drawable);
        }

        Intent tick = new Intent(ctx, StreakWidget.class).setAction(ACTION_TICK);
        v.setOnClickPendingIntent(R.id.tick_btn, PendingIntent.getBroadcast(
                ctx, 0, tick,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        Intent leetcode = new Intent(Intent.ACTION_VIEW, Uri.parse(LEETCODE_URL))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        v.setOnClickPendingIntent(R.id.lc_btn, PendingIntent.getActivity(
                ctx, 1, leetcode,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        // Tapping the streak number or the dots opens the full calendar.
        Intent open = new Intent(ctx, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        v.setOnClickPendingIntent(R.id.streak_count, PendingIntent.getActivity(
                ctx, 2, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));

        mgr.updateAppWidget(widgetId, v);
    }
}
