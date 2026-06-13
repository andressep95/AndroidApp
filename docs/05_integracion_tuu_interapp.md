# Integración TUU Inter-App (Comunicación con la Máquina POS)

La app de pago TUU Negocio expone una API basada en **Android Intents** para que aplicaciones integradoras puedan lanzar cobros y recibir el resultado. No existe un SDK de terceros para importar — la comunicación entera ocurre mediante `ActivityResultLauncher` e Intents con payload JSON.

> **Fuente oficial:** https://developers.tuu.cl/docs/integraci%C3%B3n-de-aplicaciones-de-pago-inter-app-new

---

## Requisito de Hardware

- La máquina TUU debe estar **aprobada, registrada y con llaves inyectadas** antes de procesar cualquier transacción.
- Requiere **SunmiPayHardwareService ≥ 3.3.96** instalado en el dispositivo.
- Requiere **conexión a internet activa** en el momento del cobro.

No existe modo de simulación sin hardware real. Durante desarrollo, utilizar el terminal físico en modo desarrollo (ver sección de entornos).

---

## Entornos: Paquetes de la App TUU

| Entorno | Package Name |
|---|---|
| Desarrollo | `com.haulmer.paymentapp.dev` |
| Producción | `com.haulmer.paymentapp` |

Usar una constante o `BuildConfig` para alternar entre ambos según el flavor de Gradle:

```kotlin
// En el módulo de datos (capa de datos)
object TuuConfig {
    const val PACKAGE_DEV  = "com.haulmer.paymentapp.dev"
    const val PACKAGE_PROD = "com.haulmer.paymentapp"

    // Alternar mediante BuildConfig.DEBUG o un flavor de Gradle
    val PACKAGE_NAME get() = if (BuildConfig.DEBUG) PACKAGE_DEV else PACKAGE_PROD
}
```

---

## Modelos de Datos (Kotlin Data Classes)

### Request

```kotlin
import com.google.gson.annotations.SerializedName

data class TuuPaymentRequest(
    val amount: Int,                          // Requerido: monto base (sin propina ni vuelto)
    val tip: Int = -1,                        // -1=no usar, 0=preguntar en app, >0=valor fijo
    val cashback: Int = -1,                   // -1=no usar, 0=preguntar, >0=valor fijo (solo débito)
    val method: Int = 0,                      // 0=preguntar, 1=crédito, 2=débito
    val installmentsQuantity: Int = 0,        // Solo para crédito
    val printVoucherOnApp: Boolean = true,    // true=imprime la app TUU, false=imprime la integradora
    val dteType: Int = 0,                     // 0,33,34,44,48,99
    val extraData: TuuExtraData
)

data class TuuExtraData(
    val taxIdnValidation: String = "",        // RUT del comercio (vacío o formato "11111111-1")
    val exemptAmount: Int = 0,               // Monto exento de IVA
    val netAmount: Int = 0,                  // Monto afecto (incluye IVA)
    val sourceName: String,                  // Nombre de la app integradora (max 50 chars)
    val sourceVersion: String,               // Versión de la app (max 20 chars)
    val customFields: List<TuuCustomField> = emptyList()
)

data class TuuCustomField(
    val name: String,    // Max 50 chars, sin "&" ni "/", sin espacios
    val value: String,   // Max 200 chars, sin "&" ni "/", sin espacios
    val print: Boolean   // Si se imprime en el voucher
)
```

### Response

```kotlin
data class TuuPaymentResponse(
    // Respuesta exitosa (RESULT_OK)
    val transactionStatus: Boolean,
    val sequenceNumber: String,          // 12 dígitos, identificador único de la transacción
    val printerVoucherCommerce: Boolean, // Si el terminal imprimió automáticamente
    val transactionTip: Int,
    val transactionCashback: Int,
    val extraData: TuuExtraData?         // Echo del extraData enviado
)

data class TuuPaymentError(
    // Respuesta de error (RESULT_CANCELED)
    val errorCode: Int,
    val errorMessage: String,
    val errorCodeOnApp: String? = null,  // Código ICE-XX (opcional, más detallado)
    val errorMessageOnApp: String? = null
)
```

---

## Implementación en la App Integradora (Kotlin)

### 1. Registrar el Launcher (en el Fragment o Activity)

```kotlin
private val paymentLauncher = registerForActivityResult(
    ActivityResultContracts.StartActivityForResult()
) { result ->
    when (result.resultCode) {
        Activity.RESULT_OK -> {
            val json = result.data?.getStringExtra("transactionResult") ?: return@registerForActivityResult
            val response = Gson().fromJson(json, TuuPaymentResponse::class.java)
            viewModel.onPaymentSuccess(response)
        }
        Activity.RESULT_CANCELED -> {
            val json = result.data?.getStringExtra("transactionResult")
            if (json != null) {
                val error = Gson().fromJson(json, TuuPaymentError::class.java)
                viewModel.onPaymentError(error)
            } else {
                viewModel.onPaymentCancelledByUser()
            }
        }
    }
}
```

