package ru.kruchinina.morseapp

class MorseTranslator(private val symbols: List<MorseSymbol>) {

    fun isMorse(text: String): Boolean {
        return prepare(text).all { it in ".-/ " }
    }

    fun encode(text: String): String {
        return prepare(text).split(" ")
            .map { word -> word.mapNotNull { findCode(it) }.joinToString(" ") }
            .filter { it.isNotEmpty() }
            .joinToString(" / ")
    }

    fun decode(code: String): String {
        return prepare(code).split("/")
            .map { word ->
                word.split(" ").filter { it.isNotEmpty() }.map { findChar(it) }
            }
            .filter { it.isNotEmpty() }
            .joinToString(" ") { it.joinToString("") }
    }

    fun findUnknown(text: String): Set<Char> {
        return prepare(text).filter { it != ' ' && findCode(it) == null }.toSet()
    }

    fun prepare(text: String): String {
        return text.trim().uppercase()
            .replace('Ё', 'Е')
            .replace('—', '-')
            .replace('–', '-')
            .replace('«', '"')
            .replace('»', '"')
            .replace('\n', ' ')
    }

    private fun findCode(char: Char): String? {
        return symbols.find { it.char == char }?.code
    }

    private fun findChar(code: String): Char {
        return symbols.find { it.code == code }?.char ?: UNKNOWN
    }

    companion object {
        const val UNKNOWN = '#'
    }
}
