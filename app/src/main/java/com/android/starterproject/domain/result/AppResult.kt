package com.android.starterproject.domain.result

/**
 * Outcome of an operation that can fail. Repositories return this instead of throwing, so the
 * UI layer never has to deal with raw exceptions.
 */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

/** Typed, UI-friendly failure reasons. Add cases here as the app grows. */
sealed interface AppError {
    /** No connectivity, timeout, DNS failure, etc. */
    data object Network : AppError

    /** The server answered with a non-2xx status. */
    data class Http(val code: Int) : AppError

    /** Anything else; the cause is kept for logging only. */
    data class Unknown(val cause: Throwable? = null) : AppError
}
