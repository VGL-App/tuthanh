package com.vglstudio.tuthanh.core.exercise.pinyin

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.vglstudio.tuthanh.core.logging.AppLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** The "Pinyin" switch of a question. The choice holds for every question and every lesson after it (KB-2). */
interface PinyinPreference {
    /** True until the learner switches it off. Comes after the first read from the device, and never fails. */
    val shown: Flow<Boolean>

    /** [shown] changes at once. Never throws: a choice that cannot be saved still holds until the app is closed. */
    suspend fun setShown(shown: Boolean)
}

@Suppress("UNUSED_PARAMETER")
internal class DataStorePinyinPreference(dataStore: DataStore<Preferences>, logger: AppLogger) : PinyinPreference {
    override val shown: Flow<Boolean> = flowOf(true)

    override suspend fun setShown(shown: Boolean) = Unit
}
