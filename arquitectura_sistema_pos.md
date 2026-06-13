# Especificación de Arquitectura de Software: Sistema de Gestión de Operaciones POS

Este documento detalla la arquitectura técnica para el sistema de gestión de operaciones de los terminales de pago (POS) **Máquinas TUU Haulmer**. El sistema adopta un enfoque híbrido distribuido, priorizando la resiliencia en el extremo (*Edge*) mediante una estrategia *Offline-First*, un backend unificado con autenticación centralizada y un panel de control web reactivo.

---

## 1. Vista General de la Arquitectura

El sistema está compuesto por cuatro componentes principales interconectados, diseñados para garantizar alta disponibilidad en terreno, seguridad transaccional e integridad de datos:

1. **Cliente Nativo (Terminal POS - Android):** El ejecutor principal de cara al usuario. Opera localmente utilizando una base de datos embebida ligera para asegurar la continuidad operativa bajo condiciones de conectividad inestable.
2. **Backend Central (API Gateway & Ingestor):** El punto en común de procesamiento de datos. Actúa como el espejo de sincronización de las máquinas, valida la seguridad de las capas cliente y expone los datos para el panel web.
3. **Cliente Web (Dashboard - React):** La interfaz de visualización y control de operaciones. Consume de manera exclusiva los datos del backend para proveer métricas, reportería e históricos en tiempo real.
4. **Base de Datos Central (PostgreSQL):** La fuente de la verdad histórica del negocio. Centraliza toda la información procesada y consolidada por el backend.

```
+------------------------+             +------------------------+
|  Cliente Nativo POS    |             |   Cliente Web Admin    |
|   (Android + Room)     |             |     (React SPA)        |
+-----------+------------+             +-----------+------------+
            |                                      |
      HTTPS / JWT Auth                       HTTPS / JWT Auth
            |                                      |
            +-----------------+  +-----------------+
                              |  |
                              v  v
                    +--------------------+
                    |   Backend Central  |
                    | (API / Sincro Node)|
                    +---------+----------+
                              |
                    JDBC / Connection
                              |
                              v  v
                    +--------------------+
                    | Base de Datos Central|
                    |    (PostgreSQL)    |
                    +--------------------+
```

---

## 2. Capa de Cliente Nativo (Terminal POS)

El terminal físico ejecuta una aplicación móvil nativa diseñada bajo el paradigma moderno de desarrollo de Android. Su principal objetivo es la ejecución inmediata del flujo de negocio sin depender de una conexión constante a la red.

### Tecnologías Clave

- **Lenguaje principal:** Kotlin (Versión 2.x). Seleccionado por su soporte prioritario (*Kotlin-first*) por parte de Google, interoperabilidad total con Java y tipado seguro que mitiga los errores en tiempo de ejecución.
- **Interfaz de Usuario (UI):** Jetpack Compose. Framework moderno y declarativo que permite construir vistas reactivas de forma 100% nativa. No utiliza XML obsoletos, lo que agiliza la manipulación de estados de UI complejos.
- **Persistencia Local:** Room ORM (sobre SQLite). Abstracción oficial de Google sobre la base de datos relacional local. Proporciona validación de consultas SQL en tiempo de compilación y soporte nativo para programación asíncrona.
- **Concurrencia:** Kotlin Coroutines & Flow. Mecanismo ligero para gestionar tareas asíncronas en hilos secundarios (como lecturas de BD local y peticiones de red), manteniendo la interfaz de usuario fluida a 60 FPS.
- **Autenticación & Sesión:** AWS Amplify SDK (Android) + AWS Cognito. Encargado de la persistencia cifrada de tokens JWT locales y del refresco automático de las sesiones directamente contra la nube.

### Patrón de Arquitectura Interna

Se implementa **MVVM (Model-View-ViewModel)** estructurado con Clean Architecture en tres capas lógicas:

1. **Capa de Presentación (UI):** Funciones *Composable* de Jetpack Compose que reaccionan a los estados expuestos por el *ViewModel*.
2. **Capa de Dominio:** Contiene las reglas de negocio puras, Casos de Uso (*Use Cases*) e interfaces de abstracción del hardware.
3. **Capa de Datos:** Implementa los Repositorios, gestionando la dualidad entre la base de datos local Room y las llamadas de red al backend.

### Estrategia de Abstracción de Hardware e Integración de Pruebas

Para desacoplar el ciclo de desarrollo de software del acceso al dispositivo físico (Máquina TUU real), se utiliza el patrón de **Inversión de Dependencias**:

