package ru.bgitu.app.core.utilui
import android.content.res.Resources
import ru.bgitu.app.R
fun getLessonLocation(res: Resources, building: String, classroom: String): String {
    return when {
        building.equals("ДОТ", ignoreCase = true) -> building
        classroom.isNotBlank() -> res.getString(R.string.core_utilUi_lessonLocationFull, classroom, building)
        else -> res.getString(R.string.core_utilUi_lessonLocationOnlyBuilding, building)
    }
}

