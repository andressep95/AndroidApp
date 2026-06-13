# Componente: Backend Central — API de Orquestación y Sincronización

El backend expone una API REST unificada que actúa como **receptor de estados operacionales** de los terminales POS y como **proveedor de datos** para el Dashboard web. No genera operaciones; solo consolida y expone lo que las máquinas reportan.

---

## Tecnologías Clave

### Opción A — Cloud-Native (Recomendado para GitOps)

| Elemento | Tecnología |
|---|---|
| API Gateway | AWS API Gateway |
| Cómputo | AWS Lambda (Go o Java 21+ con Quarkus/GraalVM) |
| Ventaja | Sin servidores en vacío, costos por invocación, *cold starts* mínimos con GraalVM |

### Opción B — Tradicional / Homelab

| Elemento | Tecnología |
|---|---|
| Framework | Spring Boot (Java) o Gin/Fiber (Go) |
| Despliegue | Contenedor Docker |
| Ventaja | Control total, ideal para desarrollo local |

### Infraestructura como Código

- **Terraform** — Declara rutas de API, grupos de seguridad, secretos y el AWS Cognito User Pool de forma reproducible.

---

## Principio Central: Idempotencia Absoluta

El backend nunca procesa una operación dos veces. Cada terminal POS genera un **UUID v4** por operación que actúa como llave de idempotencia. Esto protege contra duplicaciones causadas por microcortes de red y reintentos automáticos.

### Flujo detallado

```
[Máquina POS]                          [Backend API]                    [PostgreSQL]
      |                                      |                                |
      |-- 1. POST /operaciones (UUID XYZ) -->|                                |
      |                                      |-- 2. Verificar existencia ---->|
      |                                      |<-- 3. No existe --------------|
      |                                      |                                |
      |                                      |-- 4. INSERT INTO operaciones ->|
      |                                      |<-- 5. Confirmar guardado ------|
      |<-- 6. HTTP 201 Created --------------|                                |
      |                                      |                                |
   (Falla de red: respuesta 6 no llega)      |                                |
      |                                      |                                |
      |-- 7. REINTENTO: POST (UUID XYZ) ---->|                                |
      |                                      |-- 8. Verificar existencia ---->|
      |                                      |<-- 9. Ya existe (conflicto) ---|
      |                                      |                                |
      |<-- 10. HTTP 200 OK (idempotente) ----|                                |
```

### Lógica del endpoint `POST /api/v1/operaciones`

```
1. Extraer UUID del cuerpo de la petición
2. Validar JWT del header Authorization contra JWKS de Cognito
3. Buscar UUID en PostgreSQL
   - Si NO existe → INSERT + retornar 201 Created
   - Si YA existe → descartar, retornar 200 OK
4. La máquina POS marca localmente el registro como sincronizado
```

---

## Endpoints Principales

| Método | Ruta | Descripción | Consumidor |
|---|---|---|---|
| `POST` | `/api/v1/operaciones` | Ingestar operación desde terminal | POS Android |
| `GET` | `/api/v1/operaciones` | Listar operaciones con filtros | Dashboard Web |
| `GET` | `/api/v1/operaciones/{uuid}` | Detalle de una operación | Dashboard Web |
| `GET` | `/api/v1/maquinas` | Estado de los terminales | Dashboard Web |

---

## Validación de Autenticación (JWT + Cognito)

Cada petición entrante debe incluir:

```
Authorization: Bearer <TOKEN_JWT>
```

El backend valida el token **localmente** usando las llaves públicas de Cognito (`JWKS endpoint`), sin hacer round-trip a Cognito por cada request:

```
1. Decodificar header del JWT → obtener kid (Key ID)
2. Buscar la llave pública correspondiente en el JWKS cacheado
3. Verificar firma criptográfica
4. Verificar expiración (exp claim)
5. Verificar audience y issuer
→ Si todo es válido: procesar request
→ Si falla cualquier paso: HTTP 401 Unauthorized
```