```kotlin
// 1. Definición de la abstracción en la capa de Dominio
interface ImpresoraTUU {
    suspend fun imprimirVaucher(operacionId: String, monto: Long): Boolean
}

// 2. Implementación "Mock" para etapas tempranas y emuladores (Capa de Datos)
class MockImpresoraTUU : ImpresoraTUU {
    override suspend fun imprimirVaucher(operacionId: String, monto: Long): Boolean {
        kotlinx.coroutines.delay(1000) // Simula latencia del hardware
        android.util.Log.d("HardwareMock", "Simulando impresión de váucher para op: $operacionId")
        return true
    }
}

// 3. Implementación real vinculada al SDK del fabricante (Fases avanzadas)
class RealImpresoraTUU(private val sdkFabricante: SdkImpresoraHaulmer) : ImpresoraTUU {
    override suspend fun imprimirVaucher(operacionId: String, monto: Long): Boolean {
        return sdkFabricante.print(operacionId, monto)
    }
}
```

Durante el desarrollo inicial, un inyector de dependencias (como Hilt o Koin) inyectará la clase `MockImpresoraTUU`. Esto permite emular la app en cualquier **Dispositivo Virtual de Android (AVD)** dentro de Android Studio, utilizando las redes compartidas del sistema de desarrollo. En fases avanzadas, se activa la depuración por USB o **ADB over Wi-Fi** en el terminal real y se reemplaza el componente por `RealImpresoraTUU`.

---

## 3. Capa de Backend (Orquestación y Sincronización)

El backend expone una API REST unificada que sirve tanto para la ingesta de los datos consolidados de las máquinas como para proveer de información analítica a la interfaz web.

### Tecnologías Clave (Alternativas Sugeridas)

- **Enfoque Cloud-Native (Recomendado por flujo GitOps):** AWS API Gateway + AWS Lambda desarrolladas en **Go** o **Java 21+** (con Quarkus/GraalVM para optimización de *Cold Starts*). Reduce costos operativos al no mantener servidores encendidos en vacío.
- **Enfoque Tradicional / Homelab:** Microservicio estructurado en **Spring Boot (Java)** o **Gin/Fiber (Go)** empaquetado en contenedores Docker.
- **Infraestructura como Código (IaC):** Terraform. Se utiliza para desplegar de forma declarativa las rutas de API, grupos de seguridad, secretos y el AWS Cognito User Pool.

### Flujo de Sincronización y Llave de Idempotencia

El backend adopta un rol puramente receptor de estados operacionales finales (`CULMINADA` o `CANCELADA`). La lógica central descansa sobre el principio de **Idempotencia Absoluta** para evitar la duplicidad de registros provocada por reintentos automáticos ante microcortes de red.

```
[Máquina POS]                          [Backend API]                    [PostgreSQL]
      |                                      |                                |
      |-- 1. POST /operaciones (UUID XYZ) -->|                                |
      |                                      |-- 2. Verificar existencia ---->|
      |                                      |<-- 3. No existe (404) ---------|
      |                                      |                                |
      |                                      |-- 4. INSERT INTO operaciones ->|
      |                                      |-- 5. Confirmar guardado ------>|
      |<-- 6. Respuesta 201 (Creado) --------|                                |
      |                                      |                                |
   (Falla de red: No llega el paso 6)        |                                |
      |                                      |                                |
      |-- 7. REINTENTO: POST (UUID XYZ) ---->|                                |
      |                                      |-- 8. Verificar existencia ---->|
      |                                      |<-- 9. Ya existe (200) ---------|
      |                                      |                                |
      |<-- 10. Respuesta 200 (OK exitoso) ---|                                |
```

1. La máquina POS genera la transacción local y le asigna un identificador único global (**UUID v4**). Este ID actúa como la **Llave de Idempotencia**.
2. La máquina envía la operación al backend mediante una petición `POST`.
3. El backend intercepta la petición, extrae el UUID y realiza una consulta rápida en PostgreSQL.
4. Si el UUID **no existe**, el backend procesa el registro, guarda el estado de la operación y retorna un código HTTP `201 Created`.
5. Si el UUID **ya existe** (lo que denota que la máquina envió el dato previamente pero no recibió la respuesta debido a un fallo de red), el backend descarta la inserción doble e inmediatamente retorna un código `200 OK` simulando un procesamiento exitoso. Esto permite a la máquina POS marcar localmente el registro como "Sincronizado" de forma segura.

---

## 4. Capa de Cliente Web (Dashboard de Visualización)

El frontend web sirve como el centro de operaciones administrativo (*Backoffice*), donde los administradores monitorean el rendimiento y estado de la red de terminales.

