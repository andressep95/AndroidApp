package com.example.androidapp.data.printer

object EscPosBuilder {

    private const val PRINTER_WIDTH = 32

    // ESC/POS command bytes
    private val ESC = 0x1B.toByte()
    private val GS  = 0x1D.toByte()

    private val INIT        = byteArrayOf(ESC, 0x40)                       // Initialize printer
    private val ALIGN_LEFT  = byteArrayOf(ESC, 0x61, 0x00)
    private val ALIGN_CENTER= byteArrayOf(ESC, 0x61, 0x01)
    private val ALIGN_RIGHT = byteArrayOf(ESC, 0x61, 0x02)
    private val BOLD_ON     = byteArrayOf(ESC, 0x45, 0x01)
    private val BOLD_OFF    = byteArrayOf(ESC, 0x45, 0x00)
    private val SIZE_NORMAL = byteArrayOf(GS, 0x21, 0x00)
    private val SIZE_LARGE  = byteArrayOf(GS, 0x21, 0x11)                  // Double width + height
    private val LINE_FEED   = byteArrayOf(0x0A)
    private val CUT         = byteArrayOf(GS, 0x56, 0x41, 0x10)           // Partial cut with feed

    fun build(lines: List<PrintLine>): ByteArray {
        val buffer = mutableListOf<ByteArray>()
        buffer += INIT

        for (line in lines) {
            when (line) {
                is PrintLine.Text -> {
                    buffer += when (line.align) {
                        Align.LEFT   -> ALIGN_LEFT
                        Align.CENTER -> ALIGN_CENTER
                        Align.RIGHT  -> ALIGN_RIGHT
                    }
                    buffer += if (line.size == TextSize.LARGE) SIZE_LARGE else SIZE_NORMAL
                    if (line.bold) buffer += BOLD_ON
                    buffer += (line.content + "\n").toByteArray(Charsets.ISO_8859_1)
                    if (line.bold) buffer += BOLD_OFF
                    buffer += SIZE_NORMAL
                }
                is PrintLine.Divider -> {
                    buffer += ALIGN_LEFT
                    buffer += SIZE_NORMAL
                    buffer += ("-".repeat(PRINTER_WIDTH) + "\n").toByteArray(Charsets.ISO_8859_1)
                }
                is PrintLine.LineFeed -> buffer += LINE_FEED
                is PrintLine.Cut      -> buffer += CUT
            }
        }

        return buffer.fold(ByteArray(0)) { acc, bytes -> acc + bytes }
    }
}
