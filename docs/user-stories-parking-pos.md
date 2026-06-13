# Historias de Usuario — Sistema POS Estacionamiento

> Documento enriquecido basado en análisis de mercado (GetApp, Capterra, netPark, Parklio, 2024-2025)
> y en el documento base: [user-stories-beda-parking.md](./user-stories-beda-parking.md)
>
> Estado: borrador — pendiente de revisión y priorización

---

## Tipos de usuarios

| Rol | Descripción |
|-----|-------------|
| **Operador** | Persona en cabina que registra entradas/salidas y cobra |
| **Administrador** | Dueño o encargado del estacionamiento, accede a reportes y configuración |
| **Supervisor** | Monitorea remotamente uno o varios estacionamientos |
| **Conductor** | Cliente final que estaciona su vehículo |
| **Conductor App** | Conductor que usa la app móvil o web para reservar y ver su historial |
| **Comercio Asociado** | Negocio que emite validaciones/vouchers para sus clientes |

---

## Historias heredadas del documento base (US-001 a US-020)

Las siguientes historias están documentadas en detalle en [user-stories-beda-parking.md](./user-stories-beda-parking.md):

| ID | Módulo | Resumen |
|----|--------|---------|
| US-001 | Control de Acceso | Registrar entrada de vehículo |
| US-002 | Control de Acceso | Registrar salida y cobrar |
| US-003 | Control de Acceso | Acceso automático para cliente frecuente |
| US-004 | Control de Acceso | Bloquear vehículo evasor |
| US-005 | Gestión de Clientes | Crear cliente frecuente |
| US-006 | Gestión de Clientes | Aplicar descuento a una estadía |
| US-007 | Reportes | Ver ocupación en tiempo real |
| US-008 | Reportes | Ver reporte de ingresos por período |
| US-009 | Reportes | Ver movimientos por operador |
| US-010 | Reportes | Ver ganancias por hora |
| US-011 | Configuración | Configurar tarifas del estacionamiento |
| US-012 | Configuración | Gestionar operadores |
| US-013 | Multi-sucursal | Gestionar múltiples estacionamientos |
| US-014 | Multi-sucursal | Comparar rendimiento entre sucursales |
| US-015 | Licenciamiento | Operar en modo offline |
| US-016 | Licenciamiento | Sincronización en la nube |
| US-017 | Pagos | Cobrar con terminal TUU |
| US-018 | Tickets QR | Generar ticket con QR al registrar entrada |
| US-019 | Tickets QR | Procesar salida escaneando QR |
| US-020 | Onboarding | Solicitar demo del sistema |

---

## Módulo 10 — Mensualidades y Abonos

### US-021 — Crear plan de abono mensual
**Como** administrador,
**quiero** registrar un plan de mensualidad asociado a una patente con fecha de inicio y vencimiento,
**para** que el conductor tenga acceso libre durante el período pagado.

**Criterios de aceptación:**
- Se asocia el abono a una patente y opcionalmente a un cliente registrado
- Se define fecha de inicio, fecha de vencimiento y monto del abono
- Mientras el abono esté vigente, la patente tiene acceso automático (igual que cliente frecuente)
- El abono vencido deja de otorgar acceso sin necesidad de acción manual

**Prioridad:** Alta
**Notas de implementación:** Evaluar en Room una tabla `monthly_pass` con campo `expires_at`; el sync offline-first aplica igual que para clientes frecuentes.

---

### US-022 — Registrar renovación de abono
**Como** administrador,
**quiero** renovar el abono de un conductor con un nuevo período al recibir su pago,
**para** extender su acceso sin crear un registro duplicado.

**Criterios de aceptación:**
- Se extiende la fecha de vencimiento desde la fecha de vencimiento anterior (no desde hoy)
- Se puede cobrar la renovación directamente con TUU desde la misma pantalla
- Queda un historial de pagos de abono por patente

**Prioridad:** Alta

---

### US-023 — Recibir alerta de abono próximo a vencer
**Como** administrador,
**quiero** recibir una notificación cuando un abono está a menos de 5 días de vencer,
**para** contactar al cliente a tiempo y evitar que pierda su acceso.

**Criterios de aceptación:**
- Notificación push y/o badge en el dashboard cuando quedan ≤5 días
- Lista de abonos por vencer visible en el panel de administración
- El umbral de días configurable

**Prioridad:** Media

---

## Módulo 11 — Reservas Anticipadas

### US-024 — Reservar un espacio desde la web
**Como** conductor app,
**quiero** reservar un espacio de estacionamiento para una fecha y hora específica,
**para** asegurar disponibilidad antes de llegar al lugar.