### 2. Construir y Lanzar el Intent

```kotlin
fun launchTuuPayment(request: TuuPaymentRequest) {
    if (isFinishing || isDestroyed) return

    val packageManager = packageManager ?: return
    val sendIntent = packageManager.getLaunchIntentForPackage(TuuConfig.PACKAGE_NAME)

    if (sendIntent == null) {
        // La app TUU no está instalada en el dispositivo
        viewModel.onTuuAppNotFound()
        return
    }

    sendIntent.action = Intent.ACTION_SEND
    sendIntent.flags = 0  // Sin flags especiales — no usar FLAG_ACTIVITY_NEW_TASK
    sendIntent.putExtra(Intent.EXTRA_TEXT, Gson().toJson(request))
    sendIntent.type = "text/json"

    paymentLauncher.launch(sendIntent)
}
```

### 3. Ejemplo de Payload JSON de Request

```json
{
  "amount": 10000,
  "tip": 0,
  "cashback": -1,
  "method": 2,
  "installmentsQuantity": 0,
  "printVoucherOnApp": true,
  "dteType": 48,
  "extraData": {
    "taxIdnValidation": "12345678-9",
    "exemptAmount": 0,
    "netAmount": 10000,
    "sourceName": "App Estacionamiento",
    "sourceVersion": "1.0.0",
    "customFields": [
      { "name": "patente", "value": "ABCD12", "print": true },
      { "name": "tipoVehiculo", "value": "auto", "print": false }
    ]
  }
}
```

### 4. Ejemplo de Response Exitosa (RESULT_OK)

```json
{
  "transactionStatus": true,
  "sequenceNumber": "000000004719",
  "printerVoucherCommerce": true,
  "transactionTip": 0,
  "transactionCashback": 0,
  "extraData": {
    "taxIdnValidation": "12345678-9",
    "exemptAmount": 0,
    "netAmount": 10000,
    "sourceName": "App Estacionamiento",
    "sourceVersion": "1.0.0",
    "customFields": [
      { "name": "patente", "value": "ABCD12", "print": true }
    ]
  }
}
```

---

## Tabla Completa de Parámetros del Request

| Parámetro | Tipo | Requerido | Descripción |
|---|---|---|---|
| `amount` | Int | Sí | Monto base (no incluye propina ni vuelto). Máximo 12 dígitos. |
| `tip` | Int | No | `-1` no usar, `0` preguntar en app TUU, `>0` valor fijo |
| `cashback` | Int | No | `-1` no usar, `0` preguntar, `>0` valor fijo. Solo débito. |
| `method` | Int | No | `0` preguntar, `1` crédito, `2` débito |
| `installmentsQuantity` | Int | No | Cuotas. Solo aplica con `method=1` (crédito). |
| `printVoucherOnApp` | Boolean | No | `true`: TUU imprime. `false`: la app integradora imprime. |
| `dteType` | Int | No | Tipo de DTE: `0`, `33`, `34`, `44`, `48`, `99` |
| `extraData.taxIdnValidation` | String | No | RUT del comercio. Vacío o formato `11111111-1`. |
| `extraData.exemptAmount` | Int | No | Monto exento de impuesto. ≥ 0 |
| `extraData.netAmount` | Int | No | Monto afecto (incluye IVA). ≥ 0 |
| `extraData.sourceName` | String | Sí | Nombre de la app integradora. Max 50 chars. |
| `extraData.sourceVersion` | String | Sí | Versión de la app. Max 20 chars. |
| `extraData.customFields` | Array | No | Campos extra. Cada uno: `name` (max 50), `value` (max 200), `print`. Sin `&` ni `/`. |

---

## Códigos de Error Completos

### errorCode (errores de validación pre-transaccionales)

| Código | Mensaje | Causa |
|---|---|---|
| 1 | La app no soporta propina según configuración | Propina deshabilitada en el terminal |
| 2 | La app no soporta vuelto según configuración | Cashback deshabilitado |
| 3 | El método de pago no está definido | Valor de `method` inválido |
| 4 | El dispositivo no admite cuotas en este tipo | Cuotas en transacción no-crédito |
| 5 | El dispositivo no admite vuelto en este tipo | Cashback en transacción no-débito |
| 6 | El monto no fue especificado | `amount` ausente o < 0 |
| 7 | El monto excede el máximo permitido | Supera límite del terminal |
| 8 | No todos los atributos requeridos están presentes | Campos JSON faltantes |
| 9 | Error en proceso de pago | Fallo durante el procesamiento |
| 10 | La transacción fue cancelada | Usuario canceló en la app TUU |
| 11 | El Terminal no está correctamente configurado | No activado / no aprobado |
| 12 | Aprobado pero sin llaves cargadas | Falta inyección de llaves/certificados |
| 13 | El dispositivo no admite monto de más de 12 dígitos | Monto demasiado grande |
| 14 | El dispositivo no está conectado a internet | Sin red |
| 15 | No pudo obtener configuración desde la cuenta | Error de conexión con la cuenta |
| 16 | El rubro está en espera de asignación | Pendiente (esperar ~24h) |
| 17 | El rubro tuvo error durante la asignación | Error de asignación de canal |
| 18 | El tipo de documento electrónico no está definido | `dteType` inválido |
| 19 | El RUT indicado no coincide con el utilizado | `taxIdnValidation` no coincide |
| 20 | El SDK de Pagos no está instalado | SunmiPayHardwareService ausente o desactualizado |
| 21 | La app de Pago necesita actualizarse | App TUU desactualizada |
| I-01 | Problemas al procesar campos requeridos | `name` o `value` faltante en `customFields` |
| I-02 | Los campos superan el máximo de caracteres | Límite de chars en customField superado |
| I-03 | Formato no válido: caracteres reservados | `&` o `/` en customFields |
| I-04 | Los campos ingresados no son válidos | Valores en blanco en customField |

