package com.nuvio.app.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The app-wide visual language. Colour themes (AppTheme) pick an accent; the visual style decides
 * the whole look: surfaces, typography accents, backgrounds and decoration. Add new styles here.
 */
enum class NuvioVisualStyle(val key: String) {
    /** Default: atmospheric charcoal, smoky glass, silver-blue highlights. */
    CINEMATIC("cinematic"),

    /** Nuvio+ ASCII: black and restrained pink, monospaced decorative details. */
    ASCII("ascii");

    companion object {
        fun fromKey(key: String?): NuvioVisualStyle = entries.firstOrNull { it.key == key } ?: CINEMATIC
    }
}

val LocalNuvioVisualStyle = staticCompositionLocalOf { NuvioVisualStyle.CINEMATIC }

val MaterialTheme.visualStyle: NuvioVisualStyle
    @Composable
    @ReadOnlyComposable
    get() = LocalNuvioVisualStyle.current

val MaterialTheme.isAscii: Boolean
    @Composable
    @ReadOnlyComposable
    get() = LocalNuvioVisualStyle.current == NuvioVisualStyle.ASCII
