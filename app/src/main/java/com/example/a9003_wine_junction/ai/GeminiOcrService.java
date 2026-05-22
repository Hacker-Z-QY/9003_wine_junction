package com.example.a9003_wine_junction.ai;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.Base64;

import com.example.a9003_wine_junction.BuildConfig;
import com.example.a9003_wine_junction.service.OcrService;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * OCR backed by Gemini Flash: transcribes the label text directly from the image.
 *
 * <p>OOP role: an alternative {@link OcrService} implementation to
 * {@code scanner.MlKitOcrService}. ML Kit struggles with stylised / decorative
 * brand names; using Gemini as the OCR engine reads them far better. It implements
 * the same {@code recognize(Bitmap, OcrCallback)} contract, so callers are
 * unchanged. A <b>dedicated</b> key ({@code BuildConfig.GEMINI_OCR_API_KEY}) is used
 * so OCR traffic is separate from the analysis traffic.
 */
public final class GeminiOcrService implements OcrService {

    private static final int MAX_IMAGE_EDGE = 1024;
    private static final int JPEG_QUALITY = 80;

    private final GeminiClient client;
    private final Executor backgroundExecutor;
    private final Handler mainHandler;

    /** Production factory: reads the dedicated OCR key from apikey.properties. */
    public static GeminiOcrService create() {
        return new GeminiOcrService(new GeminiClient(BuildConfig.GEMINI_OCR_API_KEY));
    }

    public GeminiOcrService(GeminiClient client) {
        this(client, Executors.newSingleThreadExecutor());
    }

    GeminiOcrService(GeminiClient client, Executor backgroundExecutor) {
        this.client = client;
        this.backgroundExecutor = backgroundExecutor;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    @Override
    public void recognize(Bitmap image, OcrCallback callback) {
        if (callback == null) {
            return;
        }
        if (image == null) {
            mainHandler.post(() -> callback.onError(
                    new IllegalArgumentException("image must not be null")));
            return;
        }
        backgroundExecutor.execute(() -> {
            try {
                String base64 = encodeJpeg(image);
                String response = client.generate(
                        GeminiPromptBuilder.buildOcr(), base64, "image/jpeg");
                String text = GeminiResponseParser.parseOcr(response);
                mainHandler.post(() -> callback.onSuccess(text));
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
