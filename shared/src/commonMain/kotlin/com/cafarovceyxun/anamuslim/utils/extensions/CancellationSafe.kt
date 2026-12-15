package com.cafarovceyxun.anamuslim.utils.extensions

import kotlin.coroutines.cancellation.CancellationException

/**
 * `runCatching` that lets coroutine cancellation through.
 *
 * Plain `runCatching` (and `catch (e: Exception)`) inside a coroutine also catches the
 * [CancellationException] that cancelling it throws: the coroutine then carries on as if a normal
 * error happened — it writes an error state, logs a "failure", retries or starts follow-up work
 * for a screen that is already gone. Nothing crashes and no test sees it. Use this in any code that
 * can suspend (a `suspend fun`, a `launch`/`async` body, a `withContext` block).
 *
 * For a `try`/`catch` put `catch (e: CancellationException) { throw e }` first, or call
 * [rethrowIfCancellation] at the top of the generic catch.
 */
inline fun <T> runCatchingCancellable(block: () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    Result.failure(e)
}

/** For a generic `catch (e: Exception)` that must not swallow cancellation. */
fun Throwable.rethrowIfCancellation() {
    if (this is CancellationException) throw this
}
