package com.studio.skeleton.core.data

import kotlinx.coroutines.CancellationException

sealed class SafeResult<out T> {
    data object Loading : SafeResult<Nothing>()
    data class Success<out T>(val data: T) : SafeResult<T>()
    data class Error(
        val message: String,
        val throwable: Throwable? = null,
    ) : SafeResult<Nothing>()
}

suspend inline fun <T> runSafe(
    crossinline block: suspend () -> T,
): SafeResult<T> = try {
    SafeResult.Success(block())
} catch (cancellation: CancellationException) {
    throw cancellation
} catch (throwable: Throwable) {
    SafeResult.Error(
        message = throwable.message ?: throwable.javaClass.simpleName,
        throwable = throwable,
    )
}
