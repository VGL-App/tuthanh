package com.vglstudio.tuthanh.core.api.json

import com.vglstudio.tuthanh.core.api.LockReason
import java.time.DateTimeException
import java.time.LocalDate
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.MissingFieldException
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

private const val MAX_LOGGED_LENGTH = 64

/**
 * Content that a newer app version would understand. Broken content is an [IllegalArgumentException] instead, like
 * the exceptions of the JSON library, of `require` and of `AssetPath`.
 */
internal class UnsupportedContentException : Exception()

/** The non-blank text at [name], or null. Never throws, whatever this element is. */
internal fun JsonElement.text(name: String): String? = ((this as? JsonObject)?.get(name) as? JsonPrimitive)
    ?.takeIf { it.isString }
    ?.content
    ?.takeIf { it.isNotBlank() }

internal fun String?.required(): String {
    require(!isNullOrBlank()) { "missing text" }
    return this
}

internal inline fun <T : Any> List<T>.withCode(code: String, codeOf: (T) -> String): T =
    requireNotNull(firstOrNull { codeOf(it) == code }) { "unknown value" }

/** An unknown reason still means locked, so it never becomes null. */
internal fun lockReason(code: String?): LockReason? =
    code?.let { LockReason.entries.firstOrNull { reason -> reason.code == it } ?: LockReason.OTHER }

/** DateTimeParseException is not an IllegalArgumentException, so a bad date would escape the reader. */
internal fun date(text: String): LocalDate = try {
    LocalDate.parse(text)
} catch (e: DateTimeException) {
    throw IllegalArgumentException("bad date")
}

/** Names of missing fields, for the log. They are names of the DTO, never content of the answer. */
@OptIn(ExperimentalSerializationApi::class)
internal fun missingFields(error: IllegalArgumentException): String =
    (error as? MissingFieldException)?.let { " missing=${it.missingFields.joinToString(",")}" }.orEmpty()

/** The server writes ids and types, so a very long one is cut before it is logged. */
internal fun String?.forLog(): String? = this?.take(MAX_LOGGED_LENGTH)
