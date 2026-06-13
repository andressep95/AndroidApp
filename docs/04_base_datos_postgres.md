# Componente: Base de Datos Central — PostgreSQL

Centraliza los datos de toda la organización. Es la **fuente de verdad histórica** del negocio. A diferencia de SQLite (optimizado para acceso de un único usuario), PostgreSQL soporta conexiones concurrentes masivas con garantías ACID completas.

---

## Tecnologías Clave

| Elemento | Detalle |
|---|---|
| Motor | PostgreSQL 15+ |
| Garantías | ACID completo (Atomicidad, Consistencia, Aislamiento, Durabilidad) |
| Producción | AWS RDS PostgreSQL (backups automáticos, multi-zona, alta disponibilidad) |
| Desarrollo local | PostgreSQL en contenedor Docker o instalación nativa (Homelab) |

### Docker Compose para desarrollo local

```yaml
services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: pos_db
      POSTGRES_USER: pos_user
      POSTGRES_PASSWORD: pos_secret
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

---

## Diagrama de Relaciones (ERD textual)

```
locations
    ├── terminals (location_id)
    ├── users (location_id)
    ├── tariffs (location_id)
    ├── parking_sessions (location_id)
    └── shifts (location_id)

users
    ├── parking_sessions (operator_id_in / operator_id_out)
    ├── shifts (operator_id)
    └── audit_log (user_id)

terminals
    ├── parking_sessions (terminal_id_in / terminal_id_out)
    ├── transactions (terminal_id)
    └── shifts (terminal_id)

parking_sessions
    └── transactions (session_id)  ← 1 sesión = 1 transacción de cobro

vehicles
    └── parking_sessions (vehicle_id)  ← historial de visitas por patente
```

---

## Esquema DDL Completo

```sql
-- ============================================================
-- EXTENSIONES
-- ============================================================
CREATE EXTENSION IF NOT EXISTS "pgcrypto";  -- gen_random_uuid()


-- ============================================================
-- TIPOS ENUMERADOS
-- ============================================================
CREATE TYPE user_role        AS ENUM ('ADMIN', 'SUPERVISOR', 'OPERATOR');
CREATE TYPE user_status      AS ENUM ('ACTIVE', 'INACTIVE', 'SUSPENDED');
CREATE TYPE vehicle_type     AS ENUM ('CAR', 'MOTORCYCLE', 'TRUCK', 'BUS', 'OTHER');
CREATE TYPE session_status   AS ENUM ('ACTIVE', 'COMPLETED', 'CANCELLED');
CREATE TYPE transaction_status AS ENUM ('COMPLETED', 'CANCELLED', 'PENDING');
CREATE TYPE payment_method   AS ENUM ('CREDIT', 'DEBIT', 'CASH');
CREATE TYPE terminal_status  AS ENUM ('ONLINE', 'OFFLINE', 'MAINTENANCE', 'DECOMMISSIONED');


-- ============================================================
-- LOCATIONS — Estacionamientos / Sucursales
-- ============================================================
-- Una misma empresa puede operar múltiples ubicaciones físicas.
-- Cada terminal, usuario y tarifa pertenece a una ubicación.
CREATE TABLE locations (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(100)  NOT NULL,
    address     VARCHAR(255),
    city        VARCHAR(100),
    capacity    INTEGER,                          -- plazas totales del recinto
    is_active   BOOLEAN       DEFAULT TRUE,
    created_at  TIMESTAMPTZ   DEFAULT NOW(),
    updated_at  TIMESTAMPTZ   DEFAULT NOW()
);


-- ============================================================
-- USERS — Administradores, Supervisores y Operadores
-- ============================================================
-- La identidad vive en AWS Cognito; aquí solo guardamos el perfil
-- de negocio. cognito_sub es el claim "sub" del JWT y es inmutable.
CREATE TABLE users (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    cognito_sub     VARCHAR(128) UNIQUE NOT NULL,
    email           VARCHAR(255) UNIQUE NOT NULL,
    full_name       VARCHAR(150) NOT NULL,
    role            user_role   NOT NULL,
    status          user_status DEFAULT 'ACTIVE',
    location_id     UUID        REFERENCES locations(id) ON DELETE SET NULL,
    created_at      TIMESTAMPTZ DEFAULT NOW(),
    updated_at      TIMESTAMPTZ DEFAULT NOW(),
    last_login_at   TIMESTAMPTZ
);

CREATE INDEX idx_users_cognito_sub ON users(cognito_sub);
CREATE INDEX idx_users_role        ON users(role);
CREATE INDEX idx_users_location    ON users(location_id);