**Criterios de aceptación:**
- El conductor selecciona fecha, hora de llegada estimada y duración
- El sistema muestra disponibilidad en tiempo real
- Se genera un código de reserva (alfanumérico o QR)
- El espacio queda bloqueado para otros hasta la hora de llegada + margen de gracia

**Prioridad:** Media
**Notas de implementación:** Requiere módulo en web admin (React) y endpoint REST en backend; el POS consume disponibilidad de la misma API.

---

### US-025 — Validar reserva en la entrada
**Como** operador,
**quiero** escanear o ingresar el código de reserva del conductor al llegar,
**para** registrar su entrada sin cobro adicional por el tiempo reservado.

**Criterios de aceptación:**
- El sistema reconoce el código y muestra los datos de la reserva
- La entrada queda vinculada a la reserva; el cobro aplica solo al tiempo adicional si corresponde
- Si la reserva está vencida o ya fue usada, el sistema lo indica con un mensaje claro

**Prioridad:** Media

---

### US-026 — Cancelar o modificar una reserva
**Como** conductor app,
**quiero** cancelar o reprogramar mi reserva con anticipación,
**para** liberar el espacio si mis planes cambian.

**Criterios de aceptación:**
- La cancelación libera el espacio inmediatamente en el sistema
- Solo se puede cancelar con al menos X minutos de anticipación (configurable)
- Si se pagó por la reserva, se procesa el reembolso según política configurada

**Prioridad:** Baja

---

## Módulo 12 — Gestión de Turnos y Caja

### US-027 — Abrir turno con fondo de caja
**Como** operador,
**quiero** registrar la apertura de mi turno con el monto de efectivo inicial en caja,
**para** que el sistema pueda calcular el cuadre al cerrar.

**Criterios de aceptación:**
- El operador ingresa el monto de efectivo con que inicia el turno
- No se pueden registrar cobros hasta que el turno esté abierto
- Se registra la hora exacta de apertura

**Prioridad:** Alta

---

### US-028 — Cerrar turno y cuadrar caja
**Como** operador,
**quiero** cerrar mi turno ingresando el efectivo contado en caja,
**para** que el sistema calcule si hay diferencias respecto a lo esperado.

**Criterios de aceptación:**
- El sistema muestra: fondo inicial + cobros en efectivo = total esperado
- El operador ingresa el efectivo real contado
- Se calcula y muestra la diferencia (sobrante o faltante)
- El administrador recibe notificación si la diferencia supera un umbral configurable
- El turno queda cerrado y no permite nuevas operaciones

**Prioridad:** Alta

---

### US-029 — Ver historial de cierres de caja
**Como** administrador,
**quiero** revisar el historial de cierres de turno con sus cuadres de caja,
**para** auditar las operaciones diarias y detectar inconsistencias recurrentes.

**Criterios de aceptación:**
- Lista de cierres por fecha, operador y sucursal
- Detalle de cada cierre: fondo inicial, cobros, monto esperado, monto real, diferencia
- Exportable como CSV o PDF

**Prioridad:** Alta

---

## Módulo 13 — Validaciones y Convenios Comerciales

### US-030 — Registrar comercio asociado
**Como** administrador,
**quiero** registrar un comercio asociado (restaurante, tienda, etc.) con su tipo de descuento,
**para** que sus clientes reciban validación de estacionamiento.

**Criterios de aceptación:**
- Se registra: nombre del comercio, tipo de descuento (monto fijo, porcentaje o tiempo libre), límite de usos por día
- El comercio recibe un código o acceso para emitir vouchers
- El convenio tiene fecha de vigencia configurable

**Prioridad:** Media

---

### US-031 — Aplicar validación comercial al cobrar
**Como** operador,
**quiero** aplicar un voucher de validación de un comercio al momento de cobrar la salida,
**para** que el conductor pague solo la diferencia no cubierta por el convenio.

**Criterios de aceptación:**
- El operador escanea o ingresa el código del voucher
- El sistema verifica que el voucher sea válido, no esté usado y esté vigente
- Se descuenta automáticamente del total a cobrar según las condiciones del comercio
- El uso queda registrado para el reporte de facturación al comercio

**Prioridad:** Media

---

### US-032 — Ver reporte de validaciones por comercio
**Como** administrador,
**quiero** ver un resumen de las validaciones usadas por cada comercio en un período,
**para** facturarles el monto de los descuentos que absorbieron.

**Criterios de aceptación:**
- Tabla con comercio, cantidad de validaciones usadas, monto total descontado
- Filtrable por período y comercio
- Exportable para facturación

**Prioridad:** Media

---

