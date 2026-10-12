package ru.bgitu.app.core.utilui
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import ru.bgitu.app.resources.*
@Composable fun localizedLocation(building: String, classroom: String): String = when {
    building.equals("ДОТ", ignoreCase = true) -> building
    classroom.isNotBlank() -> stringResource(Res.string.core_utilUi_lessonLocationFull, classroom, building)
    else -> stringResource(Res.string.core_utilUi_lessonLocationOnlyBuilding, building)
}
