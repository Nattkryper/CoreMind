package dev.coremind.app

import androidx.datastore.preferences.core.*
import dev.coremind.engine.GenerationSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class SamplingTest {
    @Test fun defaultsAreStable() = assertEquals(GenerationSettings(), emptyPreferences().sampling())

    @Test fun restoredOutputFitsReducedContext() {
        val values = preferencesOf(intPreferencesKey("context") to 512, intPreferencesKey("output") to 2048)
        assertEquals(256, values.sampling().maxTokens)
    }

    @Test fun corruptTemperatureFallsBack() {
        assertEquals(GenerationSettings(), preferencesOf(floatPreferencesKey("temperature") to Float.NaN).sampling())
    }
}
