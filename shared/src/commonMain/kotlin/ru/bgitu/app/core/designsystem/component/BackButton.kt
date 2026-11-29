package ru.bgitu.app.core.designsystem.component

import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.bgitu.app.core.designsystem.icon.ArrowBack
import ru.bgitu.app.core.designsystem.icon.Icons
import ru.bgitu.app.core.designsystem.theme.AppTheme
import ru.bgitu.app.platform.rememberNavigationHaptic

@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navigationHaptic = rememberNavigationHaptic()

    IconButton(
        onClick = {
            navigationHaptic()
            onClick()
        },
        modifier = modifier
    ) {
        Icon(
            modifier = Modifier,
            imageVector = Icons.ArrowBack,
            contentDescription = null,
            tint = AppTheme.colorScheme.foreground1
        )
    }
}
