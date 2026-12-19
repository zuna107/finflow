package com.finflow.utils

import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
        if (!cont.isActive) return@addOnCompleteListener
        val exception = task.exception
        if (exception != null) {
            cont.resumeWithException(exception)
        } else if (task.isCanceled) {
            cont.cancel()
        } else {
            @Suppress("UNCHECKED_CAST")
            cont.resume(task.result as T)
        }
    }
}
