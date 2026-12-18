package com.harsh.dsastreak;

import android.content.Context;
import android.content.SharedPreferences;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Every completed day is remembered, not just the latest one, so the calendar can draw
 * history and the streak can be recomputed from scratch. Stored on-device only.
 */
public final class Streak {

    private static final String PREFS = "dsa_streak";
    private static final String K_DAYS = "done_days";

    // Keys from the first version, read once and then left alone.
    private static final String K_OLD_LAST = "last_done_day";
    private static final String K_OLD_STREAK = "streak";
    private static final String K_MIGRATED = "migrated_v2";

    private Streak() {}

    private static SharedPreferences prefs(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        migrateIfNeeded(p);
        return p;
    }

    /** Carries a streak saved by the first version into the new day-by-day store. */
    private static void migrateIfNeeded(SharedPreferences p) {
        if (p.getBoolean(K_MIGRATED, false)) return;
        Set<String> days = new HashSet<>();
        long last = p.getLong(K_OLD_LAST, -1L);
        int streak = p.getInt(K_OLD_STREAK, 0);
        for (int i = 0; i < streak && (last - i) >= 0; i++) {
            days.add(Long.toString(last - i));
        }
        p.edit().putStringSet(K_DAYS, days).putBoolean(K_MIGRATED, true).apply();
    }

    /** Always returns a private copy - the set handed out by SharedPreferences must not be edited. */
    private static Set<String> rawDays(Context c) {
        Set<String> stored = prefs(c).getStringSet(K_DAYS, null);
        return stored == null ? new HashSet<String>() : new HashSet<>(stored);
    }

    public static boolean isDone(Context c, LocalDate day) {
        return rawDays(c).contains(Long.toString(day.toEpochDay()));
    }

    public static boolean isDoneToday(Context c) {
        return isDone(c, LocalDate.now());
    }

    /** Marks a day done, or clears it if it already was. Future days are ignored. */
    public static void toggle(Context c, LocalDate day) {
        if (day.isAfter(LocalDate.now())) return;
        Set<String> days = rawDays(c);
        String key = Long.toString(day.toEpochDay());
        if (!days.remove(key)) {
            days.add(key);
        }
        prefs(c).edit().putStringSet(K_DAYS, days).apply();
    }

    public static void toggleToday(Context c) {
        toggle(c, LocalDate.now());
    }

    /**
     * Consecutive days ending today, or ending yesterday if today isn't ticked yet - so the
     * streak doesn't appear broken just because the day isn't over.
     */
    public static int currentStreak(Context c) {
        Set<String> days = rawDays(c);
        long today = LocalDate.now().toEpochDay();
        long end;
        if (days.contains(Long.toString(today))) {
            end = today;
        } else if (days.contains(Long.toString(today - 1))) {
            end = today - 1;
        } else {
            return 0;
        }
        int n = 0;
        while (days.contains(Long.toString(end - n))) {
            n++;
        }
        return n;
    }

    /** Longest run ever, recomputed from the history so undoing a day corrects it. */
    public static int best(Context c) {
        List<Long> all = sortedDays(c);
        int best = 0, run = 0;
        Long previous = null;
        for (Long d : all) {
            run = (previous != null && d == previous + 1) ? run + 1 : 1;
            if (run > best) best = run;
            previous = d;
        }
        return best;
    }

    public static int total(Context c) {
        return rawDays(c).size();
    }

    private static List<Long> sortedDays(Context c) {
        List<Long> all = new ArrayList<>();
        for (String s : rawDays(c)) {
            try {
                all.add(Long.parseLong(s));
            } catch (NumberFormatException ignored) {
                // A corrupted entry shouldn't take the whole calendar down.
            }
        }
        Collections.sort(all);
        return all;
    }

    public static void resetAll(Context c) {
        prefs(c).edit().clear().putBoolean(K_MIGRATED, true).apply();
    }
}
