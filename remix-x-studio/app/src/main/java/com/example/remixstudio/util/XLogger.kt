package com.example.remixstudio.util

import android.util.Log
import com.example.remixstudio.BuildConfig

/**
 * XLogger
 *
 * Efficient, production-ready logging utility for X Studio Universal OS.
 * Automatically strips detailed debug logs in release builds while safely
 * logging errors.
 */
object XLogger {

    private const val TAG = "XStudioOS"

    fun d(message: String, tag: String = TAG) {
        if (BuildConfig.DEBUG) {
            Log.d(tag, message)
        }
    }

    fun i(message: String, tag: String = TAG) {
        Log.i(tag, message)
    }

    fun w(message: String, tag: String = TAG, throwable: Throwable? = null) {
        Log.w(tag, message, throwable)
    }

    fun e(message: String, tag: String = TAG, throwable: Throwable? = null) {
        Log.e(tag, message, throwable)
    }

    fun logNonFatalException(exception: Throwable) {
        e("Non-fatal exception captured: ${exception.localizedMessage}", throwable = exception)
    }
}