## Módulo 14 — Notificaciones y Alertas

### US-033 — Notificación de capacidad máxima
**Como** administrador,
**quiero** recibir una alerta push cuando la ocupación supere el umbral configurado (ej. 90%),
**para** tomar decisiones operativas a tiempo (abrir más espacios, desviar clientes).

**Criterios de aceptación:**
- Umbral de ocupación configurable por sucursal
- Notificación push en el dispositivo del administrador/supervisor
- Se envía una sola alerta por evento (no spam si sigue al 90%)

**Prioridad:** Alta
**Notas de implementación:** Firebase Cloud Messaging (FCM) es el canal natural en Android; el backend dispara el push cuando supera el umbral en sincronización.

---

### US-034 — Alerta de ingreso de vehículo evasor
**Como** operador,
**quiero** recibir una alerta visual y sonora cuando una patente marcada como evasora intente ingresar,
**para** retener al vehículo y cobrar la deuda pendiente.

**Criterios de aceptación:**
- La alerta aparece en pantalla al ingresar o detectar la patente
- Muestra el monto adeudado si está registrado
- El operador puede marcar la deuda como cobrada o dejar pasar con nota

**Prioridad:** Alta

---

### US-035 — Enviar recibo digital al conductor
**Como** conductor,
**quiero** recibir un comprobante de pago digital al terminar mi estadía,
**para** tener un registro sin necesitar papel.

**Criterios de aceptación:**
- Al finalizar el cobro el operador puede ingresar el email o número de WhatsApp del conductor
- Se envía el comprobante con: patente, entrada, salida, tiempo, monto y método de pago
- El envío es opcional, no bloquea el flujo principal

**Prioridad:** Media
**Notas de implementación:** Integración con servicio de envío de emails (SendGrid/SES) o WhatsApp Business API; evaluar costo por mensaje.

---

### US-036 — Notificación de vencimiento de abono al conductor
**Como** conductor con abono,
**quiero** recibir un aviso por WhatsApp o email cuando mi abono está próximo a vencer,
**para** renovarlo a tiempo y no perder mi acceso.

**Criterios de aceptación:**
- Se envía el aviso con N días de anticipación (configurable por el administrador)
- El mensaje incluye: fecha de vencimiento, monto de renovación y datos de contacto
- El administrador puede ver qué avisos fueron enviados y cuáles no

**Prioridad:** Media

---

## Módulo 15 — Tarifas Dinámicas y Especiales

### US-037 — Configurar tarifa para evento especial
**Como** administrador,
**quiero** crear una tarifa especial activa solo en fechas y horarios definidos,
**para** cobrar precios diferenciados durante eventos (conciertos, partidos, etc.).

**Criterios de aceptación:**
- Se define la tarifa con fecha/hora de inicio y fin
- Durante el evento, la tarifa especial tiene prioridad sobre la tarifa normal
- El operador ve un indicador visual de que está activa una tarifa de evento

**Prioridad:** Media

---

### US-038 — Configurar período de gracia gratuito
**Como** administrador,
**quiero** definir un período de gracia (ej. primeros 15 minutos sin costo),
**para** no cobrar a conductores que entran y salen rápidamente.

**Criterios de aceptación:**
- El período de gracia es configurable en minutos
- Si el vehículo sale dentro del período de gracia el cobro es $0
- El ticket igual se registra para control de acceso y estadísticas

**Prioridad:** Alta

---

### US-039 — Configurar tarifa máxima diaria
**Como** administrador,
**quiero** definir un tope máximo de cobro por estadía en el día,
**para** ofrecer precio justo a conductores de larga permanencia.

**Criterios de aceptación:**
- El sistema no cobra más del máximo diario sin importar cuántas horas hayan pasado
- El tope es configurable y puede diferir entre días de semana y fin de semana

**Prioridad:** Alta

---

### US-040 — Configurar precios en UF
**Como** administrador,
**quiero** ingresar las tarifas en UF y que el sistema las convierta automáticamente a CLP,
**para** que los precios se ajusten al valor de la UF del día sin intervención manual.

**Criterios de aceptación:**
- El administrador puede ingresar tarifas en CLP o UF
- Si se usa UF, el sistema obtiene el valor de la UF del día desde un servicio externo (ej. SII o Mindicador API)
- El valor mostrado al operador y en el ticket siempre es en CLP

**Prioridad:** Baja

---

## Módulo 16 — Valet Parking

### US-041 — Registrar entrada en modo valet
**Como** operador en modo valet,
**quiero** registrar la llegada de un vehículo tomando sus llaves y asignando una ubicación interna,
**para** que el conductor reciba un ticket digital para recuperar su auto.

