# Documentación Técnica — Sistema de Renta de Vehículos

## 1. Requerimientos Funcionales (RF)
* **RF-01 (Autenticación):** Permitir el inicio de sesión de empleados (`EMPLOYEE`) mediante número de empleado y contraseña, devolviendo un token JWT.
* **RF-02 (Gestión de Clientes):** Permitir registrar, consultar, actualizar y eliminar clientes (nombre completo, dirección, fecha de nacimiento y teléfono).
* **RF-03 (Gestión de Vehículos):** Administrar la flotilla con categoría, tarifa diaria y estado (`AVAILABLE`, `RENTED`, `MAINTENANCE`), impidiendo rentar vehículos con fallas mecánicas.
* **RF-04 (Rentas):** Asignar un vehículo disponible a un cliente en un periodo de fechas, calculando el costo total y cambiando el estado del vehículo a `RENTED`.
* **RF-05 (Devoluciones):** Registrar la fecha real de devolución, finalizar la renta (`COMPLETED`) y actualizar el estado del vehículo (`AVAILABLE` o `MAINTENANCE`).
* **RF-06 (Reportes):** Consultar rentas activas, rentas realizadas y disponibilidad actual de vehículos.

## 2. Reglas de Negocio (RN)
* **RN-01:** Solo usuarios autenticados con rol `EMPLOYEE` y token JWT válido pueden acceder a los endpoints protegidos (`/api/**`).
* **RN-02:** Un vehículo solo puede rentarse si su estado actual es `AVAILABLE`.
* **RN-03:** Si un vehículo presenta fallas mecánicas (`MAINTENANCE`), no puede ser asignado a una nueva renta.
* **RN-04:** La fecha esperada de devolución no puede ser anterior a la fecha de inicio. El costo mínimo equivale a 1 día de renta.

## 3. Diagrama de Flujo del Negocio
```mermaid
flowchart LR
    A[Cliente] --> B[Selección de vehículo]
    B --> C{¿Disponible?}
    C -- No --> D[Seleccionar otro vehículo]
    C -- Sí --> E[Registrar Renta -> RENTED]
    E --> F[Registrar Devolución -> COMPLETED]
    F --> G[Liberación o Mantenimiento]

erDiagram
    EMPLOYEES ||--o{ RENTALS : "registra"
    CUSTOMERS ||--o{ RENTALS : "solicita"
    VEHICLE_CATEGORIES ||--o{ VEHICLES : "clasifica"
    VEHICLES ||--o{ RENTALS : "se asigna a"

    EMPLOYEES {
        bigint id PK
        varchar employee_number UK
        varchar full_name
        date birth_date
        varchar phone_number
        varchar password_hash
        varchar role
    }
    VEHICLE_CATEGORIES {
        bigint id PK
        varchar name UK
        varchar description
        numeric daily_rate
    }
    VEHICLES {
        bigint id PK
        varchar brand
        varchar model
        int year
        varchar license_plate UK
        bigint category_id FK
        numeric daily_rate
        varchar status
    }
    CUSTOMERS {
        bigint id PK
        varchar full_name
        varchar address
        date birth_date
        varchar phone_number
    }
    RENTALS {
        bigint id PK
        bigint customer_id FK
        bigint vehicle_id FK
        bigint employee_id FK
        date start_date
        date expected_end_date
        date actual_return_date
        numeric total_cost
        varchar status
        varchar notes
    }
