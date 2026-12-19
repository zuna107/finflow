package com.finflow.utils

import com.google.firebase.crashlytics.FirebaseCrashlytics

object CrashReporter {

    fun recordException(throwable: Throwable) {
        try {
            FirebaseCrashlytics.getInstance().recordException(throwable)
        } catch (_: Exception) {
            // Graceful fallback if Firebase is not initialized or running in unit test
        }
    }

    fun log(message: String) {
        try {
            FirebaseCrashlytics.getInstance().log(message)
        } catch (_: Exception) {
            // No-op
        }
    }

    fun setUserId(userId: String) {
        try {
            FirebaseCrashlytics.getInstance().setUserId(userId)
        } catch (_: Exception) {
            // No-op
        }
    }

    fun setCustomKey(key: String, value: String) {
        try {
            FirebaseCrashlytics.getInstance().setCustomKey(key, value)
        } catch (_: Exception) {
            // No-op
        }
    }

    /**
     * Memaksa crash buatan untuk menguji konektivitas Firebase Crashlytics Console pertama kali.
     */
    fun testCrash() {
        throw RuntimeException("FinFlow Test Crash for Firebase Crashlytics")
    }
}

