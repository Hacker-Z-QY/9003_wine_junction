package com.example.a9003_wine_junction.ai;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;

import com.example.a9003_wine_junction.BuildConfig;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * One-shot Gemini wine analyzer used by the demo path: hands the full raw OCR text
 * to Gemini and gets back a complete {@link AiWineAnalysis} (identity + flavor),
 * skipping the local Layer 1/2 logic.
 *
 * <p>OOP role: async orchestration over the pure helpers
 * ({@link GeminiPromptBuilder#buildIdentify(String)},
 * {@link GeminiResponseParser#parseAnalysis(String)}) and the
 * {@link GeminiClient} IO boundary. The network call runs on a background executor
 * and the callback is posted on the main thread. Any failure is delivered through
 * {@link AnalyzeCallback#onError(Exception)} so the caller can fall back to the
 * local Layer 2 result.
 *
 * <p>This is kept separate from {@code AiServiceImpl}: that class refines a Layer
 * 1/2 draft (the production pipeline), whereas this one identifies a wine from
 * scratch (the demo button).
 */
public final class GeminiWineAnalyzer {

    /** Longest edge (px) the label image is downscaled to before upload. */
    private static final int MAX_IMAGE_EDGE = 1024;
    private static final int JPEG_QUALITY = 80;

    /** Callback for an analyze result. */
    public interface AnalyzeCallback {
        void onSuccess(AiWineAnalysis analysis);

        void onError(Exception e);
    }

    private final GeminiClient client;
    private final Executor backgroundExecutor;
    private final Handler mainHandler;

    /** Production factory: reads the key injected from apikey.properties. */
    public static GeminiWineAnalyzer create() {
        return new GeminiWineAnalyzer(new GeminiClient(BuildConfig.GEMINI_API_KEY));
    }

    public GeminiWineAnalyzer(GeminiClient client) {
        this(client, Executors.newSingleThreadExecutor());
    }

    GeminiWineAnalyzer(GeminiClient client, Executor backgroundExecutor) {
        this.client = client;
        this.backgroundExecutor = backgroundExecutor;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * Analyzes raw OCR text on a background thread.
     *
     * @param rawText  the full OCR text from the label
     * @param callback the result callback (ignored if null)
     */
    public void analyze(String rawText, AnalyzeCallback callback) {
        if (callback == null) {
            return;
        }
        backgroundExecutor.execute(() -> {
            try {
                String prompt = GeminiPromptBuilder.buildIdentify(rawText);
                String response = client.generate(prompt);
                AiWineAnalysis analysis = GeminiResponseParser.parseAnalysis(response);
                mainHandler.post(() -> callback.onSuccess(analysis));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }

    /**
     * Multimodal analysis: sends the label image (plus optional OCR hint) to Gemini
     * so it can read stylised brand names that OCR misses.
     *
     * @param bitmap   the captured label image
     * @param ocrText  optional OCR text to include as a hint (may be null)
     * @param callback the result callback (ignored if null)
     */
    public void analyzeImage(Bitmap bitmap, String ocrText, AnalyzeCallback callback) {
        if (callback == null) {
            return;
        }
        if (bitmap == null) {
            mainHandler.post(() -> callback.onError(
                    new IllegalArgumentException("bitmap must not be null")));
            return;
        }
        backgroundExecutor.execute(() -> {
            try {
                String base64 = encodeJpeg(bitmap);
                String prompt = GeminiPromptBuilder.buildIdentifyFromImage(ocrText);
                String response = client.generate(prompt, base64, "image/jpeg");
                AiWineAnalysis analysis = GeminiResponseParser.parseAnalysis(response);
                mainHandler.post(() -> callback.onSuccess(analysis));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }

    /** Downscales (long edge to {@value #MAX_IMAGE_EDGE}px) and JPEG/base64 encodes. */
    private static String encodeJpeg(Bitmap bitmap) {
        Bitmap scaled = scaleDown(bitmap, MAX_IMAGE_EDGE);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out);
        return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
    }

    private static Bitmap scaleDown(Bitmap src, int maxEdge) {
        int longest = Math.max(src.getWidth(), src.getHeight());
        if (longest <= maxEdge) {
            return src;
        }
        float ratio = (float) maxEdge / longest;
        return Bitmap.createScaledBitmap(
                src, Math.round(src.getWidth() * ratio),
                Math.round(src.getHeight() * ratio), true);
    }
}
