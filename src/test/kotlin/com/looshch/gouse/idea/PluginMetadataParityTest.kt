package com.looshch.gouse.idea

import java.util.Properties
import kotlin.text.Charsets.ISO_8859_1
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

class PluginMetadataParityTest {
    @Test
    fun `plugin requires a Go-capable IDE without requiring the Go plugin`() {
        val pluginXml = loadResourceText("META-INF/plugin.xml")

        assertContains(pluginXml, "<depends>com.intellij.modules.platform</depends>")
        assertContains(pluginXml, "<depends>com.intellij.modules.go-capable</depends>")
        assertFalse("<depends>org.jetbrains.plugins.go</depends>" in pluginXml)
    }

    @Test
    fun `apply gouse intention does not reference go plugin implementation classes`() {
        val classBytes = loadResourceBytes("com/looshch/gouse/idea/intentions/ApplyGouseIntention.class")
        val classText = classBytes.toString(ISO_8859_1)

        assertFalse("com/goide/" in classText)
    }

    @Test
    fun `plugin xml uses parity command title wording`() {
        val pluginXml = loadResourceText("META-INF/plugin.xml")

        assertContains(pluginXml, "gouse: Toggle ‘declared and not used’ errors")
    }

    @Test
    fun `messages keep gouse path wording parity`() {
        val properties = loadBundle()

        assertEquals(
            "The configured gouse.path does not point to an executable: {0}",
            properties.getProperty("error.configured.path"),
        )
        assertEquals(
            "gouse was installed, but the executable is still not reachable. Set gouse.path or add your Go bin directory to PATH.",
            properties.getProperty("error.gouse.installed.but.unreachable"),
        )
    }

    private fun loadBundle(): Properties {
        val properties = Properties()
        val stream = javaClass.classLoader.getResourceAsStream("messages/GouseBundle.properties")
        assertNotNull(stream, "Could not load messages/GouseBundle.properties")
        stream.use { properties.load(it) }
        return properties
    }

    private fun loadResourceText(path: String): String {
        val stream = javaClass.classLoader.getResourceAsStream(path)
        assertNotNull(stream, "Could not load resource: $path")
        return stream.bufferedReader().use { it.readText() }
    }

    private fun loadResourceBytes(path: String): ByteArray {
        val stream = javaClass.classLoader.getResourceAsStream(path)
        assertNotNull(stream, "Could not load resource: $path")
        return stream.use { it.readBytes() }
    }
}
