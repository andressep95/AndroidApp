# Vista General de la Arquitectura: Sistema de Gestión de Operaciones POS

Sistema de gestión de operaciones para terminales de pago (POS) **Máquinas TUU Haulmer**. Enfoque híbrido distribuido con estrategia *Offline-First*, backend unificado con autenticación centralizada y panel web reactivo.

---

## Componentes del Sistema

| Componente | Archivo | Responsabilidad |
|---|---|---|
| Cliente Nativo (POS Android) | `01_pos_android.md` | Ejecución local, operación offline-first |
| Backend Central | `02_backend.md` | Orquestación, sincronización, API REST |
| Cliente Web (Dashboard) | `03_web_dashboard.md` | Visualización y control administrativo |
| Base de Datos PostgreSQL | `04_base_datos_postgres.md` | Fuente de verdad histórica central |
| Integración TUU Inter-App | `05_integracion_tuu_interapp.md` | Protocolo de comunicación con la app de cobro TUU |

---

## Diagrama de Interacción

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
                              v
                    +--------------------+
                    | Base de Datos Central|
                    |    (PostgreSQL)    |
                    +--------------------+
```

---

## Seguridad Transaccional de Extremo a Extremo

Toda la comunicación está protegida bajo **AWS Cognito** como proveedor de identidades unificado:

1. **Aislamiento de Red:** Todo el tráfico entre clientes y backend viaja encriptado mediante TLS 1.3 (HTTPS).
2. **Validación de Identidad Unificada (JWT):**
   - Tanto la máquina POS (Android) como el Panel Web (React) autentican contra el mismo *User Pool* de AWS Cognito.
   - Cognito emite un **Access Token** en formato JWT al autenticar.
   - Cada petición al Backend incluye: `Authorization: Bearer <TOKEN_JWT>`.
   - El backend valida la firma criptográfica usando las llaves públicas de Cognito (`JWKS`).
   - Si el token es válido y no ha expirado, procesa la operación. **La base de datos central nunca queda expuesta al internet público.**
