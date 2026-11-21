# Sprint 1 – Análisis y Diseño

**Versión:** v0.1.0 · **Línea base:** LB-01 · **Fecha de registro:** 21/11/2026

## Objetivo

Definir la estructura del sistema, el modelo de datos y las historias iniciales de acceso y consulta de productos.

## Elementos trabajados

| ID | Elemento | Resultado en el código |
|---|---|---|
| TS-01 | Configurar el tablero de Trello | Tablero existente del equipo |
| TS-02 | Diseñar el modelo de datos en PostgreSQL | Siete entidades JPA y esquema en `docs/base-de-datos/esquema_bdmicrostar.sql` |
| TS-04 | Diseñar el MVP | Definido en el punto 2.10 del trabajo |
| TS-05 | Diseñar la arquitectura de software | Backend en capas y frontend por componentes, según la referencia del curso |
| TS-09 | Control de versiones en GitHub | Repositorio Git con una etiqueta por Sprint |
| HU-01 | Iniciar sesión con usuario y contraseña | `POST /api/auth/login` y pantalla de ingreso |
| HU-02 | Acceder solo con una sesión válida | Token JWT, guarda de rutas e interceptor |
| HU-03 | Hacer que la sesión venza a las 5 horas | `HorarioService`: 5 horas, sin pasar de las 23:00, ingreso desde las 08:00 |
| HU-05 | Listar los productos con su precio y stock | `GET /api/productos?buscar=` y pantalla de productos |

## Backend (`microstar-backend-springboot`)

- **Entidades:** `Rol`, `Usuario`, `Producto`, `Proveedor`, `Venta`, `DetalleVenta` y `MovimientoInventario`, con los nombres de tablas y columnas del diseño.
- **Seguridad:** `SecurityConfig`, `JwtConfig`, `JwtTokenService`, `CustomJwtAuthenticationConverter` y `HorarioService`.
- **Modo pruebas:** con `app.seguridad.activa=false` todo queda permitido, igual que en el proyecto base del curso.
- **Datos de prueba:** `DataInitializer` crea los tres roles, un usuario por rol y tres productos. Su stock inicial se registra como un movimiento AJUSTE "inventario inicial" (SUP-05).

## Frontend (`microstar-frontend-angular`)

- Base copiada de `demoFrontUntelsFelix`, sin renderizado en servidor.
- `config.ts` con la dirección de la API y el interruptor `SEGURIDAD_ACTIVA`.
- Componentes: `logincomponent`, `menucomponent`, `homecomponent` y `productolistcomponent`.
- `AuthService`, `authInterceptor`, `authGuard` y `rolGuard`.

## Verificación

| Comprobación | Resultado |
|---|---|
| `./mvnw -DskipTests package` | Compila sin errores |
| `npx ng build` | Compila sin errores |
| Tablas creadas en `bdmicrostar` | 7 |
| Frontend en el navegador | La pantalla de productos muestra los 3 productos de prueba |

Resultado de `docs/pruebas/prueba_sprint1.sh`:

```text
CP-05 HU-05 listar productos (modo pruebas, sin token): 200
CP-05 HU-05 buscar 'PRD-001': ['Laptop de prueba 15 pulgadas']
Swagger disponible: 200
CP-02 HU-02 sin token (seguridad activa): 401
CP-02 HU-02 token alterado: 401
CP-01 HU-01 contraseña incorrecta: 401
CP-01 HU-01 credenciales correctas: rol VENDEDOR
CP-02 HU-02 con token válido: 200
CP-03 HU-03 vencimiento: duración 300 minutos
```

## Pendiente para el Sprint 2

Registro de productos, proveedores con consulta de RUC, entradas y salidas de mercadería, y registro de ventas.
