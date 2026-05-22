package com.example.a9003_wine_junction.demo;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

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
import com.example.a9003_wine_junction.ai.AiWineAnalysis;
import com.example.a9003_wine_junction.ai.GeminiWineAnalyzer;
import com.example.a9003_wine_junction.data.InferredFlavor;
import com.example.a9003_wine_junction.data.RuleData;
import com.example.a9003_wine_junction.data.RuleDataLoader;
import com.example.a9003_wine_junction.data.RuleMatchEngine;
import com.example.a9003_wine_junction.data.WineFactory;
import com.example.a9003_wine_junction.data.WineRepositoryImpl;
import com.example.a9003_wine_junction.model.FlavorProfile;
import com.example.a9003_wine_junction.model.TrustLevel;
import com.example.a9003_wine_junction.model.Wine;
import com.example.a9003_wine_junction.model.WineLabel;
import com.example.a9003_wine_junction.ai.GeminiOcrService;
import com.example.a9003_wine_junction.service.OcrService;
import com.example.a9003_wine_junction.service.WineRepository;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Presentation demo entry: capture a label, OCR it, then open the graphical result
 * screen ({@link DemoResultActivity}).
 *
 * <p>Two buttons share one camera capture:
 * <ul>
 *   <li><b>Local</b> -- Module 1 (OCR) into Module 2 (rule inference + similarity);</li>
 *   <li><b>AI (Gemini)</b> -- Module 1 (OCR) into Module 3: the raw OCR text is sent
 *       to Gemini, which identifies the wine and estimates its flavour in one shot.
 *       On any failure it falls back to the local Layer 2 result.</li>
 * </ul>
 * This class lives on the demo branch only and is not meant to be merged into main.
 */
