package ru.bgitu.app.platform

import platform.Foundation.NSBundle

class IosAppConfig : AppConfig {
    override val baseUrl: String = "https://compass.bgitu.ru"

    override val versionName: String by lazy {
        (NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String) ?: "1.0.0"
    }

    override val versionCode: Int by lazy {
        (NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleVersion") as? String)?.toIntOrNull() ?: 1
    }

    override val isDebug: Boolean get() = platformDebug
}