-- ============================================================
-- TERMINALS — Máquinas TUU (terminales físicos Android)
-- ============================================================
CREATE TABLE terminals (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    device_id       VARCHAR(50) UNIQUE NOT NULL,  -- id hardware del Android
    serial_number   VARCHAR(100),
    model           VARCHAR(100),
    location_id     UUID        REFERENCES locations(id) ON DELETE SET NULL,
    status          terminal_status DEFAULT 'OFFLINE',
    app_version     VARCHAR(20),
    last_heartbeat  TIMESTAMPTZ,                  -- último ping del terminal
    registered_at   TIMESTAMPTZ DEFAULT NOW(),
    updated_at      TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_terminals_device_id ON terminals(device_id);
CREATE INDEX idx_terminals_location  ON terminals(location_id);
CREATE INDEX idx_terminals_status    ON terminals(status);


-- ============================================================
-- TARIFFS — Tarifas por tipo de vehículo y ubicación
-- ============================================================
CREATE TABLE tariffs (
    id              UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    location_id     UUID          NOT NULL REFERENCES locations(id) ON DELETE CASCADE,
    vehicle_type    vehicle_type  NOT NULL,
    name            VARCHAR(100)  NOT NULL,           -- "Tarifa Normal Auto", "Nocturna Moto"
    price_per_hour  NUMERIC(10,2) NOT NULL,
    minimum_charge  NUMERIC(10,2) DEFAULT 0,
    grace_minutes   INTEGER       DEFAULT 0,          -- minutos de tolerancia gratuita
    is_active       BOOLEAN       DEFAULT TRUE,
    valid_from      TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    valid_until     TIMESTAMPTZ,                      -- NULL = sin expiración
    created_at      TIMESTAMPTZ   DEFAULT NOW()
);

CREATE INDEX idx_tariffs_location     ON tariffs(location_id);
CREATE INDEX idx_tariffs_vehicle_type ON tariffs(vehicle_type);


-- ============================================================
-- VEHICLES — Registro de patentes (se crea automáticamente al ingreso)
-- ============================================================
CREATE TABLE vehicles (
    id           BIGSERIAL    PRIMARY KEY,
    plate        VARCHAR(20)  NOT NULL,
    vehicle_type vehicle_type NOT NULL,
    is_active    BOOLEAN      DEFAULT TRUE,
    created_at   TIMESTAMPTZ  DEFAULT NOW()
);

CREATE UNIQUE INDEX idx_vehicles_plate ON vehicles(plate);


-- ============================================================
-- PARKING_SESSIONS — Estadia completa de un vehículo
-- ============================================================
-- Una sesión cubre desde el ingreso hasta la salida y el cobro.
-- El UUID se genera en el terminal Android (idempotencia offline-first).
-- Desnormalizamos plate + vehicle_type para queries de dashboard sin JOINs.
CREATE TABLE parking_sessions (
    id               UUID          PRIMARY KEY,               -- generado en Android
    vehicle_id       BIGINT        REFERENCES vehicles(id),
    plate            VARCHAR(20)   NOT NULL,
    vehicle_type     vehicle_type  NOT NULL,
    location_id      UUID          NOT NULL REFERENCES locations(id),
    terminal_id_in   UUID          REFERENCES terminals(id),  -- terminal de ingreso
    terminal_id_out  UUID          REFERENCES terminals(id),  -- terminal de cobro/salida
    operator_id_in   UUID          REFERENCES users(id),
    operator_id_out  UUID          REFERENCES users(id),
    entry_at         TIMESTAMPTZ   NOT NULL,
    exit_at          TIMESTAMPTZ,
    duration_minutes INTEGER,
    tariff_id        UUID          REFERENCES tariffs(id),
    calculated_amount NUMERIC(10,2),
    status           session_status DEFAULT 'ACTIVE',
    synced_at        TIMESTAMPTZ   DEFAULT NOW(),
    created_at       TIMESTAMPTZ   DEFAULT NOW()
);

CREATE INDEX idx_sessions_plate     ON parking_sessions(plate);
CREATE INDEX idx_sessions_status    ON parking_sessions(status);
CREATE INDEX idx_sessions_location  ON parking_sessions(location_id);
CREATE INDEX idx_sessions_entry_at  ON parking_sessions(entry_at DESC);
CREATE INDEX idx_sessions_exit_at   ON parking_sessions(exit_at DESC);
CREATE INDEX idx_sessions_operator_in  ON parking_sessions(operator_id_in);
CREATE INDEX idx_sessions_operator_out ON parking_sessions(operator_id_out);


-- ============================================================
-- TRANSACTIONS — Cobros procesados por la app TUU
-- ============================================================
-- 1 sesión = 1 transacción de cobro (relación 1-1 práctica).
-- El UUID viene del terminal Android; garantiza idempotencia ante reintentos.
-- tuu_raw_response almacena el payload completo de la respuesta TUU como JSONB.
CREATE TABLE transactions (
    id                  UUID           PRIMARY KEY,           -- UUID generado en Android
    session_id          UUID           NOT NULL REFERENCES parking_sessions(id),
    terminal_id         UUID           REFERENCES terminals(id),
    operator_id         UUID           REFERENCES users(id),
    amount              NUMERIC(10,2)  NOT NULL,
    tip                 NUMERIC(10,2)  DEFAULT 0,
    cashback            NUMERIC(10,2)  DEFAULT 0,
    payment_method      payment_method NOT NULL,
    installments        SMALLINT       DEFAULT 1,
    dte_type            SMALLINT,                             -- 0,33,34,44,48,99 (TUU)
    tuu_sequence_number VARCHAR(20),                          -- 12 dígitos, ID único TUU
    status              transaction_status NOT NULL,
    tuu_raw_response    JSONB,                                -- echo completo del SDK TUU
    error_code          VARCHAR(10),                          -- errorCode si status=CANCELLED
    error_message       TEXT,
    transaction_at      TIMESTAMPTZ    NOT NULL,              -- timestamp original del terminal
    synced_at           TIMESTAMPTZ    DEFAULT NOW(),
    created_at          TIMESTAMPTZ    DEFAULT NOW()
);

CREATE INDEX idx_transactions_session    ON transactions(session_id);
CREATE INDEX idx_transactions_terminal   ON transactions(terminal_id);
CREATE INDEX idx_transactions_operator   ON transactions(operator_id);
CREATE INDEX idx_transactions_at         ON transactions(transaction_at DESC);
CREATE INDEX idx_transactions_status     ON transactions(status);
CREATE INDEX idx_transactions_tuu_seq    ON transactions(tuu_sequence_number);


-- ============================================================
-- SHIFTS — Turnos de operador por terminal
-- ============================================================
CREATE TABLE shifts (
    id            UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    operator_id   UUID          NOT NULL REFERENCES users(id),
    terminal_id   UUID          NOT NULL REFERENCES terminals(id),
    location_id   UUID          NOT NULL REFERENCES locations(id),
    started_at    TIMESTAMPTZ   NOT NULL,
    ended_at      TIMESTAMPTZ,
    opening_cash  NUMERIC(10,2) DEFAULT 0,
    closing_cash  NUMERIC(10,2),
    notes         TEXT,
    created_at    TIMESTAMPTZ   DEFAULT NOW()
);

CREATE INDEX idx_shifts_operator ON shifts(operator_id);
CREATE INDEX idx_shifts_terminal ON shifts(terminal_id);
CREATE INDEX idx_shifts_started  ON shifts(started_at DESC);


-- ============================================================
-- AUDIT_LOG — Registro de acciones administrativas
-- ============================================================
-- Inmutable por diseño: solo INSERT, nunca UPDATE/DELETE.
-- Sirve al dashboard de admin para trazabilidad de cambios.
CREATE TABLE audit_log (
    id          BIGSERIAL    PRIMARY KEY,
    user_id     UUID         REFERENCES users(id),
    action      VARCHAR(100) NOT NULL,   -- 'CREATE_USER', 'UPDATE_TARIFF', 'CANCEL_SESSION', etc.
    entity      VARCHAR(50)  NOT NULL,   -- 'user', 'tariff', 'session', 'terminal'
    entity_id   TEXT,                    -- UUID o ID del objeto afectado
    details     JSONB,                   -- snapshot antes/después del cambio
    ip_address  INET,
    user_agent  TEXT,
    occurred_at TIMESTAMPTZ  DEFAULT NOW()
);

CREATE INDEX idx_audit_user     ON audit_log(user_id);
CREATE INDEX idx_audit_entity   ON audit_log(entity, entity_id);
CREATE INDEX idx_audit_occurred ON audit_log(occurred_at DESC);
```

---

## Decisiones de Diseño

### UUID generado en el terminal (idempotencia offline-first)
`parking_sessions.id` y `transactions.id` se generan en el dispositivo Android antes de intentar la sincronización. El backend hace `INSERT … ON CONFLICT DO NOTHING` y responde `200 OK` si ya existía, `201 Created` si fue nuevo. Funciona sin conectividad.

### NUMERIC(10,2) para montos
Evita errores de punto flotante. `NUMERIC` es exacto; `FLOAT/DOUBLE` no lo es. Nunca usar `FLOAT` para valores monetarios.

### JSONB para tuu_raw_response y details
- `tuu_raw_response`: guarda el echo completo del SDK TUU sin alterar el esquema al cambiar la versión de la API TUU.
- `audit_log.details`: snapshots antes/después de cambios, consultables con operadores `@>`, `->>`).

### Desnormalización selectiva en parking_sessions
`plate` y `vehicle_type` se repiten en la tabla de sesiones para evitar JOINs en las queries más frecuentes del dashboard (búsqueda por patente, filtros por tipo de vehículo).

### locations como entidad central
Permite operar múltiples estacionamientos desde el mismo backend y dashboard. Todos los recursos (terminales, usuarios, tarifas, turnos) se aíslan por ubicación.

### audit_log solo con INSERT
El log de auditoría nunca se modifica. Agregar permisos de BD que solo permitan `INSERT` en esta tabla al rol de la aplicación.

---

## Queries Clave del Dashboard

```sql
-- KPI: Ingresos del día por ubicación
SELECT
    l.name AS location,
    COUNT(t.id)         AS total_transactions,
    SUM(t.amount)       AS total_revenue,
    SUM(t.tip)          AS total_tips
FROM transactions t
JOIN parking_sessions s ON s.id = t.session_id
JOIN locations l        ON l.id = s.location_id
WHERE t.transaction_at::date = CURRENT_DATE
  AND t.status = 'COMPLETED'
GROUP BY l.id, l.name
ORDER BY total_revenue DESC;


-- Sesiones activas en este momento (vehículos adentro)
SELECT
    s.plate,
    s.vehicle_type,
    s.entry_at,
    EXTRACT(EPOCH FROM (NOW() - s.entry_at)) / 60 AS minutes_inside,
    u.full_name AS operator,
    l.name AS location
FROM parking_sessions s
JOIN locations l ON l.id = s.location_id
LEFT JOIN users u ON u.id = s.operator_id_in
WHERE s.status = 'ACTIVE'
ORDER BY s.entry_at ASC;


-- Tasa de cancelación por terminal (últimos 7 días)
SELECT
    t2.device_id,
    COUNT(*) FILTER (WHERE t.status = 'CANCELLED') AS cancelled,
    COUNT(*)                                         AS total,
    ROUND(
        100.0 * COUNT(*) FILTER (WHERE t.status = 'CANCELLED') / NULLIF(COUNT(*), 0),
        2
    ) AS cancellation_rate
FROM transactions t
JOIN terminals t2 ON t2.id = t.terminal_id
WHERE t.transaction_at >= NOW() - INTERVAL '7 days'
GROUP BY t2.id, t2.device_id
ORDER BY cancellation_rate DESC;


-- Historial de visitas de una patente
SELECT
    s.entry_at,
    s.exit_at,
    s.duration_minutes,
    t.amount,
    t.payment_method,
    t.status AS payment_status,
    l.name AS location
FROM parking_sessions s
LEFT JOIN transactions t ON t.session_id = s.id
JOIN locations l          ON l.id = s.location_id
WHERE s.plate = $1
ORDER BY s.entry_at DESC
LIMIT 50;


-- Resumen de turno de un operador
SELECT
    sh.started_at,
    sh.ended_at,
    COUNT(t.id)    AS transactions_count,
    SUM(t.amount)  AS total_collected,
    sh.closing_cash - sh.opening_cash AS cash_balance
FROM shifts sh
LEFT JOIN transactions t  ON t.operator_id = sh.operator_id
    AND t.transaction_at BETWEEN sh.started_at AND COALESCE(sh.ended_at, NOW())
WHERE sh.id = $1
GROUP BY sh.id;


-- Terminales sin heartbeat en los últimos 15 minutos (alertas)
SELECT
    device_id,
    model,
    last_heartbeat,
    EXTRACT(EPOCH FROM (NOW() - last_heartbeat)) / 60 AS minutes_offline,
    l.name AS location
FROM terminals t
JOIN locations l ON l.id = t.location_id
WHERE t.status != 'DECOMMISSIONED'
  AND (t.last_heartbeat IS NULL OR t.last_heartbeat < NOW() - INTERVAL '15 minutes')
ORDER BY minutes_offline DESC NULLS FIRST;
```

---

## Mapeo Android Room ↔ PostgreSQL

| Room (SQLite) | PostgreSQL | Notas |
|---|---|---|
| `operaciones.idTransaccion` | `transactions.id` + `parking_sessions.id` | Room fusiona sesión+cobro; PG los separa para mayor flexibilidad |
| `operaciones.patente` | `parking_sessions.plate` | Desnormalizado en ambos |
| `operaciones.montoTotal` | `transactions.amount` | Room usa centavos (Long); PG usa NUMERIC(10,2) |
| `operaciones.metodoPago` | `transactions.payment_method` | Enum en ambos |
| `operaciones.numeroSecuencia` | `transactions.tuu_sequence_number` | sequenceNumber de la respuesta TUU |
| `operaciones.sincronizado` | — | Solo existe en Room (flag local); en PG toda fila ya es sincronizada |
| `vehiculos.patente` | `vehicles.plate` | Room mantiene vehículos activos; PG es histórico |
