package com.strangerbond.realtime_object;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import android.graphics.Color;
import android.graphics.RectF;

import com.strangerbond.realtime_object.ml.SsdMobilenetV11Metadata1;

import org.tensorflow.lite.support.common.FileUtil;
import org.tensorflow.lite.support.image.ImageProcessor;
import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.support.image.ops.ResizeOp;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ObjectDetector {
    private SsdMobilenetV11Metadata1 model;
    private final ImageProcessor imageProcessor;
    private List<String> labels;
    
    private final int[] colors = {
            Color.BLUE, Color.GREEN, Color.RED, Color.CYAN, Color.GRAY, 
            Color.BLACK, Color.DKGRAY, Color.MAGENTA, Color.YELLOW, Color.RED
    };

    public ObjectDetector(Context context) {
        try {
            labels = FileUtil.loadLabels(context, "labels.txt");
            model = SsdMobilenetV11Metadata1.newInstance(context);
        } catch (IOException e) {
            Log.e("ObjectDetector", "Error loading model or labels", e);
            labels = new ArrayList<>();
        }
        imageProcessor = new ImageProcessor.Builder().add(new ResizeOp(300, 300, ResizeOp.ResizeMethod.BILINEAR)).build();
    }

    public List<DetectionResult> process(Bitmap bitmap) {
        List<DetectionResult> results = new ArrayList<>();
        if (model == null || bitmap == null) return results;

        TensorImage image = TensorImage.fromBitmap(bitmap);
        image = imageProcessor.process(image);

        SsdMobilenetV11Metadata1.Outputs outputs = model.process(image);
        
        float[] locations = outputs.getLocationsAsTensorBuffer().getFloatArray();
        float[] classes = outputs.getClassesAsTensorBuffer().getFloatArray();
        float[] scores = outputs.getScoresAsTensorBuffer().getFloatArray();

        int count = scores.length;

        for (int i = 0; i < count; i++) {
            float score = scores[i];
            if (score > 0.5f) {
                int x = i * 4;
                RectF boundingBox = new RectF(locations[x + 1], locations[x], locations[x + 3], locations[x + 2]);
                
                int classIndex = (int) classes[i];
                String label = labels.size() > classIndex ? labels.get(classIndex) : "Unknown";
                int color = colors[i % colors.length];

                results.add(new DetectionResult(label, score, boundingBox, System.currentTimeMillis(), color));
            }
        }

        return results;
    }

    public void close() {
        if (model != null) {
            model.close();
        }
    }
}
