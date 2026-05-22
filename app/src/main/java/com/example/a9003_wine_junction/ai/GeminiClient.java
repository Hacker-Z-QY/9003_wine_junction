package com.example.a9003_wine_junction.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Thin OkHttp wrapper around the Gemini Developer API {@code generateContent}
 * endpoint.
 *
 * <p>OOP role: the IO boundary of Module 3. It owns HTTP + request-body assembly
 * and nothing else: {@link GeminiPromptBuilder} produces the prompt and
 * {@link GeminiResponseParser} reads the reply, so this class can be swapped (e.g.
 * for a mock) without touching that pure logic. {@link #generate(String)} is a
 * blocking call meant to run off the main thread (see {@code AiServiceImpl}).
 */
public final class GeminiClient {

    /** Default model per the team decision (Gemini Developer API, free tier). */
    public static final String DEFAULT_MODEL = "gemini-2.5-flash";

    private static final String ENDPOINT_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s";

    private static final MediaType JSON_MEDIA_TYPE =
            MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final String apiKey;
    private final String model;

    public GeminiClient(String apiKey) {
        this(apiKey, DEFAULT_MODEL, defaultHttpClient());
    }

    public GeminiClient(String apiKey, String model) {
        this(apiKey, model, defaultHttpClient());
    }

    GeminiClient(String apiKey, String model, OkHttpClient httpClient) {
        this.apiKey = Objects.requireNonNull(apiKey, "apiKey must not be null");
        this.model = Objects.requireNonNull(model, "model must not be null");
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient must not be null");
    }

    private static OkHttpClient defaultHttpClient() {
        return new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
    }

    /**
     * Sends one prompt and returns the raw response body (blocking).
     *
     * @param promptText the prompt produced by {@link GeminiPromptBuilder}
     * @return the raw HTTP response body (a Gemini JSON envelope)
     * @throws IOException on a transport error, missing key, or non-2xx response
     */
    public String generate(String promptText) throws IOException {
        return generate(promptText, null, null);
    }

    /**
     * Sends one prompt plus an optional inline image (multimodal) and returns the
     * raw response body (blocking).
     *
     * @param promptText  the prompt produced by {@link GeminiPromptBuilder}
     * @param base64Image base64-encoded image bytes, or null for text-only
     * @param mimeType    the image MIME type (e.g. "image/jpeg"); defaults when null
     * @return the raw HTTP response body (a Gemini JSON envelope)
     * @throws IOException on a transport error, missing key, or non-2xx response
     */
    public String generate(String promptText, String base64Image, String mimeType)
            throws IOException {
        if (apiKey.trim().isEmpty()) {
            throw new IOException("GEMINI_API_KEY is empty -- set it in apikey.properties");
        }

        Request request = new Request.Builder()
                .url(String.format(ENDPOINT_TEMPLATE, model, apiKey))
                .post(RequestBody.create(
                        buildRequestBody(promptText, base64Image, mimeType), JSON_MEDIA_TYPE))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            ResponseBody body = response.body();
            String bodyString = body == null ? "" : body.string();
            if (!response.isSuccessful()) {
                throw new IOException("Gemini HTTP " + response.code() + ": " + bodyString);
            }
            return bodyString;
        }
    }

    /**
     * Builds the {@code generateContent} request JSON. Static and pure so it can be
     * unit-tested without any network call. {@code responseMimeType=application/json}
     * asks Gemini to emit raw JSON (no markdown fences).
     */
    static String buildRequestBody(String promptText) {
        return buildRequestBody(promptText, null, null);
    }

    /**
     * Builds the request JSON, optionally with an inline image part. When
     * {@code base64Image} is provided it is added as an {@code inline_data} part
     * after the text, enabling multimodal (image) recognition.
     */
    static String buildRequestBody(String promptText, String base64Image, String mimeType) {
        JsonObject part = new JsonObject();
        part.addProperty("text", promptText == null ? "" : promptText);

        JsonArray parts = new JsonArray();
        parts.add(part);

        if (base64Image != null && !base64Image.isEmpty()) {
            JsonObject inlineData = new JsonObject();
            inlineData.addProperty("mime_type", mimeType == null ? "image/jpeg" : mimeType);
            inlineData.addProperty("data", base64Image);
            JsonObject imagePart = new JsonObject();
            imagePart.add("inline_data", inlineData);
            parts.add(imagePart);
        }

        JsonObject content = new JsonObject();
        content.add("parts", parts);

        JsonArray contents = new JsonArray();
        contents.add(content);

        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("responseMimeType", "application/json");
        generationConfig.addProperty("temperature", 0.2);

        JsonObject root = new JsonObject();
        root.add("contents", contents);
        root.add("generationConfig", generationConfig);

        return root.toString();
    }
}
