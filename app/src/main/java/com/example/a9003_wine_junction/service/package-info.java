/**
 * Service interface layer -- the abstract contracts of the feature modules.
 *
 * <p>Contains 4 core interfaces: {@code OcrService} (text recognition),
 * {@code AiService} (AI enhancement), {@code WineRepository} (local store CRUD)
 * and {@code SimilarityCalculator} (similarity algorithm).
 *
 * <p>OOP rationale: interfaces decouple "what to do" from "how to do it" -- the UI
 * layer depends only on these interfaces, while concrete implementations live in
 * the {@code scanner} / {@code ai} / {@code data} packages. Module owners can
 * therefore work in parallel without blocking each other, and the interfaces also
 * make it easy to unit-test against mock implementations.
 */
package com.example.a9003_wine_junction.service;
