package com.priyabnsal.habitwizard;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.webkit.JavascriptInterface;
import android.webkit.JsResult;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;

/** Shows the website's own files, and saves where the widget can read. */
public final class MainActivity extends Activity {
    static final String WRITE = "write";
    private static final String HOME = "file:///android_asset/index.html";
    private static final int EXPORT = 1, IMPORT = 2;
    private static WeakReference<MainActivity> current = new WeakReference<>(null);

    private WebView web;
    private boolean ready, write;
    private String exporting;
    private ValueCallback<Uri[]> picking;

    /** Shows a change made in the widget while the app is open. */
    static void refresh() {
        MainActivity activity = current.get();
        if (activity != null) activity.run("refreshHabits()");
    }

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        current = new WeakReference<>(this);
        write = saved == null && WRITE.equals(getIntent().getAction());
        web = new WebView(this);
        web.setBackgroundColor(getColor(R.color.night));
        web.getSettings().setJavaScriptEnabled(true);
        web.addJavascriptInterface(new Bridge(), "HabitWizardApp");
        web.setWebViewClient(new Pages());
        web.setWebChromeClient(new Dialogs());
        FrameLayout frame = new FrameLayout(this);
        frame.addView(web);
        if (Build.VERSION.SDK_INT >= 30) frame.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets edges = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            view.setPadding(edges.left, edges.top, edges.right, edges.bottom);
            return WindowInsets.CONSUMED;
        });
        setContentView(frame);
        web.loadUrl(HOME);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        write = WRITE.equals(intent.getAction());
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
        show();
    }

    @Override
    protected void onPause() {
        web.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (current.get() == this) current.clear();
        ready = false;
        web.destroy();
        super.onDestroy();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (!ready) super.onBackPressed();
        else web.evaluateJavascript("closeDialog()", closed -> { if (!"true".equals(closed)) super.onBackPressed(); });
    }

    private void run(String script) {
        if (ready) web.evaluateJavascript(script, null);
    }

    private void show() {
        if (!ready) return;
        run("refreshHabits()");
        if (!write) return;
        write = false;
        web.requestFocus();
        web.evaluateJavascript("writeToday()", done -> getSystemService(InputMethodManager.class).showSoftInput(web, 0));
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        Uri file = result == RESULT_OK && data != null ? data.getData() : null;
        if (request == IMPORT && picking != null) {
            picking.onReceiveValue(file == null ? null : new Uri[] { file });
            picking = null;
        }
        if (request == EXPORT && file != null) {
            boolean saved = false;
            // Null if Android closed the app while the file was being chosen.
            if (exporting != null) try (OutputStream out = getContentResolver().openOutputStream(file, "wt")) {
                if (out != null) {
                    out.write(exporting.getBytes(StandardCharsets.UTF_8));
                    saved = true;
                }
            } catch (IOException | SecurityException failed) {
                saved = false;
            }
            exporting = null;
            Toast.makeText(this, saved ? R.string.exported : R.string.export_failed, Toast.LENGTH_LONG).show();
        }
    }

    /** What app.js can ask the phone to do. Only the app's own files are ever loaded, so nothing else can reach it. */
    private final class Bridge {
        @JavascriptInterface
        public String load() {
            return Store.read(MainActivity.this);
        }

        @JavascriptInterface
        public void save(String json) {
            boolean saved = Store.write(MainActivity.this, json);
            runOnUiThread(() -> {
                if (!saved) Toast.makeText(MainActivity.this, R.string.save_failed, Toast.LENGTH_LONG).show();
                HabitWidget.redraw(MainActivity.this);
            });
        }

        @JavascriptInterface
        public void export(String json, String name) {
            runOnUiThread(() -> {
                exporting = json;
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/json").putExtra(Intent.EXTRA_TITLE, name);
                try {
                    startActivityForResult(intent, EXPORT);
                } catch (ActivityNotFoundException missing) {
                    Toast.makeText(MainActivity.this, R.string.export_failed, Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public boolean canAddWidget() {
            return AppWidgetManager.getInstance(MainActivity.this).isRequestPinAppWidgetSupported();
        }

        @JavascriptInterface
        public boolean hasWidget() {
            return HabitWidget.ids(MainActivity.this).length > 0;
        }

        @JavascriptInterface
        public void addWidget() {
            runOnUiThread(() -> AppWidgetManager.getInstance(MainActivity.this)
                .requestPinAppWidget(new ComponentName(MainActivity.this, HabitWidget.class), null, null));
        }
    }

    private final class Pages extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri link = request.getUrl();
            if ("https".equals(link.getScheme())) try {
                startActivity(new Intent(Intent.ACTION_VIEW, link));
            } catch (ActivityNotFoundException missing) {
                Toast.makeText(MainActivity.this, R.string.no_browser, Toast.LENGTH_LONG).show();
            }
            return true;
        }

        @Override
        public void onPageFinished(WebView view, String url) {
            ready = true;
            show();
        }
    }

    private final class Dialogs extends WebChromeClient {
        private boolean ask(String message, JsResult result, boolean cancel) {
            AlertDialog.Builder dialog = new AlertDialog.Builder(MainActivity.this).setMessage(message)
                .setPositiveButton(android.R.string.ok, (d, button) -> result.confirm())
                .setOnCancelListener(d -> result.cancel());
            if (cancel) dialog.setNegativeButton(android.R.string.cancel, (d, button) -> result.cancel());
            dialog.show();
            return true;
        }

        @Override
        public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
            return ask(message, result, true);
        }

        @Override
        public boolean onJsAlert(WebView view, String url, String message, JsResult result) {
            return ask(message, result, false);
        }

        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
            if (picking != null) picking.onReceiveValue(null);
            picking = callback;
            try {
                // Any type, because some file apps do not recognise .json.
                startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), IMPORT);
            } catch (ActivityNotFoundException missing) {
                picking = null;
                return false;
            }
            return true;
        }
    }
}
