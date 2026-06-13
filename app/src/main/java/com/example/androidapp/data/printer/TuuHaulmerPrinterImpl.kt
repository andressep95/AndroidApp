package com.example.androidapp.data.printer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// com.pos.sdk is a system shared library on the Kozen/Haulmer P8 Neo device.
// Declared in <uses-library> so the classloader finds it at runtime;
// the DEX jar cannot be linked at compile time → reflection.
//
// The printer does NOT speak ESC/POS. SDK native flow:
//   open() → cleanCache() → addTextToCurCache(wholeTicket) → print()
//
// IMPORTANT: one call per ticket — multiple calls create separate print
// blocks each with its own large top/bottom margin, causing huge spacing.
class TuuHaulmerPrinterImpl : PrinterService {

    override suspend fun print(lines: List<PrintLine>): PrintResult = withContext(Dispatchers.IO) {
        runCatching {
            val cls     = Class.forName("com.pos.sdk.printer.PosPrinter")
            val printer = cls.getMethod("open").invoke(null)
                ?: return@withContext PrintResult.Error("Impresora no disponible")

            cls.getMethod("cleanCache").invoke(printer)

            // Reduce font size and line spacing; skip printStep (zero breaks paper advance)
            runCatching {
                val pCls   = Class.forName("com.pos.sdk.printer.PosPrinter\$Parameters")
                val params = cls.getMethod("getParameters").invoke(printer)!!
                params.javaClass.getMethod("setFontSize",  Int::class.java).invoke(params, 24)
                params.javaClass.getMethod("setLineSpace", Int::class.java).invoke(params, 2)
                cls.getMethod("setParameters", pCls).invoke(printer, params)
            }

            val sb = StringBuilder()
            for (line in lines) {
                when (line) {
                    is PrintLine.Text     -> sb.append(renderText(line)).append("\n")
                    is PrintLine.Divider  -> sb.append("-".repeat(WIDTH)).append("\n")
                    is PrintLine.LineFeed -> sb.append("\n")
                    is PrintLine.Cut      -> {}
                }
            }

            cls.getMethod("addTextToCurCache", String::class.java).invoke(printer, sb.toString())

            val code = cls.getMethod("print").invoke(printer) as? Int ?: -1
            if (code == 0) PrintResult.Success
            else PrintResult.Error("Error de impresión (código $code)")
        }.getOrElse { e ->
            PrintResult.Error(e.message ?: "Error al imprimir")
        }
    }

    private fun renderText(line: PrintLine.Text): String {
        val c = line.content
        return when (line.align) {
            Align.LEFT   -> c
            Align.CENTER -> c.padStart((WIDTH + c.length) / 2)
            Align.RIGHT  -> c.padStart(WIDTH)
        }
    }

    companion object {
        private const val WIDTH = 32
    }
}
