package com.example.a9003_wine_junction.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.a9003_wine_junction.R;
import com.example.a9003_wine_junction.scanner.MlKitOcrService;
import com.example.a9003_wine_junction.service.OcrService;
import com.google.common.util.concurrent.ListenableFuture;

public class ScanActivity extends AppCompatActivity {

    private PreviewView previewView;
    private Button captureButton;
    private Button galleryButton;
    private ImageButton backButton;
    private ProgressBar progressBar;

    private ImageCapture imageCapture;
    private OcrService ocrService;

    private static final int CAMERA_PERMISSION_CODE = 1001;

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    processGalleryImage(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);

        previewView = findViewById(R.id.previewView);
        captureButton = findViewById(R.id.btn_capture);
        galleryButton = findViewById(R.id.btn_gallery);
        backButton = findViewById(R.id.btn_back);
        progressBar = findViewById(R.id.progress_bar);

        ocrService = new MlKitOcrService();

        if (checkCameraPermission()) {
            startCamera();
        } else {
            requestCameraPermission();
        }

        captureButton.setOnClickListener(v -> capturePhoto());

        galleryButton.setOnClickListener(v -> galleryLauncher.launch("image/*"));

        backButton.setOnClickListener(v -> finish());
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_CODE
        );
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                startCamera();

            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startCamera() {

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder().build();

                cameraProvider.unbindAll();

                cameraProvider.bindToLifecycle(
                        this,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageCapture
                );

            } catch (Exception e) {
                e.printStackTrace();
            }

        }, ContextCompat.getMainExecutor(this));
    }

    /**
     * Captures a real photo from the live camera via CameraX, then runs OCR on it.
     * The captured {@link ImageProxy} is rotated upright before being handed to the
     * recognizer, because {@link MlKitOcrService} treats the bitmap as already
     * oriented.
     */
    private void capturePhoto() {
        if (imageCapture == null) {
            Toast.makeText(this, "Camera not ready", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(android.view.View.VISIBLE);

        imageCapture.takePicture(
                ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageCapturedCallback() {
                    @Override
                    public void onCaptureSuccess(@NonNull ImageProxy image) {
                        Bitmap bitmap = rotateBitmap(
                                image.toBitmap(),
                                image.getImageInfo().getRotationDegrees());
                        image.close();
                        processOcr(bitmap);
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        progressBar.setVisibility(android.view.View.GONE);
                        Toast.makeText(
                                ScanActivity.this,
                                "Capture failed: " + exception.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                });
    }

    /** Rotates a bitmap clockwise by the given degrees; returns it unchanged at 0. */
    private static Bitmap rotateBitmap(Bitmap source, int degrees) {
        if (degrees == 0) {
            return source;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(
                source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }

    private void processGalleryImage(Uri imageUri) {
        try {
            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
            processOcr(bitmap);

        } catch (Exception e) {
            Toast.makeText(this, "Gallery image failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void processOcr(Bitmap bitmap) {

        progressBar.setVisibility(android.view.View.VISIBLE);

        ocrService.recognize(bitmap, new OcrService.OcrCallback() {
            @Override
            public void onSuccess(String rawText) {

                progressBar.setVisibility(android.view.View.GONE);

                if (rawText == null || rawText.trim().isEmpty()) {
                    Toast.makeText(
                            ScanActivity.this,
                            "No text detected",
                            Toast.LENGTH_LONG
                    ).show();
                    return;
                }

                Intent intent = new Intent(ScanActivity.this, ResultActivity.class);
                intent.putExtra("RAW_OCR_TEXT", rawText);
                startActivity(intent);
            }

            @Override
            public void onError(Exception e) {

                progressBar.setVisibility(android.view.View.GONE);

                Toast.makeText(
                        ScanActivity.this,
                        "OCR failed: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}
