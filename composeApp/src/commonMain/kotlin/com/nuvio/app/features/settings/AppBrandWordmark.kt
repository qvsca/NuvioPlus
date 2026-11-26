package com.nuvio.app.features.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nuvio.app.core.ui.NuvioPlusLogo

/** The Nuvio+ wordmark wherever the app shows its brand (home header, sign-in, member badge). */
@Composable
internal fun AppBrandWordmark(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    NuvioPlusLogo(modifier = modifier, contentDescription = contentDescription)
}
