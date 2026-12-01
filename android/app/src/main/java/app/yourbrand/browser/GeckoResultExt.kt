package app.yourbrand.browser

import kotlinx.coroutines.suspendCancellableCoroutine
import org.mozilla.geckoview.GeckoResult
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** GeckoResult -> корутина. */
suspend fun <T> GeckoResult<T>.await(): T? = suspendCancellableCoroutine { cont ->
    this.accept(
        { v -> cont.resume(v) },
        { e -> cont.resumeWithException(e ?: RuntimeException("GeckoResult failed")) }
    )
}
