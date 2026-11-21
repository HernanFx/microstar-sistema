# Sprint 3 – Refinamiento y Seguridad

**Versión:** v0.3.0 · **Línea base:** LB-03 · **Fecha de registro:** 21/11/2026

## Objetivo

Completar las consultas de detalle, el control del precio y del stock, el kardex, la protección frente a ventas simultáneas, la administración de usuarios y la seguridad del sistema.

## Elementos trabajados

| ID | Elemento | Backend | Frontend |
|---|---|---|---|
| HU-06 | Consultar el detalle de un producto | `GET /api/productos/{id}` (404 si no existe) | `productodetailcomponent`, enlace desde el listado |
| HU-08 | Modificar el precio de un producto | `PATCH /api/productos/{id}/precio` (solo ADMINISTRADOR) | Campo de precio en el detalle |
| HU-09 | Ajustar el stock de un producto | `POST /api/movimientos/ajuste` con conteo físico y motivo obligatorio | Opción AJUSTE en `inventariocomponent` |
| HU-18 | Consultar el detalle de una venta | `GET /api/ventas/{id}`; el vendedor solo ve sus ventas | `ventadetailcomponent`, enlace desde el historial |
| HU-19 | Evitar que dos ventas simultáneas superen el stock | Bloqueo `PESSIMISTIC_WRITE` de los productos, en orden de id | — |
| HU-25 | Consultar el kardex de un producto | `GET /api/movimientos/kardex/{idProducto}` | `kardexcomponent` |
| HU-27 | Administrar usuarios y roles | `GET/POST /api/usuarios`, `PATCH /{id}/rol`, `PATCH /{id}/estado` | `usuariocomponent` |
| RNF-02 | Seguridad | BCrypt, JWT, roles, CORS limitado al frontend | Interceptor con el token y guardas por rol |
| RNF-03 | Capacidad de interacción | Mensajes de error claros en español | Menú por rol, mensajes de error y de éxito, diseño adaptable |
| TS-06 | Documentar la estructura del proyecto | `README.md` | — |

## Decisiones del Sprint

- **Precio histórico (HU-08):** cada línea de venta guarda su precio unitario. Cambiar el precio no altera las ventas anteriores.
- **Ajuste (HU-09):** el usuario ingresa el conteo físico y el sistema calcula la diferencia. Si no hay diferencia, responde 409.
- **Ventas simultáneas (HU-19):** la venta bloquea las filas de sus productos dentro de la transacción. Se bloquean en orden de id para que dos ventas no se esperen mutuamente.
- **Kardex de solo lectura:** la consulta del kardex verifica que el producto exista sin bloquearlo. Durante las pruebas se encontró que usaba la consulta con bloqueo fuera de una transacción y respondía 500; se corrigió.
- **Usuarios (HU-27):** la respuesta nunca incluye la contraseña. Un rol inexistente responde 400 y un usuario deshabilitado no puede iniciar sesión.
- **Modo pruebas:** se mantiene `app.seguridad.activa=false` para trabajar sin token en Swagger. Las pruebas de seguridad se ejecutan con una segunda instancia en el puerto 8084 y `--app.seguridad.activa=true`.

## Verificación

| Comprobación | Resultado |
|---|---|
| `./mvnw -DskipTests package` | Compila sin errores |
| `npx ng build` | Compila sin errores |
| Kardex desde el navegador | PRD-001 muestra el AJUSTE "inventario inicial" y el stock coincide con el kardex |

Resultado de `docs/pruebas/prueba_sprint3.sh`:

```text
== HU-06 Consultar el detalle de un producto (CP-06)
S3-002323 | precio 100.0 | stock 5 | mínimo 2
producto inexistente: 404 | Producto no encontrado con id: 999999
== HU-08 Modificar el precio (CP-08)
precio nuevo: 120.0
la venta anterior conserva: 100.0
precio -1: 400
== HU-09 Ajustar el stock (CP-09)
ajuste de -1 -> stock 3
ajuste sin motivo: 400
conteo -1: 400
== HU-18 Consultar el detalle de una venta (CP-18)
V-000009 | vendedor admin | total 100.0 | estado REGISTRADA
== HU-25 Consultar el kardex (CP-25)
[('AJUSTE', -1, 3), ('VENTA', -1, 4), ('ENTRADA', 5, 5)]
último stock del kardex: 3 | suma de movimientos: 3 | stock actual: 3
== HU-19 Ventas simultáneas (CP-19): 10 ventas a la vez sobre 1 unidad
      1 201       9 409
stock final: 0
== HU-27 Administrar usuarios (CP-27)
creado: usr002323 VENDEDOR activo True | incluye contraseña: False
nombre repetido: 409
rol no válido: 400
deshabilitado, activo: False
login del usuario deshabilitado: 401
== RNF-02 Seguridad (CP-29)
contrasenas cifradas con BCrypt: 6 de 6
vendedor administra usuarios: 403
vendedor abre una venta ajena: 403
CORS desde otro origen: 403
CORS desde el frontend: 200
```

En la prueba de ventas simultáneas, diez ventas pidieron a la vez la única unidad disponible: una se registró (201) y nueve se rechazaron (409). El stock terminó en 0, sin valores negativos.

## Pendiente para el Sprint 4

Stock bajo, reporte de ventas por periodo, anulación de ventas, requisitos de desempeño, disponibilidad y escalabilidad, estrategia de pruebas y entorno de despliegue.
