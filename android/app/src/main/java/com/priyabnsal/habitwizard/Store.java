package com.priyabnsal.habitwizard;

import android.content.Context;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.json.JSONException;
import org.json.JSONObject;

/** The one copy of the data, shared by the app and the widget. */
final class Store {
    private Store() {}

    private static AtomicFile file(Context context) {
        return new AtomicFile(new File(context.getFilesDir(), "habits.json"));
    }

    static synchronized String read(Context context) {
        try {
            return new String(file(context).readFully(), StandardCharsets.UTF_8);
        } catch (IOException missing) {
            return "";
        }
    }

    static synchronized boolean write(Context context, String json) {
        AtomicFile file = file(context);
        FileOutputStream out = null;
        try {
            out = file.startWrite();
            out.write(json.getBytes(StandardCharsets.UTF_8));
            file.finishWrite(out);
            return true;
        } catch (IOException failed) {
            if (out != null) file.failWrite(out);
            return false;
        }
    }

    /** Null until the app has been opened once. */
    static JSONObject state(Context context) {
        try {
            return new JSONObject(read(context));
        } catch (JSONException empty) {
            return null;
        }
    }

    static synchronized boolean tap(Context context, String id, String day) {
        JSONObject state = state(context);
        try {
            return state == null || !Habits.tap(state, id, day) || write(context, state.toString());
        } catch (JSONException impossible) {
            return false;
        }
    }
}
