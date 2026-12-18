package com.harsh.dsastreak;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

/** A small screen to confirm the install, check the numbers and reset if you need to. */
public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.reset_btn).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Streak.resetAll(MainActivity.this);
                StreakWidget.updateAll(MainActivity.this);
                refresh();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        ((TextView) findViewById(R.id.stat_current)).setText(String.valueOf(Streak.currentStreak(this)));
        ((TextView) findViewById(R.id.stat_best)).setText(String.valueOf(Streak.best(this)));
        ((TextView) findViewById(R.id.stat_total)).setText(String.valueOf(Streak.total(this)));
        ((TextView) findViewById(R.id.stat_today)).setText(Streak.isDoneToday(this) ? "Done \u2713" : "Not yet");
    }
}
