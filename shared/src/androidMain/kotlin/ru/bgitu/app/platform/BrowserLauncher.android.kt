package ru.bgitu.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import ru.bgitu.app.core.util.openTab

@Composable
actual fun rememberOpenBrowser(): (String) -> Unit {
    val context = LocalContext.current
    return remember(context) { { url -> context.openTab(url) } }
}
