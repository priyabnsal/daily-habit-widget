package com.priyabnsal.habitwizard;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import java.time.LocalDate;

/** A tap on a habit in the widget. */
public final class TapReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String id = intent.getStringExtra(HabitWidget.ID), day = intent.getStringExtra(HabitWidget.DAY);
        // A widget still showing yesterday is only brought up to date.
        if (id != null && LocalDate.now().toString().equals(day)) {
            if (!Store.tap(context, id, day)) Toast.makeText(context, R.string.save_failed, Toast.LENGTH_LONG).show();
            MainActivity.refresh();
        }
        HabitWidget.redraw(context);
    }
}
