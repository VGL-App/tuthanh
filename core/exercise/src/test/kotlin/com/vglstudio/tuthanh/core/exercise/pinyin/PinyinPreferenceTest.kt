package com.vglstudio.tuthanh.core.exercise.pinyin

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.preferencesOf
import com.vglstudio.tuthanh.core.logging.LogLevel
import com.vglstudio.tuthanh.core.logging.RecordingAppLogger
import java.io.File
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PinyinPreferenceTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val logger = RecordingAppLogger()

    private val warnings get() = logger.entries.count { it.level == LogLevel.WARN }

    /** One start of the app, with a store of its own on the same file. */
    private suspend fun <T> start(file: File, use: suspend (PinyinPreference) -> T): T {
        val job = Job()
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
        return try {
            use(DataStorePinyinPreference(store, logger))
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test
    fun choice_isKeptForTheNextStart() = runTest {
        val file = File(folder.root, "test.preferences_pb")
        assertTrue("shown at first", start(file) { it.shown.first() })

        start(file) { it.setShown(false) }
        assertFalse(start(file) { it.shown.first() })

        start(file) { it.setShown(true) }
        assertTrue(start(file) { it.shown.first() })
    }

    @Test
    fun choiceThatCannotBeSaved_stillHoldsAndIsLogged() = runTest {
        val preference = DataStorePinyinPreference(BrokenStore { }, logger)
        val seen = mutableListOf<Boolean>()
        backgroundScope.launch { preference.shown.collect { seen += it } }
        runCurrent()

        preference.setShown(false)
        runCurrent()

        assertEquals(listOf(true, false), seen)
        assertEquals(1, warnings)
    }

    /** The switch must not wait for the disk. */
    @Test
    fun choice_showsBeforeItIsSaved() = runTest {
        val preference = DataStorePinyinPreference(BrokenStore { awaitCancellation() }, logger)
        backgroundScope.launch { preference.setShown(false) }
        runCurrent()

        assertFalse(preference.shown.first())
    }

    @Test
    fun savedChoice_comesOnceItCanBeRead() = runTest {
        val preference = DataStorePinyinPreference(LateStore(failures = 2), logger)

        assertEquals(listOf(true, false), preference.shown.take(2).toList())
        assertEquals("not one line for each try", 1, warnings)
    }
}

/** Reads nothing; a write runs [beforeWrite] and fails. */
private class BrokenStore(private val beforeWrite: suspend () -> Unit) : DataStore<Preferences> {
    override val data: Flow<Preferences> = flow {
        emit(preferencesOf())
        awaitCancellation()
    }

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences {
        beforeWrite()
        throw IOException("disk write failed")
    }
}

/** Holds the choice "hidden", but the first [failures] reads fail. */
private class LateStore(private var failures: Int) : DataStore<Preferences> {
    private val stored = preferencesOf(booleanPreferencesKey("exercise_pinyin_shown") to false)

    override val data: Flow<Preferences> = flow {
        if (failures-- > 0) throw IOException("disk read failed")
        emit(stored)
    }

    override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences = transform(stored)
}
