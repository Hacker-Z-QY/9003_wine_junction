package com.example.a9003_wine_junction.ai;

import android.os.Handler;
import android.os.Looper;

import com.example.a9003_wine_junction.BuildConfig;
import com.example.a9003_wine_junction.model.TrustLevel;
import com.example.a9003_wine_junction.model.WineLabel;
import com.example.a9003_wine_junction.service.AiService;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Gemini-backed {@link AiService} -- Layer 3 of the three-layer matching mechanism.
 *
 * <p>OOP role: the concrete implementation behind the {@code AiService} interface.
 * It orchestrates the pure helpers ({@link GeminiPromptBuilder},
 * {@link GeminiResponseParser}) and the IO client ({@link GeminiClient}) without
 * holding any of their logic itself. The network call runs on a background
 * executor and the result is posted back on the main thread, matching the async
 * contract of {@code AiService}.
 *
 * <p><b>Offline fallback (PRD #28):</b> any failure -- no key, network error, quota,
 * or malformed JSON -- is delivered through {@code onError}, where the caller is
 * expected to keep the Layer 2 {@code draft}. This class never silently degrades a
 * success into a fake result.
 */
public final class AiServiceImpl implements AiService {

    private final GeminiClient client;
    private final Executor backgroundExecutor;
    private final Handler mainHandler;

    /** Production factory: reads the key injected from apikey.properties. */
    public static AiServiceImpl create() {
        return new AiServiceImpl(new GeminiClient(BuildConfig.GEMINI_API_KEY));
    }

    public AiServiceImpl(GeminiClient client) {
        this(client, Executors.newSingleThreadExecutor());
    }

    AiServiceImpl(GeminiClient client, Executor backgroundExecutor) {
        this.client = client;
        this.backgroundExecutor = backgroundExecutor;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    @Override
    public void enrich(String rawText, WineLabel draft, AiCallback callback) {
        if (callback == null) {
            return;
        }
        backgroundExecutor.execute(() -> {
            try {
                String prompt = GeminiPromptBuilder.build(rawText, draft);
                String response = client.generate(prompt);
                AiFlavorResult result = GeminiResponseParser.parse(response);
                WineLabel enriched = buildEnriched(draft, result, rawText);
                mainHandler.post(() -> callback.onSuccess(enriched));
            } catch (Exception e) {
                // Network / quota / parse failure -> let the caller fall back to Layer 2.
                mainHandler.post(() -> callback.onError(e));
            }
        });
    }

    /** Wraps the AI flavor into an AI_ENHANCED label, keeping the draft's wine. */
    private static WineLabel buildEnriched(WineLabel draft, AiFlavorResult result,
                                           String rawText) {
        return new WineLabel(
                draft == null ? null : draft.getWine(),
                result.toFlavorProfile(),
                TrustLevel.AI_ENHANCED,
                System.currentTimeMillis(),
                rawText);
    }
}
