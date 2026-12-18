package com.harsh.dsastreak;

import android.content.Context;
import android.content.SharedPreferences;

import java.time.LocalDate;

/** All streak state lives here. Stored locally in SharedPreferences, nothing leaves the phone. */
public final class Streak {

    private static final String PREFS = "dsa_streak";
    private static final String K_LAST = "last_done_day";   // epoch day of the last completed day
    private static final String K_STREAK = "streak";
    private static final String K_BEST = "best";
    private static final String K_TOTAL = "total";

    private Streak() {}

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static long today() {
        return LocalDate.now().toEpochDay();
    }

    public static boolean isDoneToday(Context c) {
        return prefs(c).getLong(K_LAST, -1L) == today();
    }

    /**
     * The streak as it should be shown right now. If the last tick was before yesterday the
     * streak is broken, so we display 0 without touching what is stored.
     */
    public static int currentStreak(Context c) {
        SharedPreferences p = prefs(c);
        long last = p.getLong(K_LAST, -1L);
        long t = today();
        if (last == t || last == t - 1) {
            return p.getInt(K_STREAK, 0);
        }
        return 0;
    }

    public static int best(Context c) {
        return prefs(c).getInt(K_BEST, 0);
    }

    public static int total(Context c) {
        return prefs(c).getInt(K_TOTAL, 0);
    }

    /** Tap once to mark today done; tap again the same day to undo it. */
    public static void toggleToday(Context c) {
        SharedPreferences p = prefs(c);
        SharedPreferences.Editor e = p.edit();
        long t = today();
        long last = p.getLong(K_LAST, -1L);

        if (last == t) {
            // Undo today's tick.
            int s = Math.max(0, p.getInt(K_STREAK, 0) - 1);
            e.putInt(K_STREAK, s);
            e.putLong(K_LAST, s > 0 ? t - 1 : -1L);
            e.putInt(K_TOTAL, Math.max(0, p.getInt(K_TOTAL, 0) - 1));
        } else {
            // Continue the streak if yesterday was done, otherwise start a fresh one.
            int s = (last == t - 1) ? p.getInt(K_STREAK, 0) + 1 : 1;
            e.putInt(K_STREAK, s);
            e.putLong(K_LAST, t);
            e.putInt(K_TOTAL, p.getInt(K_TOTAL, 0) + 1);
            if (s > p.getInt(K_BEST, 0)) {
                e.putInt(K_BEST, s);
            }
        }
        e.apply();
    }

    public static void resetAll(Context c) {
        prefs(c).edit().clear().apply();
    }
}
