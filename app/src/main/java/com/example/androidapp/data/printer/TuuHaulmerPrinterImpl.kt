package com.example.androidapp.data.printer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// com.pos.sdk is a system shared library on the Kozen/Haulmer P8 Neo device.
// It is declared in <uses-library> so the classloader can find it at runtime,
// but the DEX-format jar cannot be linked at compile time → use reflection.
class TuuHaulmerPrinterImpl : PrinterService {

    override suspend fun print(lines: List<PrintLine>): PrintResult = withContext(Dispatchers.IO) {
        runCatching {
            val bytes        = EscPosBuilder.build(lines)
            val printerClass = Class.forName("com.pos.sdk.printer.PosPrinter")
            val printer      = printerClass.getMethod("open").invoke(null)
                ?: return@withContext PrintResult.Error("Impresora no disponible")
            val code = printerClass
                .getMethod("printRawData", ByteArray::class.java)
                .invoke(printer, bytes) as? Int ?: -1
            if (code == 0) PrintResult.Success
            else PrintResult.Error("Error de impresión (código $code)")
        }.getOrElse { e ->
            PrintResult.Error(e.message ?: "Error al imprimir")
        }
    }
}
