package com.example.androidapp.data.printer

interface PrinterService {
    suspend fun print(lines: List<PrintLine>): PrintResult
}

sealed class PrintLine {
    data class Text(
        val content: String,
        val align: Align = Align.LEFT,
        val bold: Boolean = false,
        val size: TextSize = TextSize.NORMAL,
    ) : PrintLine()
    data object Divider : PrintLine()
    data object LineFeed : PrintLine()
    data object Cut : PrintLine()
}

enum class Align { LEFT, CENTER, RIGHT }

enum class TextSize { NORMAL, LARGE }

sealed class PrintResult {
    data object Success : PrintResult()
    data class Error(val message: String) : PrintResult()
}
