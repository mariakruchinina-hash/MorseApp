package ru.kruchinina.morseapp

const val DOT = 100L

// на чётных местах паузы, на нечётных сигналы, всё в миллисекундах
fun makeTimings(code: String): LongArray {
    val timings = mutableListOf<Long>()
    var pause = 0L
    for (c in code) {
        when (c) {
            '.', '-' -> {
                timings.add(pause)
                timings.add(if (c == '.') DOT else DOT * 3)
                pause = DOT
            }
            ' ' -> if (pause == DOT) pause = DOT * 3
            '/' -> pause = DOT * 7
        }
    }
    return timings.toLongArray()
}
