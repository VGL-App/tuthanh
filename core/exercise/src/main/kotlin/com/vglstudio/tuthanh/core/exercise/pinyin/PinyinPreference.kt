package com.vglstudio.tuthanh.core.exercise.pinyin

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.vglstudio.tuthanh.core.logging.AppLogger
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen

/** The "Pinyin" switch of a question. The choice holds for every question and every lesson after it (KB-2). */
interface PinyinPreference {
    /** True until the learner switches it off. Comes after the first read from the device, and never fails. */
    val shown: Flow<Boolean>

    /** [shown] changes at once. Never throws: a choice that cannot be saved still holds until the app is closed. */
    suspend fun setShown(shown: Boolean)
}

@Singleton
internal class DataStorePinyinPreference @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val logger: AppLogger,
) : PinyinPreference {
    /** What was chosen since the app started. Null while only the saved choice counts. */
    private val chosen = MutableStateFlow<Boolean?>(null)

    private val saved: Flow<Boolean> = dataStore.data
        .retryWhen { cause, attempt ->
            if (cause !is IOException) return@retryWhen false
            if (attempt == 0L) logger.warn(TAG, "Could not read the switch", cause)
            emit(emptyPreferences())
            delay(min(1_000L shl attempt.coerceAtMost(5).toInt(), MAX_RETRY_DELAY_MILLIS))
            true
        }
        .map { it[SHOWN_KEY] ?: true }

    @OptIn(ExperimentalCoroutinesApi::class)
    override val shown: Flow<Boolean> =
        chosen.flatMapLatest { choice -> if (choice == null) saved else flowOf(choice) }.distinctUntilChanged()

    override suspend fun setShown(shown: Boolean) {
        chosen.value = shown
        logger.info(TAG, "Pinyin shown: $shown")
        try {
            dataStore.edit { it[SHOWN_KEY] = shown }
        } catch (error: IOException) {
            logger.warn(TAG, "Could not save the switch", error)
        }
    }

    private companion object {
        const val TAG = "exercise"
        val SHOWN_KEY = booleanPreferencesKey("exercise_pinyin_shown")
        const val MAX_RETRY_DELAY_MILLIS = 30_000L
    }
}
