package com.priyabnsal.habitwizard;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.RemoteViews;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.json.JSONObject;

/** The home screen widget. */
public final class HabitWidget extends AppWidgetProvider {
    static final String DAY = "day", ID = "id";

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        redraw(context);
    }

    @Override
    public void onDisabled(Context context) {
        context.getSystemService(AlarmManager.class).cancel(midnight(context));
    }

    static int[] ids(Context context) {
        return AppWidgetManager.getInstance(context).getAppWidgetIds(new ComponentName(context, HabitWidget.class));
    }

    static void redraw(Context context) {
        int[] ids = ids(context);
        if (ids.length == 0) return;
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        LocalDate today = LocalDate.now();
        JSONObject state = Store.state(context);
        for (int id : ids) manager.updateAppWidget(id, draw(context, id, state, today));
        manager.notifyAppWidgetViewDataChanged(ids, R.id.rows);
        long next = today.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() + 1000;
        context.getSystemService(AlarmManager.class).set(AlarmManager.RTC, next, midnight(context));
    }

    private static PendingIntent midnight(Context context) {
        Intent intent = new Intent(context, HabitWidget.class).setAction("midnight");
        return PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent open(Context context, String action) {
        Intent intent = new Intent(context, MainActivity.class).setAction(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static RemoteViews draw(Context context, int id, JSONObject state, LocalDate today) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget);
        Locale locale = Locale.getDefault();
        views.setTextViewText(R.id.weekday, today.format(DateTimeFormatter.ofPattern("EEEE", locale)));
        views.setTextViewText(R.id.date, today.format(DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "dMMMM"), locale)));
        views.setOnClickPendingIntent(R.id.header, open(context, Intent.ACTION_MAIN));

        int started = state == null ? View.GONE : View.VISIBLE;
        views.setViewVisibility(R.id.ring, started);
        views.setViewVisibility(R.id.rows, started);
        views.setViewVisibility(R.id.write, started);
        views.setViewVisibility(R.id.start, state == null ? View.VISIBLE : View.GONE);
        views.setOnClickPendingIntent(R.id.start, open(context, Intent.ACTION_MAIN));
        if (state == null) return views;

        Habits habits = new Habits(state, today.toString());
        views.setImageViewBitmap(R.id.ring, Rings.day(context, habits.done, habits.total));
        views.setContentDescription(R.id.header, context.getString(R.string.habits_done, habits.done, habits.total));

        // Only whether the line is written, never the words: anyone can see a home screen.
        views.setTextViewText(R.id.write, (habits.written ? "✓  " : "✍️  ") + context.getString(habits.written ? R.string.line_written : R.string.write_line));
        views.setTextColor(R.id.write, habits.written ? 0xFFA3E635 : 0xFFF4F6FF);
        views.setOnClickPendingIntent(R.id.write, open(context, MainActivity.WRITE));

        Intent rows = new Intent(context, HabitRows.class).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        rows.setData(Uri.parse(rows.toUri(Intent.URI_INTENT_SCHEME)));
        views.setRemoteAdapter(R.id.rows, rows);
        // Each row fills in which habit it is, so this one has to be mutable.
        int mutable = Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0;
        views.setPendingIntentTemplate(R.id.rows, PendingIntent.getBroadcast(
            context, 0, new Intent(context, TapReceiver.class), PendingIntent.FLAG_UPDATE_CURRENT | mutable));
        return views;
    }
}
