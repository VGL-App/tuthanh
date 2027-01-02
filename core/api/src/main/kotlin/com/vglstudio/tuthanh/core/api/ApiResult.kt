package com.vglstudio.tuthanh.core.api

/** Outcome of a call to the server. Repositories never throw for a failed call, only for cancellation. */
sealed interface ApiResult<out T> {
    data class Success<out T>(val value: T) : ApiResult<T>

    data class Failure(val error: ApiError) : ApiResult<Nothing>
}

sealed interface ApiError {
    /** No connection or a timeout. The repository has already told `NetworkFailureReporter` (ADR-1001, section 7). */
    data object Network : ApiError

    /** The server answered with an error. [code] is the error code of the contract, null when there is none. */
    data class Server(val code: String? = null) : ApiError

    /** The server answered, but the answer as a whole cannot be read. */
    data object InvalidResponse : ApiError

    /** This build has no server yet. */
    data object NoServer : ApiError
}
