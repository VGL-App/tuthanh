package com.vglstudio.tuthanh

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

/**
 * The backup rules of the app exclude all data (ADR-1003, decision 2). Each domain is listed: the rules do not rely on
 * `root` covering the others. The working directory of a unit test is the module directory.
 */
class BackupRulesTest {
    private fun rules(name: String): Element {
        val file = File("src/main/res/xml/$name")
        assertTrue("Missing ${file.absolutePath}", file.isFile)
        return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).documentElement
    }

    private fun Element.all(tag: String): List<Element> {
        val nodes = getElementsByTagName(tag)
        return (0 until nodes.length).map { nodes.item(it) as Element }
    }

    private fun assertExcludesEverything(section: Element) {
        val excluded = section.all("exclude")
            .filter { it.getAttribute("path") == "." }
            .map { it.getAttribute("domain") }
        assertEquals(section.tagName, EVERY_DOMAIN, excluded.toSet())
        assertEquals("include in ${section.tagName}", 0, section.all("include").size)
    }

    @Test
    fun fullBackup_excludesEveryDomain() {
        val rules = rules("backup_rules.xml")
        assertEquals("full-backup-content", rules.tagName)
        assertExcludesEverything(rules)
    }

    @Test
    fun dataExtraction_excludesEveryDomainInBothSections() {
        val rules = rules("data_extraction_rules.xml")
        assertEquals("data-extraction-rules", rules.tagName)
        assertExcludesEverything(rules.all("cloud-backup").single())
        assertExcludesEverything(rules.all("device-transfer").single())
    }

    private companion object {
        val EVERY_DOMAIN = setOf(
            "root",
            "file",
            "database",
            "sharedpref",
            "external",
            "device_root",
            "device_file",
            "device_database",
            "device_sharedpref",
        )
    }
}