**Criterios de aceptación:**
- Se registra: patente, nombre del conductor, teléfono, ubicación interna del vehículo (ej. "Nivel 2, espacio 14")
- Se genera un ticket digital con QR enviado por SMS o mostrado en pantalla
- El estado inicial del vehículo es "recibido"

**Prioridad:** Baja

---

### US-042 — Gestionar estado del vehículo en valet
**Como** operador valet,
**quiero** actualizar el estado del vehículo mientras está bajo custodia,
**para** que el conductor y el supervisor puedan saber en qué punto está su auto.

**Criterios de aceptación:**
- Estados: Recibido → Estacionado → Solicitado → En camino → Entregado
- El conductor puede solicitar su auto desde la app/web usando el código del ticket
- Al cambiar a "En camino" se envía notificación SMS al conductor

**Prioridad:** Baja

---

### US-043 — Registrar entrega de vehículo en valet
**Como** operador valet,
**quiero** registrar la entrega del vehículo con una firma o foto como comprobante,
**para** cerrar la estadía y procesar el cobro.

**Criterios de aceptación:**
- Se puede capturar firma digital o foto del conductor recibiendo el auto
- El cobro se procesa igual que una salida normal (TUU u otro método)
- El comprobante de entrega queda vinculado al registro de la estadía

**Prioridad:** Baja

---

## Módulo 17 — Reconocimiento de Patente (LPR)

### US-044 — Capturar foto de patente al registrar entrada
**Como** operador,
**quiero** capturar una foto de la patente del vehículo al registrar su entrada,
**para** tener evidencia visual vinculada a la estadía.

**Criterios de aceptación:**
- El POS abre la cámara al registrar una entrada
- La foto queda almacenada y vinculada al ticket de entrada
- El operador puede omitir la foto si la cámara no está disponible

**Prioridad:** Media
**Notas de implementación:** Usar CameraX (Jetpack) en el POS Android; las fotos se guardan localmente y sincronizan al backend cuando hay conexión.

---

### US-045 — Pre-llenar patente con OCR
**Como** operador,
**quiero** que la cámara lea la patente automáticamente y la pre-rellene en el formulario,
**para** reducir errores de tipeo y acelerar el registro de entrada.

**Criterios de aceptación:**
- El OCR sugiere la patente detectada en la imagen
- El operador puede confirmar o corregir el texto antes de guardar
- Si el OCR no detecta nada, el campo queda vacío para ingreso manual

**Prioridad:** Media
**Notas de implementación:** Evaluar ML Kit Text Recognition (Google, on-device) — no requiere backend ni internet.

---

### US-046 — Ver historial fotográfico de una estadía
**Como** administrador,
**quiero** ver las fotos de entrada y salida vinculadas a una estadía específica,
**para** resolver disputas o verificar inconsistencias.

**Criterios de aceptación:**
- En el detalle de cualquier ticket se puede ver la foto de entrada y salida si existen
- Las fotos son accesibles desde la app POS y desde el dashboard web
- Se indica si falta foto de entrada o salida

**Prioridad:** Media

---

## Módulo 18 — Programa de Fidelización

### US-047 — Acumular puntos por visita
**Como** conductor registrado,
**quiero** acumular puntos automáticamente cada vez que pago una estadía,
**para** obtener beneficios por mi fidelidad.

**Criterios de aceptación:**
- Los puntos se asignan al cerrar un ticket cobrado (no en estadías gratuitas)
- La tasa de acumulación es configurable (ej. 1 punto por cada $100 CLP)
- El conductor ve su saldo en la app/web

**Prioridad:** Baja

---

### US-048 — Canjear puntos como descuento
**Como** conductor registrado,
**quiero** usar mis puntos acumulados para pagar parte o todo el cobro de una estadía,
**para** obtener un beneficio tangible por mi fidelidad.

**Criterios de aceptación:**
- Al cobrar la salida el operador puede consultar puntos disponibles del conductor
- El conductor autoriza el canje y se descuenta del total
- El canje mínimo y la tasa de conversión son configurables

**Prioridad:** Baja

---

### US-049 — Ver niveles de membresía
**Como** conductor registrado,
**quiero** ver mi nivel de membresía (básico, plata, oro) y los beneficios que tengo,
**para** entender qué ventajas obtengo por ser cliente frecuente.

**Criterios de aceptación:**
- Niveles definidos por cantidad de visitas o gasto acumulado en el período
- Cada nivel tiene beneficios distintos (ej. oro = 10% de descuento automático)
- El nivel actual y el progreso al siguiente nivel son visibles en el perfil del conductor

