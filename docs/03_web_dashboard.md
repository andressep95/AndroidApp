# Componente: Cliente Web — Dashboard de Visualización

El Dashboard web es el centro de operaciones administrativo (*Backoffice*). Permite a los administradores monitorear el rendimiento, estado y transacciones de toda la red de terminales POS en tiempo real.

---

## Tecnologías Clave

| Capa | Tecnología | Justificación |
|---|---|---|
| Framework | React 18/19 + TypeScript | Tipado estricto para entidades financieras, ecosistema maduro |
| Empaquetador | Vite | HMR ultrarrápido, óptimo en macOS |
| Estado global | Context API / Redux Toolkit | Context para estados simples; Redux si los filtros de tablas escalan |
| HTTP Client | Axios o Fetch API | Interceptores para inyección automática de headers JWT |
| Estilos | Tailwind CSS | Utilidades atómicas, sin CSS en archivos separados |
| Componentes UI | Shadcn/ui o Tremor | Bloques prearmados para dashboards y analíticas |

---

## Principio de Diseño: Solo Lectura

Esta capa es **estrictamente de consumo**. No se comunica directamente con los terminales POS. Toda la información proviene del backend central.

```
[Dashboard React] --GET /api/v1/operaciones--> [Backend] --> [PostgreSQL]
                  <-- JSON aggregado -----------[Backend]
```

---

## Estructura de Proyecto Sugerida

```
src/
├── api/
│   ├── client.ts          # Instancia Axios con interceptor JWT
│   └── operaciones.ts     # Funciones fetch tipadas
├── components/
│   ├── ui/                # Componentes base (Shadcn/ui)
│   ├── MetricCard.tsx
│   ├── OperacionesTable.tsx
│   └── EstadoMaquina.tsx
├── pages/
│   ├── Dashboard.tsx      # Vista principal con KPIs
│   ├── Operaciones.tsx    # Tabla con filtros y búsqueda
│   └── Maquinas.tsx       # Estado de terminales
├── store/                 # Redux slices (si aplica)
└── types/
    └── index.ts           # Tipos compartidos (Operacion, Maquina, etc.)
```

---

## Tipos TypeScript Clave

```typescript
type EstadoOperacion = 'CULMINADA' | 'CANCELADA';

interface Operacion {
  idTransaccion: string;     // UUID v4
  idMaquina: string;
  monto: number;             // En centavos
  estado: EstadoOperacion;
  fechaOperacion: string;    // ISO 8601
  fechaSincro: string;
  metaDatos?: Record<string, unknown>;
}

interface Maquina {
  id: string;
  ultimaSincro: string;
  operacionesHoy: number;
  estado: 'ACTIVA' | 'INACTIVA' | 'SIN_SEÑAL';
}
```

---

## Interceptor de Autenticación

```typescript
// src/api/client.ts
import axios from 'axios';

const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_URL,
});

apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('access_token'); // Token de Cognito
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export default apiClient;
```

---

## Vistas Principales

| Vista | Ruta | Contenido |
|---|---|---|
| Dashboard | `/` | KPIs del día: total operaciones, monto acumulado, tasa de cancelación |
| Operaciones | `/operaciones` | Tabla con búsqueda por UUID, máquina, fecha y estado |
| Máquinas | `/maquinas` | Estado en tiempo real de cada terminal, última sincronización |
