package com.nuvio.app.core.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NuvioEntranceRegistryTest {
    @Test
    fun eachKeyAnimatesOnlyOnce() {
        val registry = NuvioEntranceRegistry()

        assertEquals(0L, registry.claim("hero", index = 0))
        assertNull(registry.claim("hero", index = 0))
    }

    @Test
    fun laterItemsAreStaggeredAndCapped() {
        val registry = NuvioEntranceRegistry()
        registry.claim("first", index = 0)

        val second = registry.claim("second", index = 2)!!
        val far = registry.claim("far", index = 40)!!

        assertTrue(second in 0L..2 * NuvioMotion.EntranceStaggerMillis)
        assertTrue(far <= NuvioMotion.EntranceMaxStaggerSteps * NuvioMotion.EntranceStaggerMillis)
    }
}
