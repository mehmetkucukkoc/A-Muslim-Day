package com.example.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Every translated core_strings.xml must have the same keys and placeholders as the English base. */
class StringsTest {

    private fun res(): File {
        val candidates = listOf(File("src/main/res"), File("app/src/main/res"))
        return candidates.first { it.isDirectory }
    }

    private fun load(f: File): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(f)
        val nodes = doc.getElementsByTagName("string")
        return (0 until nodes.length).associate {
            val e = nodes.item(it)
            e.attributes.getNamedItem("name").nodeValue to e.textContent
        }
    }

    private val placeholder = Regex("%(\\d+\\$)?[sd]")

    @Test
    fun everyLanguageHasEveryKeyWithSamePlaceholders() {
        val base = load(File(res(), "values/core_strings.xml"))
        assertTrue(base.size > 300)
        val folders = res().listFiles { f -> f.name.startsWith("values-") && File(f, "core_strings.xml").exists() }!!
        assertEquals(9, folders.size)
        for (folder in folders) {
            val tr = load(File(folder, "core_strings.xml"))
            assertEquals("missing keys in ${folder.name}: ${base.keys - tr.keys}", emptySet<String>(), base.keys - tr.keys)
            for ((k, v) in base) {
                val a = placeholder.findAll(v).map { it.value }.sorted().toList()
                val b = placeholder.findAll(tr.getValue(k)).map { it.value }.sorted().toList()
                assertEquals("placeholder mismatch ${folder.name}/$k", a, b)
                assertTrue("empty ${folder.name}/$k", tr.getValue(k).isNotBlank())
            }
        }
    }
}
