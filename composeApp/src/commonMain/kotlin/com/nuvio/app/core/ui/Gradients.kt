package com.nuvio.app.core.ui

import androidx.compose.ui.graphics.Brush

// One rim for every floating surface (sheets, dialogs, menus, dock) so edges catch light alike.
internal val SurfaceEdge: Brush
    @androidx.compose.runtime.Composable @androidx.compose.runtime.ReadOnlyComposable get() = NuvioPanel.Edge
