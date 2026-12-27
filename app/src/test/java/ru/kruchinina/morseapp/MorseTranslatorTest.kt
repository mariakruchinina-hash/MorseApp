package ru.kruchinina.morseapp

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MorseTranslatorTest {
    private val ruSymbols = File("src/main/assets/morse_ru.txt").readLines().map { parseSymbol(it) }
    private val enSymbols = File("src/main/assets/morse_en.txt").readLines().map { parseSymbol(it) }
    private val russian = MorseTranslator(ruSymbols)
    private val english = MorseTranslator(enSymbols)

    @Test
    fun encodeWords() {
        assertEquals(".--. .-. .. .-- . - / -- .. .-.", russian.encode("Привет мир"))
        assertEquals("... --- ...", english.encode("sos"))
    }

    @Test
    fun decodeWords() {
        assertEquals("ПРИВЕТ МИР", russian.decode(".--. .-. .. .-- . - / -- .. .-."))
        assertEquals("SOS", english.decode("  ...   ---  ... "))
    }

    @Test
    fun everySymbolThereAndBack() {
        for (symbol in enSymbols) {
            assertEquals(symbol.char.toString(), english.decode(symbol.code))
        }
        for (symbol in ruSymbols.filter { it.char != ')' }) {
            assertEquals(symbol.char.toString(), russian.decode(symbol.code))
        }
    }

    @Test
    fun yoIsReplaced() {
        assertEquals(russian.encode("ЕЖ"), russian.encode("ёж"))
    }

    @Test
    fun unknownSymbols() {
        assertEquals(setOf('W', '%'), russian.findUnknown("да w %"))
        assertEquals("-.. .-", russian.encode("да w %"))
        assertEquals("#", russian.decode(".-.-.-.-"))
    }

    @Test
    fun morseIsRecognized() {
        assertTrue(russian.isMorse(".- / -..."))
        assertTrue(russian.isMorse(".— –"))
        assertFalse(russian.isMorse("а-б"))
    }

    @Test
    fun timings() {
        assertArrayEquals(longArrayOf(0, 100, 100, 300), makeTimings(".-"))
        assertArrayEquals(longArrayOf(0, 100, 300, 100, 700, 300), makeTimings(". . / -"))
        assertEquals(0, makeTimings("/").size)
    }
}
