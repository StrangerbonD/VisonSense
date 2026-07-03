package com.strangerbond.realtime_object;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.annotation.SuppressLint;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.common.util.concurrent.ListenableFuture;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_PERMISSIONS = 101;
    private static final String[] REQUIRED_PERMISSIONS = new String[]{Manifest.permission.CAMERA};

    private PreviewView viewFinder;
    private OverlayView overlayView;
    private TextView tvFps, tvInferenceTime, tvTotalDetections, tvUniqueObjects;

    private DetectionAdapter adapter;
    private ObjectDetector objectDetector;
    private ExecutorService cameraExecutor;
    private int lensFacing = CameraSelector.LENS_FACING_BACK;

    private int frameCount = 0;
    private long lastFpsTime = 0;
    private int totalDetections = 0;
    private final Set<String> uniqueObjects = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewFinder = findViewById(R.id.viewFinder);
        overlayView = findViewById(R.id.overlayView);
        tvFps = findViewById(R.id.tvFps);
        tvInferenceTime = findViewById(R.id.tvInferenceTime);
        tvTotalDetections = findViewById(R.id.tvTotalDetections);
        tvUniqueObjects = findViewById(R.id.tvUniqueObjects);
        RecyclerView rvDetections = findViewById(R.id.rvDetections);

        Button btnExit = findViewById(R.id.btnExit);
        btnExit.setOnClickListener(v -> finish());

        Button btnSwitchCamera = findViewById(R.id.btnSwitchCamera);
        btnSwitchCamera.setOnClickListener(v -> {
            lensFacing = lensFacing == CameraSelector.LENS_FACING_BACK ? 
                    CameraSelector.LENS_FACING_FRONT : CameraSelector.LENS_FACING_BACK;
            startCamera();
        });

        adapter = new DetectionAdapter();
        rvDetections.setLayoutManager(new LinearLayoutManager(this));
        rvDetections.setAdapter(adapter);

        objectDetector = new ObjectDetector(this);
        cameraExecutor = Executors.newSingleThreadExecutor();

        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS);
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(viewFinder.getSurfaceProvider());

                ImageAnalysis imageAnalyzer = new ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .build();

                imageAnalyzer.setAnalyzer(cameraExecutor, this::processImageProxy);

                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build();

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalyzer);

            } catch (ExecutionException | InterruptedException e) {
                Log.e("VisionSense", "Use case binding failed", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private Bitmap toBitmap(ImageProxy imageProxy) {
        java.nio.ByteBuffer buffer = imageProxy.getPlanes()[0].getBuffer();
        buffer.rewind();
        Bitmap bitmap = Bitmap.createBitmap(imageProxy.getWidth(), imageProxy.getHeight(), Bitmap.Config.ARGB_8888);
        bitmap.copyPixelsFromBuffer(buffer);
        
        android.graphics.Matrix matrix = new android.graphics.Matrix();
        matrix.postRotate(imageProxy.getImageInfo().getRotationDegrees());
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    private void processImageProxy(ImageProxy imageProxy) {
        try {
            Bitmap bitmap = null;
            try {
                bitmap = toBitmap(imageProxy);
            } catch (Exception e) {
                Log.e("MainActivity", "Error converting image", e);
            }
            
            if (bitmap == null) {
                return;
            }
            
            long startTime = System.currentTimeMillis();
            List<DetectionResult> results = objectDetector.process(bitmap);
            long inferenceTime = System.currentTimeMillis() - startTime;

            updateDashboard(results, inferenceTime);

            final int imgW = bitmap.getWidth();
            final int imgH = bitmap.getHeight();
            final boolean isFrontCamera = (lensFacing == CameraSelector.LENS_FACING_FRONT);
            runOnUiThread(() -> overlayView.setResults(results, imgW, imgH, isFrontCamera));
        } finally {
            imageProxy.close();
        }
    }

    @SuppressLint("SetTextI18n")
    private void updateDashboard(List<DetectionResult> results, long inferenceTime) {
        frameCount++;
        long currentTime = System.currentTimeMillis();
        
        if (currentTime - lastFpsTime >= 1000) {
            int fps = frameCount;
            frameCount = 0;
            lastFpsTime = currentTime;
            runOnUiThread(() -> tvFps.setText(String.valueOf(fps)));
        }

        if (!results.isEmpty()) {
            totalDetections += results.size();
            for (DetectionResult result : results) {
                uniqueObjects.add(result.getLabel());
            }
            runOnUiThread(() -> {
                tvInferenceTime.setText(inferenceTime + " ms");
                tvTotalDetections.setText(String.valueOf(totalDetections));
                tvUniqueObjects.setText(String.valueOf(uniqueObjects.size()));
                adapter.setDetections(results);
            });
        }
    }

    private boolean allPermissionsGranted() {
        return ContextCompat.checkSelfPermission(this, REQUIRED_PERMISSIONS[0]) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                startCamera();
            } else {
                Toast.makeText(this, "Permissions not granted by the user.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
        objectDetector.close();
    }
}
