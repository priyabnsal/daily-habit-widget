package com.priyabnsal.habitwizard;

import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONObject;

/** The scrolling list of habits in the widget. */
public final class HabitRows extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext());
    }

    private static final class Factory implements RemoteViewsFactory {
        private final Context context;
        private List<Habits.Row> rows = new ArrayList<>();
        private String day = "";

        Factory(Context context) {
            this.context = context;
        }

        @Override
        public void onDataSetChanged() {
            JSONObject state = Store.state(context);
            day = LocalDate.now().toString();
            rows = state == null ? new ArrayList<>() : new Habits(state, day).rows;
        }

        @Override
        public RemoteViews getViewAt(int position) {
            RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_row);
            if (position >= rows.size()) return views;
            Habits.Row row = rows.get(position);
            views.setTextViewText(R.id.icon, row.icon);
            views.setTextViewText(R.id.name, row.name);
            String amount = row.tick ? context.getString(row.done ? R.string.done : R.string.not_done)
                : context.getString(R.string.amount, row.format(row.value), row.format(row.target), row.unit).trim();
            views.setTextViewText(R.id.amount, amount);
            views.setTextColor(R.id.amount, row.over() ? 0xFFFDA4AF : row.done ? Rings.color(row.color) : 0xFFA7B0CC);
            views.setImageViewBitmap(R.id.mark, Rings.habit(context, row));
            views.setContentDescription(R.id.row, row.tick
                ? context.getString(row.done ? R.string.tick_done : R.string.tick_empty, row.name)
                : context.getString(R.string.counter_add, row.name, amount, row.format(row.step)));
            views.setOnClickFillInIntent(R.id.row, new Intent().putExtra(HabitWidget.ID, row.id).putExtra(HabitWidget.DAY, day));
            return views;
        }

        @Override
        public RemoteViews getLoadingView() {
            return new RemoteViews(context.getPackageName(), R.layout.widget_row);
        }

        @Override public void onCreate() {}
        @Override public void onDestroy() {}
        @Override public int getCount() { return rows.size(); }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int position) { return position < rows.size() ? rows.get(position).id.hashCode() : position; }
        @Override public boolean hasStableIds() { return true; }
    }
}
