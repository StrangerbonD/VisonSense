package com.strangerbond.realtime_object;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class OverlayView extends View {
    private List<DetectionResult> results = new ArrayList<>();
    private final Paint paint = new Paint();

    public OverlayView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    private int imageWidth = 1;
    private int imageHeight = 1;
    private boolean isFrontCamera = false;

    public void setResults(List<DetectionResult> results, int imageWidth, int imageHeight, boolean isFrontCamera) {
        this.results = results;
        this.imageWidth = Math.max(1, imageWidth);
        this.imageHeight = Math.max(1, imageHeight);
        this.isFrontCamera = isFrontCamera;
        postInvalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int h = getHeight();
        int w = getWidth();

        paint.setTextSize(h / 30f);
        paint.setStrokeWidth(h / 120f);

        float scale = Math.max((float) w / imageWidth, (float) h / imageHeight);
        float scaledImageWidth = imageWidth * scale;
        float scaledImageHeight = imageHeight * scale;
        float offsetX = (w - scaledImageWidth) / 2f;
        float offsetY = (h - scaledImageHeight) / 2f;

        for (DetectionResult result : results) {
            paint.setColor(result.getColor());
            
            RectF box = result.getBoundingBox();
            
            float left = box.left * scaledImageWidth + offsetX;
            float top = box.top * scaledImageHeight + offsetY;
            float right = box.right * scaledImageWidth + offsetX;
            float bottom = box.bottom * scaledImageHeight + offsetY;

            if (isFrontCamera) {
                float flippedLeft = w - right;
                float flippedRight = w - left;
                left = flippedLeft;
                right = flippedRight;
            }

            paint.setStyle(Paint.Style.STROKE);
            canvas.drawRect(left, top, right, bottom, paint);

            paint.setStyle(Paint.Style.FILL);
            canvas.drawText(result.getLabel() + " " + (int)(result.getConfidence() * 100) + "%", left, top - 10, paint);
        }
    }
}
