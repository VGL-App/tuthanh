package com.vglstudio.tuthanh.core.api.fake

import com.vglstudio.tuthanh.core.assets.AssetFailureReason
import com.vglstudio.tuthanh.core.assets.AssetPath
import com.vglstudio.tuthanh.core.assets.AssetResult
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BundledAssetSourceTest {
    @get:Rule
    val temporary = TemporaryFolder()

    private val book = AssetPath("audio/v1/w_shu.m4a")
    private val person = AssetPath("audio/v1/w_ren.m4a")
    private val notPacked = AssetPath("audio/v1/w_nobody.m4a")
    private val reported = mutableListOf<String>()

    private val folder by lazy { File(temporary.root, "bundled-assets") }
    private val source by lazy { BundledAssetSource(folder, { reported += it }) }

    private fun packed(path: AssetPath): ByteArray = File("src/main/resources/fake-assets/${path.value}").readBytes()

    private fun AssetResult?.file(): File = (this as AssetResult.Ready).file

    private fun filesIn(folder: File): List<String> =
        folder.walkTopDown().filter { it.isFile }.map { it.relativeTo(folder).path }.toList()

    @Test
    fun packedFile_isCopiedWhole() = runTest {
        assertArrayEquals(packed(book), source.find(book).file().readBytes())
        // Only the file itself: no temporary copy is left.
        assertEquals(listOf(book.value), filesIn(folder))
    }

    @Test
    fun secondLoad_usesTheSameCopy() = runTest {
        val first = source.find(book).file()
        first.setLastModified(1_000_000)
        assertEquals(first, source.find(book).file())
        assertEquals(1_000_000, first.lastModified())
    }

    @Test
    fun manyLoadsAtOnce_allGetTheWholeFile() = runTest {
        val files = List(20) { async(Dispatchers.IO) { source.find(book).file().readBytes() } }.awaitAll()
        files.forEach { assertArrayEquals(packed(book), it) }
        assertEquals(listOf(book.value), filesIn(folder))
    }

    /** The control next to it: the same source does have the packed file. */
    @Test
    fun fileNotPacked_isLeftToTheNextSource() = runTest {
        assertNull(source.find(notPacked))
        source.find(book).file()
    }

    @Test
    fun eachReason_canBePlanned() = runTest {
        AssetFailureReason.entries.forEach { reason ->
            source.fail(book, reason)
            assertEquals(AssetResult.Unavailable(reason), source.find(book))
        }
    }

    @Test
    fun onlyNetworkFailures_areReported() = runTest {
        source.fail(book, AssetFailureReason.NOT_FOUND)
        source.find(book)
        source.fail(book, AssetFailureReason.OTHER)
        source.find(book)
        assertEquals(emptyList<String>(), reported)
        source.fail(book, AssetFailureReason.NETWORK)
        repeat(2) { source.find(book) }
        // Every failed load, as a real download does, and never the path.
        assertEquals(listOf("bundled-assets", "bundled-assets"), reported)
    }

    @Test
    fun plannedFailure_isForOnePathUntilItRecovers() = runTest {
        source.find(book).file()
        source.fail(book, AssetFailureReason.NETWORK)
        // Even with a copy there.
        assertEquals(AssetResult.Unavailable(AssetFailureReason.NETWORK), source.find(book))
        source.find(person).file()
        source.recover(book)
        source.find(book).file()
    }

    @Test
    fun fileNotPacked_canFailToo() = runTest {
        source.fail(notPacked, AssetFailureReason.NOT_FOUND)
        assertEquals(AssetResult.Unavailable(AssetFailureReason.NOT_FOUND), source.find(notPacked))
    }

    @Test
    fun copyThatCannotBeWritten_isUnavailable() = runTest {
        folder.writeText("a file where the folder should be")
        assertEquals(AssetResult.Unavailable(AssetFailureReason.OTHER), source.find(book))
    }

    @Test
    fun fakeRemoteAssets_hasThePackedFilesOnly() = runTest {
        val assets = FakeRemoteAssets(source)
        assertArrayEquals(packed(book), assets.load(book).file().readBytes())
        assertEquals(AssetResult.Unavailable(AssetFailureReason.NOT_FOUND), assets.load(notPacked))
        source.fail(book, AssetFailureReason.NETWORK)
        assertEquals(AssetResult.Unavailable(AssetFailureReason.NETWORK), assets.load(book))
    }
}
