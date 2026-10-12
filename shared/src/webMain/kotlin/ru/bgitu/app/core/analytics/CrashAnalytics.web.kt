package ru.bgitu.app.core.analytics

actual object CrashAnalytics {
    actual fun e(throwable: Throwable, message: String?) {
        println("CrashAnalytics Error: $message $throwable")
    }
    actual fun logBreadcrumb(message: String) = Unit
    actual fun setCustomKey(key: String, value: String) = Unit
    actual fun setCustomKey(key: String, value: Boolean) = Unit
    actual fun setCustomKey(key: String, value: Int) = Unit
    actual fun setCurrentScreen(screenName: String) = Unit
}
