package ru.bgitu.app

import android.util.Log
import ru.bgitu.app.platform.AppLogger

class AndroidAppLogger : AppLogger {
    override fun d(tag: String, message: String) {
        Log.d(tag, message)
    }

    override fun e(tag: String, message: String, cause: Throwable?) {
        Log.e(tag, message, cause)
    }
}
