package com.nuvio.app.features.home.components

import kotlin.test.Test
import kotlin.test.assertEquals

class HomeHeroSectionTest {

    @Test
    fun `first and last indicators select adjacent pages across the loop`() {
        assertEquals(79, heroPageForItem(currentPage = 80, itemIndex = 7, itemCount = 8))
        assertEquals(88, heroPageForItem(currentPage = 87, itemIndex = 0, itemCount = 8))
    }

    @Test
    fun `indicators keep the current page when selecting the active title`() {
        assertEquals(83, heroPageForItem(currentPage = 83, itemIndex = 3, itemCount = 8))
    }

    @Test
    fun `indicators select the closest occurrence of a title`() {
        assertEquals(85, heroPageForItem(currentPage = 83, itemIndex = 5, itemCount = 8))
        assertEquals(81, heroPageForItem(currentPage = 83, itemIndex = 1, itemCount = 8))
    }

    @Test
    fun `mobile hero fills the whole viewport`() {
        val layout = homeHeroLayout(
            maxWidthDp = 390f,
            viewportHeightDp = 844f,
        )

        assertEquals(false, layout.isTablet)
        assertEquals(844f, layout.heroHeight.value, 0.001f)
    }

    @Test
    fun `tablet hero also fills the viewport`() {
        val layout = homeHeroLayout(
            maxWidthDp = 840f,
            viewportHeightDp = 1200f,
        )

        assertEquals(true, layout.isTablet)
        assertEquals(1200f, layout.heroHeight.value, 0.001f)
    }

    @Test
    fun `without a viewport the hero falls back to width driven sizing`() {
        val layout = homeHeroLayout(maxWidthDp = 390f)

        assertEquals(452.4f, layout.heroHeight.value, 0.001f)
    }

    @Test
    fun `very short viewports keep a usable minimum hero`() {
        val layout = homeHeroLayout(
            maxWidthDp = 390f,
            viewportHeightDp = 300f,
        )

        assertEquals(360f, layout.heroHeight.value, 0.001f)
    }
}
