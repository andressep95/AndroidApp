# Componente: Cliente Nativo — Terminal POS (Android)

El terminal físico ejecuta una aplicación móvil nativa diseñada bajo el paradigma moderno de Android. Su principal objetivo es la ejecución inmediata del flujo de negocio **sin depender de una conexión constante a la red** (Offline-First).

> Para el detalle del protocolo de cobro con la app TUU ver `05_integracion_tuu_interapp.md`.

---

## Tecnologías Clave

| Capa | Tecnología | Justificación |
|---|---|---|
| Lenguaje | Kotlin 2.x | Soporte *Kotlin-first* de Google, tipado seguro, interoperabilidad Java |
| UI | Jetpack Compose | Framework declarativo 100% nativo, sin XML obsoletos |
| Persistencia local | Room ORM (sobre SQLite) | Validación de SQL en tiempo de compilación, soporte async nativo |
| Concurrencia | Kotlin Coroutines & Flow | Tareas asíncronas en hilos secundarios, UI fluida a 60 FPS |
| Autenticación | AWS Amplify SDK + AWS Cognito | Persistencia cifrada de JWT, refresco automático de sesión |

---

## Patrón de Arquitectura Interna: MVVM + Clean Architecture

```
┌─────────────────────────────────────────┐
│          Capa de Presentación (UI)       │
│   Funciones @Composable de Jetpack      │
│   Compose reactivas al estado del VM    │
├─────────────────────────────────────────┤
│           Capa de Dominio               │
│   Reglas de negocio puras               │
│   Casos de Uso (Use Cases)              │
│   Interfaces de abstracción de hardware │
├─────────────────────────────────────────┤
│           Capa de Datos                 │
│   Repositorios (Room ↔ API Backend)     │
│   DAOs de Room                          │
│   Clientes HTTP (Retrofit/Ktor)         │
└─────────────────────────────────────────┘
```

---

## Base de Datos Local: Room ORM (SQLite)

Room actúa como la capa de persistencia *offline-first*. Almacena las operaciones localmente hasta que puedan sincronizarse con el backend central.

### Esquema local sugerido

```kotlin
@Entity(tableName = "operaciones")
data class OperacionEntity(
    @PrimaryKey val idTransaccion: String,      // UUID v4 generado localmente
    val idMaquina: String,
    val monto: Long,                            // En centavos para evitar flotantes
    val estado: EstadoOperacion,               // CULMINADA | CANCELADA | PENDIENTE_SYNC
    val fechaOperacion: Long,                  // Epoch millis
    val sincronizado: Boolean = false
)

enum class EstadoOperacion { CULMINADA, CANCELADA, PENDIENTE_SYNC }
```

### DAO de ejemplo

```kotlin
@Dao
interface OperacionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(operacion: OperacionEntity)

    @Query("SELECT * FROM operaciones WHERE sincronizado = 0")
    fun pendientesDeSincro(): Flow<List<OperacionEntity>>

    @Query("UPDATE operaciones SET sincronizado = 1 WHERE idTransaccion = :uuid")
    suspend fun marcarSincronizado(uuid: String)
}
```

---

## Estrategia de Abstracción de Hardware

Para desacoplar el desarrollo del acceso al dispositivo físico se usa **Inversión de Dependencias**. Esto permite desarrollar y testear en emuladores AVD sin tener la Máquina TUU física.

```kotlin
// Capa de Dominio — contrato del hardware
interface ImpresoraTUU {
    suspend fun imprimirVaucher(operacionId: String, monto: Long): Boolean
}

// Capa de Datos — Mock para desarrollo/emulador
class MockImpresoraTUU : ImpresoraTUU {
    override suspend fun imprimirVaucher(operacionId: String, monto: Long): Boolean {
        kotlinx.coroutines.delay(1000) // Simula latencia del hardware
        android.util.Log.d("HardwareMock", "Simulando impresión para op: $operacionId")
        return true
    }
}

// Capa de Datos — Implementación real (fases avanzadas)
class RealImpresoraTUU(private val sdkFabricante: SdkImpresoraHaulmer) : ImpresoraTUU {
    override suspend fun imprimirVaucher(operacionId: String, monto: Long): Boolean {
        return sdkFabricante.print(operacionId, monto)
    }
}
```

### Flujo de activación por fase

| Fase | Implementación inyectada | Entorno |
|---|---|---|
| Desarrollo inicial | `MockImpresoraTUU` | AVD en Android Studio |
| QA / Staging | `RealImpresoraTUU` | ADB over Wi-Fi o USB |
| Producción | `RealImpresoraTUU` | Terminal TUU físico |

Un inyector de dependencias (Hilt o Koin) gestiona el swap entre implementaciones según el *build flavor* activo.
