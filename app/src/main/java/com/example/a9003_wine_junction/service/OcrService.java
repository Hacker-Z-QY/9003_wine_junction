package com.example.a9003_wine_junction.service;

import android.graphics.Bitmap;

/**
 * OCR text recognition service -- turns a wine-label image into raw text.
 *
 * <p>OOP role: the abstract contract of Module 1 (Scanner). The concrete
 * implementation (based on ML Kit) lives in the {@code scanner} package; callers
 * depend only on this interface.
 *
 * <p><b>Contract:</b> {@link #recognize} is <b>asynchronous</b> and returns
 * immediately; the result is delivered through {@link OcrCallback} -- success goes
 * to {@code onSuccess(rawText)}, failure goes to {@code onError(e)}, and exactly
 * one of them is invoked.
 */
public interface OcrService {

    /**
     * Asynchronously recognizes the text in an image.
     *
     * @param image    the wine-label image to recognize, must not be null
     * @param callback the result callback, must not be null
     */
    void recognize(Bitmap image, OcrCallback callback);

    /** Callback for an OCR recognition result. */
    interface OcrCallback {

        /**
         * Recognition succeeded.
         *
         * @param rawText the recognized raw text (may be an empty string if the
         *               image contains no text)
         */
        void onSuccess(String rawText);

        /**
         * Recognition failed.
         *
         * @param e the failure cause
         */
        void onError(Exception e);
    }
}
