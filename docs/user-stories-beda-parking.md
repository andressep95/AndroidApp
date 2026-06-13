# Historias de Usuario — Beda Parking

> Documento borrador basado en análisis del sitio https://bedaparking.cl/
> Estado: pendiente de revisión y refinamiento

---

## Tipos de usuarios

| Rol | Descripción |
|-----|-------------|
| **Operador** | Persona en cabina que registra entradas/salidas y cobra |
| **Administrador** | Dueño o encargado del estacionamiento, accede a reportes y configuración |
| **Supervisor** | Monitorea remotamente uno o varios estacionamientos |
| **Conductor** | Cliente final que estaciona su vehículo |

---

## Módulo 1 — Control de Acceso

### US-001 — Registrar entrada de vehículo
**Como** operador,
**quiero** registrar la entrada de un vehículo escaneando o ingresando su patente,
**para** iniciar el cobro del tiempo de estacionamiento.

**Criterios de aceptación:**
- Se registra la patente, hora de entrada y espacio asignado
- El sistema detecta si el vehículo tiene historial (cliente frecuente, evasor)
- Se genera un ticket o comprobante de entrada

---

### US-002 — Registrar salida y cobrar
**Como** operador,
**quiero** registrar la salida de un vehículo y calcular el monto a cobrar,
**para** procesar el pago y liberar el espacio.

**Criterios de aceptación:**
- El sistema calcula automáticamente el tiempo transcurrido
- Muestra el monto según la tarifa configurada
- Permite procesar el pago (efectivo, TUU, otros medios)
- Genera comprobante de pago

---

### US-003 — Acceso automático para cliente frecuente
**Como** operador,
**quiero** que el sistema reconozca automáticamente a los clientes frecuentes,
**para** permitirles el ingreso sin ticket ni cobro manual.

**Criterios de aceptación:**
- La patente se identifica automáticamente al ingresar
- Si tiene acceso liberado, la barrera se abre sin intervención del operador
- El sistema registra el ingreso igualmente para control

---

### US-004 — Bloquear vehículo evasor
**Como** administrador,
**quiero** registrar una patente como evasora cuando un vehículo salga sin pagar,
**para** alertar al operador si el vehículo regresa.

**Criterios de aceptación:**
- La patente queda marcada como evasora en el sistema
- En la próxima entrada el operador recibe una alerta visible
- Se puede agregar notas o monto adeudado al registro

---

## Módulo 2 — Gestión de Clientes

### US-005 — Crear cliente frecuente
**Como** administrador,
**quiero** registrar un cliente con su patente y datos de contacto,
**para** asignarle condiciones especiales de acceso o tarifas.

**Criterios de aceptación:**
- Se asocia una o más patentes a un cliente
- Se puede asignar: acceso liberado, tarifa fija, descuento porcentual
- El cliente queda activo inmediatamente

---

### US-006 — Aplicar descuento a una estadía
**Como** operador,
**quiero** aplicar un descuento a un cobro antes de procesarlo,
**para** beneficiar a clientes con convenios o vouchers.

**Criterios de aceptación:**
- Se puede ingresar un porcentaje o monto fijo de descuento
- El sistema recalcula el total automáticamente
- El descuento queda registrado en el historial del ticket

---

## Módulo 3 — Reportes y Monitoreo

### US-007 — Ver ocupación en tiempo real
**Como** supervisor,
**quiero** ver cuántos espacios están ocupados y disponibles en este momento,
**para** tomar decisiones operativas sin estar físicamente en el lugar.

**Criterios de aceptación:**
- Panel muestra ocupación actual con porcentaje y número de espacios
- Se actualiza en tiempo real sin necesidad de recargar
- Disponible desde web y móvil

---

### US-008 — Ver reporte de ingresos por período
**Como** administrador,
**quiero** consultar los ingresos totales por día, semana o mes,
**para** evaluar la rentabilidad del estacionamiento.

**Criterios de aceptación:**
- Filtro por rango de fechas
- Desglose por método de pago
- Total por turno u operador
- Opción de exportar el reporte

---

### US-009 — Ver movimientos por operador
**Como** administrador,
**quiero** ver un historial de todas las acciones realizadas por cada operador,
**para** auditar operaciones y detectar inconsistencias.

**Criterios de aceptación:**
- Lista de entradas, salidas, descuentos y anulaciones por operador
- Filtro por operador y rango de fechas
- Indica hora exacta de cada acción

---

### US-010 — Ver ganancias por hora
**Como** administrador,
**quiero** ver un gráfico de ingresos distribuidos por franja horaria,
**para** identificar las horas de mayor y menor demanda.

**Criterios de aceptación:**
- Gráfico de barras por hora del día
- Filtrable por día o rango de fechas
- Muestra cantidad de vehículos y monto recaudado por franja

---

## Módulo 4 — Configuración y Tarifas

### US-011 — Configurar tarifas del estacionamiento
**Como** administrador,
**quiero** definir las tarifas por fracción, hora, día y noche,
**para** que el sistema calcule los cobros automáticamente.

