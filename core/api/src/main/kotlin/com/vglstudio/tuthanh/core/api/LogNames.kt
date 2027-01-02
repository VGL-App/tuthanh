package com.vglstudio.tuthanh.core.api

/** For log lines. Written out because R8 renames the classes in release builds. */
fun ApiError.logName(): String = when (this) {
    ApiError.Network -> "network"
    is ApiError.Server -> "server code=${logCode(code)}"
    ApiError.InvalidResponse -> "invalid_response"
    ApiError.NoServer -> "no_server"
}

/**
 * An error code of the server as it may stand in a log line. It is text from outside: anything that does not look like
 * a code is left out as a whole, because a part of it could still be what the learner typed.
 */
internal fun logCode(code: String?): String = when {
    code == null -> "none"
    CODE.matches(code) -> code
    else -> "unreadable"
}

private val CODE = Regex("[A-Za-z0-9_.-]{1,40}")
