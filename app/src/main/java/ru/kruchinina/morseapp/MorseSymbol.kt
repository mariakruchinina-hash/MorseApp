package ru.kruchinina.morseapp

import android.content.Context

data class MorseSymbol(
    val char: Char,
    val code: String
)

fun loadSymbols(context: Context, fileName: String): List<MorseSymbol> {
    return context.assets.open(fileName).bufferedReader().readLines().map { parseSymbol(it) }
}

fun parseSymbol(line: String): MorseSymbol {
    val parts = line.split(" ")
    return MorseSymbol(parts[0][0], parts[1])
}