public class PipelineDemoActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_CODE = 2001;

    private PreviewView previewView;
    private ProgressBar progressBar;
    private TextView statusText;
    private ImageCapture imageCapture;

    private final OcrService ocrService = GeminiOcrService.create();
    private RuleMatchEngine ruleEngine;
    private WineRepository repository;
    private GeminiWineAnalyzer analyzer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pipeline_demo);

        previewView = findViewById(R.id.previewView);
        progressBar = findViewById(R.id.progress_bar);
        statusText = findViewById(R.id.tv_result);

        Button localButton = findViewById(R.id.btn_capture);
        localButton.setOnClickListener(v -> captureThenOcr(this::runLocalAnalysis));

        Button aiButton = findViewById(R.id.btn_capture_ai);
        aiButton.setOnClickListener(v -> captureThenOcr(this::runAiAnalysis));

        analyzer = GeminiWineAnalyzer.create();
        loadModule2();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(
                    this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        }
    }

    /** Loads the Module 2 collaborators (rule engine + repository). */
    private void loadModule2() {
        try {
            RuleData ruleData = RuleDataLoader.fromAssets(this);
            ruleEngine = new RuleMatchEngine(ruleData);
            repository = WineRepositoryImpl.create(this);
        } catch (IOException e) {
            Toast.makeText(this, "Failed to load data: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> future =
                ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(previewView.getSurfaceProvider());
                imageCapture = new ImageCapture.Builder().build();
                provider.unbindAll();
                provider.bindToLifecycle(
                        this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    /** Receives the recognized OCR text. */
    private interface RawTextConsumer {
        void accept(String rawText);
    }

    /** Captures one photo, runs Gemini OCR, then hands the text to the consumer. */
    private void captureThenOcr(RawTextConsumer consumer) {
        if (imageCapture == null) {
            Toast.makeText(this, "Camera not ready", Toast.LENGTH_SHORT).show();
            return;
        }
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Capturing...");

        imageCapture.takePicture(
                ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageCapturedCallback() {
                    @Override
                    public void onCaptureSuccess(@NonNull ImageProxy image) {
                        Bitmap bitmap = rotateBitmap(
                                image.toBitmap(), image.getImageInfo().getRotationDegrees());
                        image.close();
                        runOcr(bitmap, consumer);
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        progressBar.setVisibility(View.GONE);
                        statusText.setText("Capture failed: " + exception.getMessage());
                    }
                });
    }

    private void runOcr(Bitmap bitmap, RawTextConsumer consumer) {
        statusText.setText("Reading label with Gemini...");
        ocrService.recognize(bitmap, new OcrService.OcrCallback() {
            @Override
            public void onSuccess(String rawText) {
                progressBar.setVisibility(View.GONE);
                consumer.accept(rawText);
            }

            @Override
            public void onError(Exception e) {
                progressBar.setVisibility(View.GONE);
                statusText.setText("OCR failed: " + e.getMessage());
            }
        });
    }

    /** Local path: Module 2 rule inference, then open the result screen. */
    private void runLocalAnalysis(String rawText) {
        showResult(buildLocalResult(rawText));
    }

    /** AI path: Gemini one-shot identify; on any failure fall back to local Layer 2. */
    private void runAiAnalysis(String rawText) {
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Analyzing with Gemini...");
        analyzer.analyze(rawText, new GeminiWineAnalyzer.AnalyzeCallback() {
            @Override
            public void onSuccess(AiWineAnalysis analysis) {
                progressBar.setVisibility(View.GONE);
                showResult(buildAiResult(analysis, rawText));
            }

            @Override
            public void onError(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(PipelineDemoActivity.this,
                        "Gemini failed, falling back to local Layer 2: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
                showResult(buildLocalResult(rawText));
            }
        });
    }

    /** Builds a result from the local Layer 2 rule inference. */
    private DemoResult buildLocalResult(String rawText) {
        DemoLabelParser.Parsed parsed = DemoLabelParser.parse(rawText);

        DemoResult r = new DemoResult();
        r.rawText = rawText == null ? "" : rawText;
        r.grapeVariety = parsed.grape == null ? "" : parsed.grape;
        r.region = parsed.region == null ? "" : parsed.region;
        r.vintage = parsed.vintage;
        r.trust = TrustLevel.RULE_BASED.name();

        InferredFlavor inferred = (parsed.grape != null && ruleEngine != null)
                ? ruleEngine.infer(parsed.grape, parsed.region) : null;
        if (inferred != null) {
            r.flavor = inferred.getFlavorProfile();
            r.keywords = new ArrayList<>(inferred.getFlavorKeywords());
            persist(WineFactory.create(parsed.grape, "Scanned wine", "",
                    parsed.region, parsed.vintage), inferred.getFlavorProfile(),
                    TrustLevel.RULE_BASED, rawText);
        }
        r.top3 = top3Strings(r.flavor);
        return r;
    }

    /** Builds a result from the Gemini one-shot analysis. */
    private DemoResult buildAiResult(AiWineAnalysis a, String rawText) {
        DemoResult r = new DemoResult();
        r.rawText = rawText == null ? "" : rawText;
        r.name = a.getName();
        r.producer = a.getProducer();
        r.grapeVariety = a.getGrapeVariety();
        r.region = a.getRegion();
        r.vintage = a.getVintage();
        r.trust = TrustLevel.AI_ENHANCED.name();
        r.flavor = a.toFlavorProfile();
        r.keywords = new ArrayList<>(a.getKeywords());
        r.tastingNote = a.getTastingNote();
        r.top3 = top3Strings(r.flavor);

        persist(WineFactory.create(a.getGrapeVariety(), a.getName(), a.getProducer(),
                a.getRegion(), a.getVintage()), a.toFlavorProfile(),
                TrustLevel.AI_ENHANCED, rawText);
        return r;
    }

    /** Saves a scan to history when the grape maps to a concrete Wine subclass. */
    private void persist(Wine wine, FlavorProfile flavor, TrustLevel trust, String rawText) {
        if (repository != null && wine != null) {
            repository.save(new WineLabel(
                    wine, flavor, trust, System.currentTimeMillis(), rawText));
        }
    }

    /** Formats the Top-3 similar curated wines for display. */
    private List<String> top3Strings(FlavorProfile flavor) {
        List<String> out = new ArrayList<>();
        if (repository != null && flavor != null) {
            for (WineLabel label : repository.findSimilar(flavor, 3)) {
                out.add(describe(label));
            }
        }
        return out;
    }

    private void showResult(DemoResult result) {
        DemoResult.current = result;
        startActivity(new Intent(this, DemoResultActivity.class));
    }

    private static String describe(WineLabel label) {
        Wine w = label.getWine();
        if (w == null) {
            return "(unknown)";
        }
        return w.getVintage() + " " + w.getName()
                + " (" + w.getGrapeVariety() + ", " + w.getRegion() + ")";
    }

    private static Bitmap rotateBitmap(Bitmap source, int degrees) {
        if (degrees == 0) {
            return source;
        }
        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(
                source, 0, 0, source.getWidth(), source.getHeight(), matrix, true);
    }
}
