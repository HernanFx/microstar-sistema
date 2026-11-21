# Sistema de Gestión de Ventas e Inventario de MicroStar

Proyecto del curso de Ingeniería de Software (UNTELS). Sistema web interno para registrar productos, proveedores, entradas y salidas de mercadería, y ventas presenciales.

## Estructura

| Carpeta | Contenido | Tecnología |
|---|---|---|
| `microstar-backend-springboot` | API REST | Java 21 y Spring Boot 4.1 |
| `microstar-frontend-angular` | Aplicación web | Angular 21 y TypeScript |
| `docs/base-de-datos` | Esquema de la base de datos `bdmicrostar` | PostgreSQL |
| `docs/sprints` | Avance documentado de cada Sprint | Markdown |
| `docs/pruebas` | Scripts de prueba de cada Sprint y estrategia de pruebas | Bash y curl |
| `docs/despliegue` | Entorno de despliegue y respaldo diario | Markdown y PowerShell |

## Requisitos

- JDK 21 o superior.
- PostgreSQL con una base de datos llamada `bdmicrostar` (se crea en pgAdmin o con `create database bdmicrostar;`).
- Node.js y npm.

## Cómo ejecutar

1. **Backend:** abrir `microstar-backend-springboot` en IntelliJ y ejecutar `MicrostarApplication`, o en una terminal:

   ```bash
   ./mvnw spring-boot:run
   ```

   La API queda en `http://localhost:8083` y Swagger en `http://localhost:8083/swagger-ui.html`. Al iniciar, crea las tablas y carga datos de prueba.

2. **Frontend:** en `microstar-frontend-angular`:

   ```bash
   npm install
   npx ng serve
   ```

   La aplicación queda en `http://localhost:4200`.

La base de datos usa el usuario `postgres` y la contraseña `1234` por defecto. Se pueden cambiar con las variables `DB_USER` y `DB_PASSWORD`.

## Modo pruebas y seguridad

Por defecto el sistema funciona en **modo pruebas**: Swagger y el frontend no piden iniciar sesión.

| Para activar la seguridad | Archivo | Valor |
|---|---|---|
| Backend | `src/main/resources/application.properties` | `app.seguridad.activa=true` |
| Frontend | `src/app/config.ts` | `SEGURIDAD_ACTIVA = true` |

Con la seguridad activa se exige iniciar sesión, se aplican los permisos de cada rol y el horario del sistema (ingreso desde las 08:00 y cierre de sesiones a las 23:00).

Usuarios de prueba (contraseña `123456`): `admin` (Administrador), `vendedor` (Vendedor) y `almacenero` (Almacenero).

## Avance por Sprint

| Sprint | Versión | Documento |
|---|---|---|
| Sprint 1 – Análisis y Diseño | v0.1.0 | [docs/sprints/sprint-1.md](docs/sprints/sprint-1.md) |
| Sprint 2 – Desarrollo e Integración | v0.2.0 | [docs/sprints/sprint-2.md](docs/sprints/sprint-2.md) |
| Sprint 3 – Refinamiento y Seguridad | v0.3.0 | [docs/sprints/sprint-3.md](docs/sprints/sprint-3.md) |
| Sprint 4 – Reportes, Calidad y Cierre | v1.0.0 | [docs/sprints/sprint-4.md](docs/sprints/sprint-4.md) |