### errorCodeOnApp (diagnóstico extendido — serie ICE)

| Código | Causa |
|---|---|
| ICE-8 | JSON incompleto |
| ICE-10 | Cancelación de usuario |
| ICE-12 | Problema de credenciales/llaves |
| ICE-14 | Sin internet |
| ICE-20 | SDK de pagos no instalado |
| ICE-21 | Actualización obligatoria |
| ICE-23 | Error de formato en campo personalizado |
| ICE-25 | Denegación de permisos de Android |
| ICE-30 | Verificación de dispositivo pendiente (ventana de 48h) |
| ICE-31 | Asignación de rubro pendiente (ventana de 24h) |
| ICE-32 | Terminal suspendido |
| ICE-33 | Terminal desactivado (irreversible) |
| ICE-34 | Dispositivo no en stock |
| ICE-35 | Dispositivo no registrado |
| ICE-37 | Fallo en verificación de estado |
| ICE-43 | Estado de inyección desconocido |
| ICE-44 | Fallo en caché del flujo transaccional |
| ICE-45 | Configuración de llaves corrupta |
| ICE-46 | IPEK nulo/corrupto |
| ICE-47 | Sin configuración de pago |
| ICE-48 / ICE-49 | JSON malformado |
| ICE-50 | Terminal no aprobado para pagos |
| ICE-60 | Error de inicialización del Launcher |
| ICE-61 | Error de inicialización del servicio |

---

## Integración con MVVM + Clean Architecture

La lógica de lanzar el Intent de TUU **no pertenece al ViewModel ni al UseCase**. Requiere el contexto de la Activity, por lo que se modela como una abstracción en la capa de dominio:

```kotlin
// Capa de Dominio — contrato
interface PasarelaPagoTUU {
    fun lanzarPago(request: TuuPaymentRequest)
}

// Capa de Datos — implementación real (usa el Activity)
class TuuInterAppPasarela(
    private val activity: AppCompatActivity
) : PasarelaPagoTUU {

    private val launcher = activity.registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result -> handleResult(result) }

    var onSuccess: ((TuuPaymentResponse) -> Unit)? = null
    var onError: ((TuuPaymentError?) -> Unit)? = null

    override fun lanzarPago(request: TuuPaymentRequest) {
        val packageName = TuuConfig.PACKAGE_NAME
        val intent = activity.packageManager.getLaunchIntentForPackage(packageName) ?: run {
            onError?.invoke(null)
            return
        }
        intent.action = Intent.ACTION_SEND
        intent.flags = 0
        intent.putExtra(Intent.EXTRA_TEXT, Gson().toJson(request))
        intent.type = "text/json"
        launcher.launch(intent)
    }

    private fun handleResult(result: ActivityResult) {
        val json = result.data?.getStringExtra("transactionResult")
        if (result.resultCode == Activity.RESULT_OK && json != null) {
            onSuccess?.invoke(Gson().fromJson(json, TuuPaymentResponse::class.java))
        } else {
            onError?.invoke(json?.let { Gson().fromJson(it, TuuPaymentError::class.java) })
        }
    }
}
```

Durante desarrollo se puede usar un `MockPasarelaPagoTUU` que devuelve una respuesta simulada, tal como se hace con `MockImpresoraTUU` (ver `01_pos_android.md`).

---

## Notas Críticas de Implementación

1. **`setFlags(0)` es obligatorio.** Usar `FLAG_ACTIVITY_NEW_TASK` rompe el flujo de `ActivityResultLauncher`.
2. **El `registerForActivityResult` debe llamarse antes del `onStart` de la Activity** — nunca dentro de un `onClick`.
3. **El UUID de idempotencia se genera en la app integradora**, no en TUU. Usar `UUID.randomUUID().toString()` y guardarlo en Room como `PENDIENTE_SYNC` antes de lanzar el Intent.
4. **Si `transactionStatus = false` con `RESULT_OK`**: la transacción fue procesada pero rechazada por la red transaccional (fondos insuficientes, tarjeta bloqueada, etc.). No es un error de integración.
5. **Los `customFields` son ideales para incluir datos de negocio** como número de ticket, patente, o ID de reserva, y pueden aparecer en el voucher impreso si `print: true`.
