package ru.bgitu.app

import ru.bgitu.app.platform.AppConfig
import ru.bgitu.launcher.BuildConfig

class AndroidAppConfig : AppConfig {
    override val baseUrl: String = BuildConfig.BASE_URL
    override val versionName: String = BuildConfig.VERSION_NAME
    override val versionCode: Int = BuildConfig.VERSION_CODE
    override val isDebug: Boolean = BuildConfig.DEBUG
}