**Prioridad:** Baja

---

## Módulo 19 — Integración con Control de Acceso Físico

### US-050 — Configurar dispositivo de barrera
**Como** administrador,
**quiero** registrar y configurar la barrera física asociada al estacionamiento,
**para** que el POS pueda abrirla automáticamente al registrar entradas y salidas válidas.

**Criterios de aceptación:**
- Se configura IP, puerto y protocolo del controlador de barrera
- Se puede hacer una prueba de conexión desde la app
- Si la configuración falla, el sistema opera normalmente en modo manual

**Prioridad:** Media

---

### US-051 — Apertura automática de barrera al registrar entrada
**Como** operador,
**quiero** que la barrera se abra automáticamente al validar una entrada,
**para** no tener que accionar el control manualmente.

**Criterios de aceptación:**
- El comando a la barrera se envía inmediatamente tras registrar la entrada exitosamente
- Si el comando falla, se muestra alerta y el operador puede abrir manualmente
- El resultado del comando queda en el log de auditoría

**Prioridad:** Media

---

### US-052 — Ver log de comandos a la barrera
**Como** administrador,
**quiero** revisar el historial de comandos enviados a la barrera con su resultado,
**para** detectar fallas o aperturas no autorizadas.

**Criterios de aceptación:**
- Log con: fecha/hora, tipo de comando, operador, resultado (éxito/fallo)
- Filtrable por fecha y resultado
- Alertas si hay aperturas en horarios fuera del turno activo

**Prioridad:** Baja

---

## Módulo 20 — Auditoría y Seguridad

### US-053 — Registro de auditoría de todas las acciones
**Como** administrador,
**quiero** que el sistema registre automáticamente cada acción relevante (entradas, salidas, descuentos, anulaciones, cambios de configuración),
**para** tener trazabilidad completa de la operación.

**Criterios de aceptación:**
- Cada evento registra: usuario, acción, entidad afectada, valores antes/después, timestamp
- El log es de solo lectura; no puede ser modificado ni eliminado por ningún rol
- Accesible desde el dashboard web con filtros por usuario, tipo de acción y fecha

**Prioridad:** Alta

---

### US-054 — Restringir anulaciones con autorización
**Como** administrador,
**quiero** que las anulaciones de cobros requieran mi autorización o un código especial,
**para** evitar que los operadores anulen cobros fraudulentamente.

**Criterios de aceptación:**
- El operador solicita anulación; se requiere PIN del administrador o aprobación remota
- Sin autorización la anulación no procede
- El administrador puede aprobar remotamente desde el dashboard web

**Prioridad:** Alta

---

### US-055 — Alerta ante actividad inusual
**Como** administrador,
**quiero** recibir una alerta cuando se detecten patrones inusuales (ej. más de 3 descuentos aplicados por el mismo operador en 1 hora),
**para** investigar posibles irregularidades en tiempo real.

**Criterios de aceptación:**
- Las reglas de alerta son configurables (umbral de descuentos, anulaciones, tickets en $0, etc.)
- La alerta llega como notificación push y queda en el panel de alertas
- El administrador puede marcar la alerta como revisada con una nota

**Prioridad:** Media

---

### US-056 — Exportar log de auditoría
**Como** administrador,
**quiero** exportar el log de auditoría en un período determinado,
**para** entregarlo a contabilidad, auditores externos o autoridades si fuera necesario.

**Criterios de aceptación:**
- Exportación en CSV o PDF con filtros por fecha, usuario y tipo de acción
- El archivo incluye todos los campos del log sin omisiones
- La acción de exportar también queda registrada en el propio log

**Prioridad:** Media

---

## Resumen de prioridades

| Prioridad | Historias |
|-----------|-----------|
| **Alta** | US-021, US-022, US-027, US-028, US-029, US-033, US-034, US-038, US-039, US-053, US-054 |
| **Media** | US-023, US-024, US-025, US-030, US-031, US-032, US-035, US-036, US-037, US-044, US-045, US-046, US-050, US-051, US-055, US-056 |
| **Baja** | US-026, US-040, US-041, US-042, US-043, US-047, US-048, US-049, US-052 |

---

## Pendientes de definir

- Integración específica con WhatsApp Business API vs. Twilio vs. otro proveedor
- Proveedor de valor UF en tiempo real para US-040 (Mindicador, SII, SBIF)
- Modelo de puntos de fidelización: ¿por visita, por monto, o ambos?
- Proveedor OCR para LPR: ML Kit (on-device) vs. servicio cloud
- Protocolo de barrera: ¿RS-232, TCP/IP, relay? depende del hardware del cliente
