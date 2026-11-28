package ru.bgitu.app

import ru.bgitu.app.platform.AppLogger

class AndroidAppLogger : AppLogger {
    override fun d(tag: String, message: String) = Unit

    override fun e(tag: String, message: String, cause: Throwable?) = Unit
}