**Criterios de aceptación:**
- Se pueden configurar tarifas por tramo horario (ej. precio nocturno diferente)
- Tarifa mínima configurable (ej. primera media hora)
- Tarifa máxima diaria configurable

---

### US-012 — Gestionar operadores
**Como** administrador,
**quiero** crear y gestionar cuentas de operadores con credenciales propias,
**para** que cada uno acceda solo a las funciones de su rol.

**Criterios de aceptación:**
- Crear, editar y desactivar operadores
- Cada operador tiene usuario y contraseña
- Los operadores no ven reportes ni configuración

---

## Módulo 5 — Multi-sucursal

### US-013 — Gestionar múltiples estacionamientos desde una cuenta
**Como** administrador de cadena,
**quiero** ver y gestionar todos mis estacionamientos desde un único acceso,
**para** centralizar el control sin necesitar cuentas separadas.

**Criterios de aceptación:**
- Panel central lista todas las sucursales con su estado
- Cada sucursal tiene configuración independiente (tarifas, operadores)
- Los reportes se pueden ver por sucursal o consolidados

---

### US-014 — Comparar rendimiento entre sucursales
**Como** supervisor de cadena,
**quiero** comparar ingresos y ocupación entre distintas ubicaciones,
**para** identificar cuáles tienen mejor desempeño.

**Criterios de aceptación:**
- Vista comparativa con métricas clave por sucursal
- Filtro por período de tiempo
- Indicadores: ingresos, vehículos atendidos, tasa de ocupación

---

## Módulo 6 — Planes y Licenciamiento

### US-015 — Operar en modo offline (licencia perpetua)
**Como** operador,
**quiero** que el sistema funcione aunque no haya conexión a internet,
**para** no interrumpir operaciones por problemas de red.

**Criterios de aceptación:**
- Todas las funciones básicas (entrada, salida, cobro) operan sin internet
- Los datos se almacenan localmente
- Al recuperar conexión, los datos se sincronizan (si aplica)

---

### US-016 — Sincronización en la nube (suscripción)
**Como** administrador con suscripción activa,
**quiero** que los datos se sincronicen automáticamente en la nube,
**para** acceder a reportes y monitoreo desde cualquier dispositivo.

**Criterios de aceptación:**
- Sincronización automática en tiempo real con conexión activa
- Acceso desde web y múltiples dispositivos simultáneamente
- Respaldo automático de datos

---

## Módulo 7 — Integración con pagos

### US-017 — Cobrar con terminal TUU
**Como** operador,
**quiero** procesar pagos con tarjeta directamente desde el terminal TUU integrado,
**para** no necesitar un dispositivo adicional para cobrar.

**Criterios de aceptación:**
- El monto calculado se envía automáticamente al terminal TUU
- Se confirma el pago y se cierra el ticket sin pasos manuales adicionales
- En caso de rechazo, se puede reintentar o cambiar método de pago

---

## Módulo 8 — Tickets con QR

### US-018 — Generar ticket con QR al registrar entrada
**Como** operador,
**quiero** que el sistema genere automáticamente un ticket con código QR al registrar la entrada de un vehículo,
**para** agilizar el proceso de salida mediante lectura del QR.

**Criterios de aceptación:**
- El ticket se genera en segundos tras registrar la entrada
- Contiene QR, patente, hora de entrada y nombre del estacionamiento
- Se puede mostrar en pantalla o imprimir físicamente

---

### US-019 — Procesar salida escaneando QR
**Como** operador,
**quiero** escanear el QR del ticket para recuperar la estadía del vehículo,
**para** no tener que buscar manualmente por patente.

**Criterios de aceptación:**
- Al escanear el QR se muestra hora de entrada, tiempo transcurrido y monto a cobrar
- El flujo de cobro continúa igual que la salida manual

---

## Módulo 9 — Solicitud de Demo / Onboarding

### US-020 — Solicitar demo del sistema
**Como** potencial cliente,
**quiero** completar un formulario de solicitud de demo con mis datos y necesidades,
**para** que el equipo de Beda Parking me contacte y muestre el sistema.

**Criterios de aceptación:**
- Formulario solicita: nombre, apellidos, teléfono, correo, cantidad de operadores, cantidad de sucursales, país, ciudad y canal de origen
- Al enviar se muestra confirmación
- El equipo de ventas recibe la solicitud para hacer seguimiento

---

## Pendientes de investigar / refinar

- Gestión de mensualidades o abonos para clientes recurrentes
- Notificaciones (¿alertas por WhatsApp, email, push?)
- Integración con barreras físicas o cámaras LPR (reconocimiento de patentes)
- Módulo de reservas anticipadas
- App para conductor final (¿existe cara pública?)
- Detalle del proceso de instalación (tutoriales mencionados en el sitio)
- Estado de servicios (página de status mencionada en el footer)

---

Sources:
- [Software de Control de Estacionamientos | Beda Parking Chile](https://bedaparking.cl/)
- [Problemas que Están Costando Dinero en tu Estacionamiento — Beda Parking](https://bedaparking.cl/blog/5-problemas-que-estan-costando-dinero-en-tu-estacionamiento-y-como-solucionarlos/)
