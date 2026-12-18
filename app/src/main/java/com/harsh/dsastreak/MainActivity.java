package com.harsh.dsastreak;

import android.app.Activity;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

/** The full calendar: a month of dots you can tap, with the stats underneath. */
public class MainActivity extends Activity {

    private static final String[] WEEKDAYS = {"S", "M", "T", "W", "T", "F", "S"};

    private static final int ORANGE = 0xFFFF8A3D;
    private static final int TEXT_ON_DONE = 0xFF0D1117;
    private static final int TEXT_NORMAL = 0xFFC9D1D9;
    private static final int TEXT_FADED = 0xFF484F58;

    private YearMonth month = YearMonth.now();
    private LinearLayout grid;
    private TextView monthLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        grid = findViewById(R.id.calendar_grid);
        monthLabel = findViewById(R.id.month_label);

        buildWeekdayHeader();

        findViewById(R.id.prev_month).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                month = month.minusMonths(1);
                renderMonth(true);
            }
        });
        findViewById(R.id.next_month).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                month = month.plusMonths(1);
                renderMonth(true);
            }
        });
        findViewById(R.id.reset_btn).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Streak.resetAll(MainActivity.this);
                StreakWidget.updateAll(MainActivity.this);
                renderMonth(true);
                refreshStats();
            }
        });

        renderMonth(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Coming back from the widget: repaint without replaying the animation.
        renderMonth(false);
        refreshStats();
    }

    private int dp(float value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private void buildWeekdayHeader() {
        LinearLayout header = findViewById(R.id.weekday_header);
        header.removeAllViews();
        for (String name : WEEKDAYS) {
            TextView t = new TextView(this);
            t.setText(name);
            t.setGravity(Gravity.CENTER);
            t.setTextSize(11);
            t.setTextColor(0xFF6E7681);
            t.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            header.addView(t);
        }
    }

    private void renderMonth(boolean animate) {
        monthLabel.setText(month.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault())
                + " " + month.getYear());

        grid.removeAllViews();

        LocalDate firstOfMonth = month.atDay(1);
        int lead = firstOfMonth.getDayOfWeek().getValue() % 7; // week starts on Sunday
        int daysInMonth = month.lengthOfMonth();
        int rows = (int) Math.ceil((lead + daysInMonth) / 7.0);

        int animated = 0;
        for (int row = 0; row < rows; row++) {
            LinearLayout rowView = new LinearLayout(this);
            rowView.setOrientation(LinearLayout.HORIZONTAL);
            rowView.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            for (int col = 0; col < 7; col++) {
                int index = row * 7 + col;
                int dayNumber = index - lead + 1;

                TextView cell = new TextView(this);
                LinearLayout.LayoutParams lp =
                        new LinearLayout.LayoutParams(0, dp(38), 1f);
                lp.setMargins(dp(3), dp(3), dp(3), dp(3));
                cell.setLayoutParams(lp);
                cell.setGravity(Gravity.CENTER);
                cell.setTextSize(13);

                if (dayNumber >= 1 && dayNumber <= daysInMonth) {
                    final LocalDate day = month.atDay(dayNumber);
                    cell.setText(String.valueOf(dayNumber));
                    paintCell(cell, day);

                    if (!day.isAfter(LocalDate.now())) {
                        cell.setOnClickListener(new View.OnClickListener() {
                            @Override public void onClick(View v) {
                                Streak.toggle(MainActivity.this, day);
                                paintCell((TextView) v, day);
                                popCell(v);
                                refreshStats();
                                StreakWidget.updateAll(MainActivity.this);
                            }
                        });
                    }

                    if (animate) {
                        cell.setAlpha(0f);
                        cell.setScaleX(0.3f);
                        cell.setScaleY(0.3f);
                        cell.animate()
                                .alpha(1f).scaleX(1f).scaleY(1f)
                                .setStartDelay(animated * 14L)
                                .setDuration(300)
                                .setInterpolator(new OvershootInterpolator(1.4f))
                                .start();
                        animated++;
                    }
                } else {
                    cell.setText("");
                }

                rowView.addView(cell);
            }
            grid.addView(rowView);
        }
    }

    /** Filled for a done day, ringed for today, flat otherwise. */
    private void paintCell(TextView cell, LocalDate day) {
        boolean done = Streak.isDone(this, day);
        boolean isToday = day.equals(LocalDate.now());
        boolean future = day.isAfter(LocalDate.now());

        if (done) {
            cell.setBackgroundResource(R.drawable.cal_done);
            cell.setTextColor(TEXT_ON_DONE);
        } else if (isToday) {
            cell.setBackgroundResource(R.drawable.cal_today);
            cell.setTextColor(ORANGE);
        } else {
            cell.setBackgroundResource(R.drawable.cal_empty);
            cell.setTextColor(future ? TEXT_FADED : TEXT_NORMAL);
        }
    }

    /** A quick squash-and-back so a tap feels like it landed. */
    private void popCell(View v) {
        v.animate().cancel();
        v.setScaleX(1f);
        v.setScaleY(1f);
        v.animate().scaleX(1.3f).scaleY(1.3f).setDuration(110)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override public void run() {
                        v.animate().scaleX(1f).scaleY(1f).setDuration(140)
                                .setInterpolator(new OvershootInterpolator(2.5f)).start();
                    }
                }).start();
    }

    private void refreshStats() {
        ((TextView) findViewById(R.id.stat_current)).setText(String.valueOf(Streak.currentStreak(this)));
        ((TextView) findViewById(R.id.stat_best)).setText(String.valueOf(Streak.best(this)));
        ((TextView) findViewById(R.id.stat_total)).setText(String.valueOf(Streak.total(this)));
    }
}
