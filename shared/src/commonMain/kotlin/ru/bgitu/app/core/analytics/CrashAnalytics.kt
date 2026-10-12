package ru.bgitu.app.core.analytics
expect object CrashAnalytics {
    fun e(throwable: Throwable, message: String? = null)
    fun logBreadcrumb(message: String)
    fun setCustomKey(key: String, value: String)
    fun setCustomKey(key: String, value: Boolean)
    fun setCustomKey(key: String, value: Int)
    fun setCurrentScreen(screenName: String)
}
