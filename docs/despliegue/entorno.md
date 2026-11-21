# TS-10 – Entorno de despliegue y base de datos

## Componentes

| Componente | Tecnología | Puerto | Ubicación prevista |
|---|---|---|---|
| Base de datos | PostgreSQL 18, base `bdmicrostar` | 5432 | Servidor de la tienda (equipo de administración) |
| Backend | Spring Boot 4.1 sobre Java 21, archivo `microstar-backend-springboot-1.0.0.jar` | 8083 | Mismo servidor |
| Frontend | Angular 21 compilado (`dist/microstar-frontend-angular/browser`) | 80 o 4200 | Mismo servidor, servido por un servidor web estático |
| API de RUC | Servicio externo gratuito de 100 consultas por mes | HTTPS | Internet |

Los equipos de venta y de almacén usan el sistema desde el navegador, dentro de la red local de la tienda.

## Variables de configuración

| Variable | Uso | Valor por defecto |
|---|---|---|
| `DB_USER` y `DB_PASSWORD` | Acceso a PostgreSQL | `postgres` y `1234` (solo desarrollo) |
| `JWT_SECRET` | Firma de los tokens | Valor de desarrollo; en producción debe cambiarse |
| `RUC_API_URL` y `RUC_API_TOKEN` | Servicio de consulta de RUC | Vacíos: se ingresa la razón social a mano |
| `app.seguridad.activa` | Login, roles y horario | `false` en pruebas; `true` en producción |

En producción, la contraseña de la base de datos y el secreto JWT se definen como variables del sistema y no se guardan en el repositorio.

## Pasos de despliegue

1. Crear la base de datos: `create database bdmicrostar;` (pgAdmin o psql).
2. Compilar el backend: `./mvnw -DskipTests package`.
3. Ejecutar el backend con la seguridad activa:

   ```powershell
   java -jar microstar-backend-springboot-1.0.0.jar --app.seguridad.activa=true
   ```

   Al iniciar crea las tablas y carga los roles y los usuarios iniciales.
4. En el frontend, poner `SEGURIDAD_ACTIVA = true` y la dirección del servidor en `src/app/config.ts`. Luego compilar con `npx ng build` y publicar la carpeta `dist/microstar-frontend-angular/browser`.
5. Cambiar las contraseñas de los usuarios iniciales desde la pantalla de Usuarios.

## Disponibilidad (RNF-04)

- **Horario de operación:** de 08:00 a 23:00. El ingreso se permite desde las 08:00 y las sesiones se cierran a las 23:00.
- **Respaldo diario:** `respaldo_bdmicrostar.ps1` genera una copia con `pg_dump` y conserva los últimos 7 días. Se programa en el Programador de tareas de Windows, todos los días a las 23:30, fuera del horario de operación.
- **Restauración:** `pg_restore -U postgres -h localhost -d bdmicrostar -c archivo.backup`.
- **Falla de la API de RUC:** el sistema espera como máximo 3 segundos, avisa y permite escribir la razón social a mano. Las ventas y el inventario no dependen de esa API.
