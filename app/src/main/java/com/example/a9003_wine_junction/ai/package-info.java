/**
 * AI enhancement layer (Module 3) -- Layer 3 of the three-layer matching mechanism.
 *
 * <p>Contains the concrete implementation of the {@code service.AiService} contract.
 * It calls the Gemini Developer API (model {@code gemini-2.5-flash}) directly over
 * HTTP with OkHttp; the key is injected from {@code apikey.properties} via
 * {@code BuildConfig.GEMINI_API_KEY}, so no Firebase project is required.
 *
 * <p>Design follows the project's IO-vs-pure-logic split:
 * <ul>
 *   <li>{@link com.example.a9003_wine_junction.ai.GeminiPromptBuilder} -- pure prompt assembly;</li>
 *   <li>{@link com.example.a9003_wine_junction.ai.GeminiResponseParser} +
 *       {@link com.example.a9003_wine_junction.ai.AiFlavorResult} -- pure response parsing;</li>
 *   <li>{@link com.example.a9003_wine_junction.ai.GeminiClient} -- the OkHttp IO boundary;</li>
 *   <li>{@link com.example.a9003_wine_junction.ai.AiServiceImpl} -- async orchestration with a
 *       Layer 2 fallback on failure.</li>
 * </ul>
 */
package com.example.a9003_wine_junction.ai;
