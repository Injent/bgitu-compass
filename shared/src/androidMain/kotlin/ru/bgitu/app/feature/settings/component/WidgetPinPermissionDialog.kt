package ru.bgitu.app.feature.settings.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import ru.bgitu.app.R
import ru.bgitu.app.core.designsystem.component.AppAlertDialog
import ru.bgitu.app.core.designsystem.component.AppContentButton

@Composable
fun WidgetPinPermissionDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppAlertDialog(
        title = stringResource(R.string.feature_widget_permission_dialog_title),
        description = stringResource(R.string.feature_widget_permission_dialog_description),
        onDismissRequest = onDismissRequest,
        modifier = modifier
    ) {
        AppContentButton(
            onClick = onDismissRequest,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.feature_widget_understand))
        }
    }
}
