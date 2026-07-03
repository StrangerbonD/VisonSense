package com.strangerbond.realtime_object;

import android.graphics.RectF;

public class DetectionResult {
    private final String label;
    private final float confidence;
    private final RectF boundingBox;
    private final long timestamp;
    private final int color;

    public DetectionResult(String label, float confidence, RectF boundingBox, long timestamp, int color) {
        this.label = label;
        this.confidence = confidence;
        this.boundingBox = boundingBox;
        this.timestamp = timestamp;
        this.color = color;
    }

    public String getLabel() { return label; }
    public float getConfidence() { return confidence; }
    public RectF getBoundingBox() { return boundingBox; }
    public long getTimestamp() { return timestamp; }
    public int getColor() { return color; }
}