### Tecnologías Clave

- **Framework Principal:** React (Versión 18/19) combinado con TypeScript para garantizar el tipado estricto en la manipulación de entidades financieras u operacionales.
- **Empaquetador y Entorno:** Vite. Reemplaza a las herramientas tradicionales para proveer recargas en caliente (*HMR*) ultrarrápidas en entornos macOS.
- **Gestión de Estado:** Context API o Redux Toolkit (dependiendo de la escala de filtros requerida para las tablas de operaciones).
- **Consumo de API:** Axios o Fetch API implementando interceptores para inyectar automáticamente las cabeceras de autenticación.
- **Diseño y Componentes:** Tailwind CSS combinado con librerías de UI como Shadcn/ui o Tremor (especializada en bloques de dashboards y analíticas).

### Flujo de Datos

Esta capa es **estrictamente de consumo y lectura**. No interactúa de forma directa con los terminales POS. Se alimenta en tiempo real a través de consultas HTTP estructuradas hacia los endpoints optimizados del backend (`GET /api/v1/operaciones`), presentando resúmenes agregados, tasas de rechazo y búsquedas indexadas basadas en el histórico alojado en la base de datos central.

---

## 5. Capa de Base de Datos (Fuente de la Verdad Histórica)

Centraliza los datos de toda la organización. A diferencia de SQLite, que está optimizado para accesos rápidos de un único usuario en un hilo físico, esta capa soporta conexiones concurrentes masivas.

### Tecnologías Clave

- **Motor:** PostgreSQL (Versión 15+). Base de datos relacional de código abierto que ofrece cumplimiento estricto de ACID (Atomicidad, Consistencia, Aislamiento y Durabilidad).
- **Estrategia de Despliegue:** AWS RDS PostgreSQL para producción (administrado automáticamente, copias de seguridad continuas y alta disponibilidad multi-zona) o PostgreSQL en contenedor Docker/Nativo dentro del entorno Homelab para etapas de desarrollo local.

### Esquema Base Inicial Recomendado

Para mapear los estados de sincronización que viajan desde los terminales se define el siguiente esquema DDL conceptual:

```sql
-- Creación de Tipos Enumerados para Control de Estados
CREATE TYPE estado_operacion AS ENUM ('CULMINADA', 'CANCELADA');

-- Tabla Principal de Registro de Operaciones (Espejo del Backend)
CREATE TABLE operaciones (
    id_transaccion   UUID PRIMARY KEY,                         -- Llave de Idempotencia generada en Android
    id_maquina       VARCHAR(50) NOT NULL,                    -- Identificador único del terminal físico
    monto            NUMERIC(12, 2) NOT NULL,                 -- Monto de la transacción
    estado           estado_operacion NOT NULL,               -- Estado final reportado
    fecha_operacion  TIMESTAMP WITH TIME ZONE NOT NULL,       -- Marca de tiempo original de la máquina
    fecha_sincro     TIMESTAMP WITH TIME ZONE DEFAULT NOW(),  -- Cuándo ingresó efectivamente al Backend
    meta_datos       JSONB                                    -- Espacio flexible para payloads del SDK de Haulmer
);

-- Índices estratégicos para optimizar el rendimiento del Dashboard de React
CREATE INDEX idx_operaciones_maquina ON operaciones(id_maquina);
CREATE INDEX idx_operaciones_fecha ON operaciones(fecha_operacion DESC);
CREATE INDEX idx_operaciones_estado ON operaciones(estado);
```

---

## 6. Seguridad Transaccional de Extremo a Extremo

Toda la comunicación de la arquitectura se encuentra protegida bajo un mismo paraguas de gestión de identidades proveído por **AWS Cognito**:

1. **Aislamiento de Red:** El tráfico entre todos los clientes y el backend viaja encriptado mediante TLS 1.3 (HTTPS).
2. **Validación de Identidad Unificada (JWT):**
   - Tanto la máquina POS (Android) como el Panel Web (React) autentican a sus usuarios (operadores y administradores respectivamente) contra el mismo *User Pool* de AWS Cognito.
   - Al autenticar, Cognito emite un **Access Token** en formato JSON Web Token (JWT).
   - Cada petición dirigida al Backend debe incluir el token en la cabecera: `Authorization: Bearer <TOKEN_JWT>`.
   - El backend valida la firma criptográfica del token usando las llaves públicas de Cognito (`JWKS`). Si el token es válido y no ha expirado, procesa la sincronización o la consulta. La base de datos central jamás queda expuesta al internet público.
