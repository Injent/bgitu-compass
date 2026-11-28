package ru.bgitu.app.platform

import androidx.compose.runtime.Composable

@Composable
expect fun rememberOpenBrowser(): (String) -> Unit
