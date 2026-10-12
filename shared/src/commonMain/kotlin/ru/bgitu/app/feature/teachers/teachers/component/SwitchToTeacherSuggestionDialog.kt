package ru.bgitu.app.feature.teachers.teachers.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import ru.bgitu.app.resources.*
import ru.bgitu.app.core.designsystem.component.AppAlertDialog
import ru.bgitu.app.core.designsystem.component.AppContentButton
import ru.bgitu.app.core.designsystem.component.ButtonType

@Composable
fun SwitchToTeacherSuggestionDialog(
    onConfirm: () -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppAlertDialog(
        title = stringResource(Res.string.feature_teachers_areYouATeacher),
        description = stringResource(Res.string.feature_teachers_areYouATeacher_description),
        onDismissRequest = onDismissRequest,
        modifier = modifier
    ) {
        AppContentButton(
            onClick = onDismissRequest,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(Res.string.no)
            )
        }
        AppContentButton(
            onClick = onConfirm,
            type = ButtonType.SECONDARY,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(Res.string.yes)
            )
        }
    }
}