package ru.bgitu.app.core.updates

import com.google.android.play.core.install.model.AppUpdateType

object GooglePlayUpdateTypeTest {
    @JvmStatic
    fun main(args: Array<String>) {
        for (days in listOf(null, 0, 1, 7)) {
            check(googlePlayUpdateType(days) == AppUpdateType.FLEXIBLE)
        }
        for (days in listOf(8, 30)) {
            check(googlePlayUpdateType(days) == AppUpdateType.IMMEDIATE)
        }
    }
}
