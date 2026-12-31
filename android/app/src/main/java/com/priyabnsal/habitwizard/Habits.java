package com.priyabnsal.habitwizard;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** One day of the data app.js saves. The rules here must match isDone() and setValue() in app.js. */
final class Habits {
    static final class Row {
        final String id, name, icon, unit, color;
        final boolean tick, done;
        final double value, target, step;

        Row(JSONObject habit, double value) {
            id = habit.optString("id");
            name = habit.optString("name");
            icon = habit.optString("icon", "✨");
            unit = habit.optString("unit");
            color = habit.optString("color", "#a3e635");
            tick = !"counter".equals(habit.optString("kind"));
            target = habit.optDouble("target", 1);
            step = habit.optDouble("step", 1);
            this.value = value;
            if (tick) done = value >= 1;
            else if (id.equals("calories")) done = value >= target * 0.7 && value <= target;
            else done = value >= target;
        }

        float progress() {
            if (tick) return done ? 1 : 0;
            return target > 0 ? (float) Math.min(1, value / target) : 0;
        }

        boolean over() {
            return id.equals("calories") && value > target;
        }

        String format(double number) {
            if (unit.equals("steps") || unit.equals("kcal")) return String.format(Locale.getDefault(), "%,d", Math.round(number));
            return number == Math.rint(number) ? String.valueOf((long) number) : String.format(Locale.getDefault(), "%.1f", number);
        }
    }

    final List<Row> rows = new ArrayList<>();
    final boolean written;
    final int done;
    /** Includes "write one line", like the ring in the app. */
    final int total;

    Habits(JSONObject state, String day) {
        JSONObject journal = state.optJSONObject("journal");
        written = journal != null && !journal.optString(day).trim().isEmpty();
        JSONObject entries = state.optJSONObject("entries");
        JSONObject today = entries == null ? null : entries.optJSONObject(day);
        JSONArray habits = state.optJSONArray("habits");
        int count = written ? 1 : 0;
        for (int i = 0; habits != null && i < habits.length(); i++) {
            JSONObject habit = habits.optJSONObject(i);
            if (habit == null) continue;
            Row row = new Row(habit, today == null ? 0 : today.optDouble(habit.optString("id"), 0));
            rows.add(row);
            if (row.done) count++;
        }
        done = count;
        total = rows.size() + 1;
    }

    /** Ticks, unticks or adds one step. Returns false if the habit no longer exists. */
    static boolean tap(JSONObject state, String id, String day) throws JSONException {
        for (Row row : new Habits(state, day).rows) {
            if (!row.id.equals(id)) continue;
            double next = row.tick ? (row.done ? 0 : 1) : Math.round((row.value + row.step) * 100) / 100.0;
            JSONObject entries = state.optJSONObject("entries");
            if (entries == null) state.put("entries", entries = new JSONObject());
            JSONObject today = entries.optJSONObject(day);
            if (today == null) entries.put(day, today = new JSONObject());
            today.put(id, next);
            return true;
        }
        return false;
    }
}
