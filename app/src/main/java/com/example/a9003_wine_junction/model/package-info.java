/**
 * Data model layer -- the core domain objects of the app.
 *
 * <p>Contains {@code FlavorProfile} (flavor profile), the {@code Wine} inheritance
 * hierarchy (Wine -&gt; RedWine/WhiteWine/SparklingWine -&gt;
 * Shiraz/CabernetSauvignon/Chardonnay), {@code WineLabel} (scan result aggregate)
 * and {@code TrustLevel} (trust level enum).
 *
 * <p>This package is <b>pure Java</b> with no Android API dependency, so it can be
 * unit-tested directly on the JVM with JUnit.
 */
package com.example.a9003_wine_junction.model;
