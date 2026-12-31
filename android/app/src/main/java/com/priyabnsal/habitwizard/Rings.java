package com.priyabnsal.habitwizard;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/** Draws the progress rings. */
final class Rings {
    private static final int INK = 0xFF101604, TRACK = 0x26FFFFFF, TEXT = 0xFFF4F6FF;

    private Rings() {}

    static int color(String hex) {
        try {
            return Color.parseColor(hex);
        } catch (IllegalArgumentException invalid) {
            return 0xFFA3E635;
        }
    }

    private static Bitmap ring(Context context, int dp, float stroke, float progress, int color) {
        float density = context.getResources().getDisplayMetrics().density;
        int size = Math.round(dp * density);
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(stroke * density);
        float edge = stroke * density / 2 + density;
        RectF box = new RectF(edge, edge, size - edge, size - edge);
        paint.setColor(TRACK);
        canvas.drawOval(box, paint);
        paint.setColor(color);
        if (progress > 0) canvas.drawArc(box, -90, 360 * progress, false, paint);
        return bitmap;
    }

    static Bitmap day(Context context, int done, int total) {
        Bitmap bitmap = ring(context, 52, 5, total == 0 ? 0 : (float) done / total, done == total ? 0xFFFACC15 : 0xFFA3E635);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(TEXT);
        paint.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        paint.setTextAlign(Paint.Align.CENTER);
        String text = done + "/" + total;
        paint.setTextSize(bitmap.getWidth() * (text.length() > 4 ? 0.22f : 0.29f));
        float middle = bitmap.getWidth() / 2f;
        new Canvas(bitmap).drawText(text, middle, middle - (paint.ascent() + paint.descent()) / 2, paint);
        return bitmap;
    }

    static Bitmap habit(Context context, Habits.Row row) {
        int color = row.over() ? 0xFFFDA4AF : color(row.color);
        Bitmap bitmap = ring(context, 38, 3.5f, row.progress(), color);
        if (row.tick && !row.done) return bitmap;
        Canvas canvas = new Canvas(bitmap);
        float size = bitmap.getWidth(), middle = size / 2;
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        if (row.tick) {
            paint.setColor(color);
            canvas.drawCircle(middle, middle, middle - size / 38, paint);
        }
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(size * (row.tick ? 0.085f : 0.06f));
        paint.setColor(row.tick ? INK : TEXT);
        Path path = new Path();
        if (row.tick) {
            path.moveTo(size * 0.31f, size * 0.52f);
            path.lineTo(size * 0.44f, size * 0.65f);
            path.lineTo(size * 0.69f, size * 0.37f);
        } else {
            path.moveTo(middle, size * 0.35f);
            path.lineTo(middle, size * 0.65f);
            path.moveTo(size * 0.35f, middle);
            path.lineTo(size * 0.65f, middle);
        }
        canvas.drawPath(path, paint);
        return bitmap;
    }
}
