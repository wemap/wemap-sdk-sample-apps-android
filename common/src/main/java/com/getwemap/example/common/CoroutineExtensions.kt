package com.getwemap.example.common

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException

/**
 * [runCatching] for suspending work: a cancellation is rethrown instead of handed to `onFailure`.
 *
 * A screen's coroutines are cancelled once its view is gone, so a failure handler that ran then would crash on it. A
 * `withTimeout` that ran out is a failure like any other, although its exception is a cancellation too.
 */
inline fun <T> runSuspendCatching(block: () -> T): Result<T> =
    runCatching(block).onFailure {
        if (it is CancellationException && it !is TimeoutCancellationException)
            throw it
    }
