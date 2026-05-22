package com.example.a9003_wine_junction.service;

import com.example.a9003_wine_junction.model.WineLabel;

/**
 * AI enhancement service -- Layer 3 of the three-layer matching mechanism.
 *
 * <p>OOP role: the abstract contract of Module 3 (AI). The concrete implementation
 * (based on Firebase AI Logic / Gemini) lives in the {@code ai} package; callers
 * depend only on this interface.
 *
 * <p><b>Contract:</b> {@link #enrich} is <b>asynchronous</b>. It hands the raw OCR
 * text together with a draft wine label (usually from Layer 1/2) to the AI so it
 * can refine the flavor information; the result is delivered through
 * {@link AiCallback} -- success returns an enriched {@link WineLabel}, failure goes
 * to {@code onError(e)} (the caller should then fall back to the Layer 2 result).
 */
public interface AiService {

    /**
     * Asynchronously calls the AI to enrich a draft wine label.
     *
     * @param rawText  the raw OCR text, must not be null
     * @param draft    the draft wine label to enrich (the Layer 1/2 result), must not be null
     * @param callback the result callback, must not be null
     */
    void enrich(String rawText, WineLabel draft, AiCallback callback);

    /** Callback for an AI enhancement result. */
    interface AiCallback {

        /**
         * Enhancement succeeded.
         *
         * @param enriched the wine label refined by the AI; its trust level should be AI_ENHANCED
         */
        void onSuccess(WineLabel enriched);

        /**
         * Enhancement failed (e.g. network error, quota exceeded, JSON parse failure).
         *
         * @param e the failure cause
         */
        void onError(Exception e);
    }
}
