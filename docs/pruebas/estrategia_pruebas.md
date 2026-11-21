# TS-08 – Estrategia de pruebas

## Niveles

| Nivel | Herramienta | Qué se prueba |
|---|---|---|
| Arranque | `MicrostarApplicationTests` (`./mvnw test`) | La aplicación inicia y se conecta a la base de datos |
| Integración de la API | Scripts `prueba_sprintN.sh` con curl | Cada caso CP de las historias, con los códigos HTTP y los datos esperados |
| Exploración manual | Swagger (`/swagger-ui.html`) | Endpoints nuevos durante el desarrollo |
| Interfaz | Navegador | Flujo de cada pantalla y mensajes de error |

## Cómo se ejecutan los scripts

Cada script es acumulativo con su Sprint y crea sus propios datos, con un sufijo de hora para no repetir códigos.

| Script | Instancias necesarias |
|---|---|
| `prueba_sprint1.sh` | 8083 |
| `prueba_sprint2.sh` y `prueba_sprint3.sh` | 8083 (modo pruebas) y 8084 (`--app.seguridad.activa=true --app.horario.inicio=00:00 --app.horario.fin=23:59`) |
| `prueba_sprint4.sh` | 8083, 8084 (además con `--app.ruc.url=http://localhost:9/ruc --app.ruc.token=prueba`) y 8085 (`--spring.datasource.url=jdbc:postgresql://localhost:5432/bdmicrostar_carga`) |

La instancia 8084 permite probar los roles sin quitar el modo pruebas. La 8085 usa una base aparte para la carga de 5 000 productos, así no se llena `bdmicrostar`.

## Criterios

- Un caso pasa cuando el código HTTP y los datos coinciden con el resultado esperado del caso CP.
- Las reglas de stock se comprueban con el kardex: el último stock resultante debe ser igual al stock del producto.
- Antes de cerrar un Sprint se ejecutan su script y la compilación del backend y del frontend. El resultado se copia en `docs/sprints/sprint-N.md`.
