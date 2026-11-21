# Sprint 2 – Desarrollo e Integración

**Versión:** v0.2.0 · **Línea base:** LB-02 · **Fecha de registro:** 21/11/2026

## Objetivo

Construir el registro de productos, proveedores, entradas, salidas y ventas, incluida la integración con la API externa de RUC, para completar el MVP.

## Elementos trabajados

| ID | Elemento | Backend | Frontend |
|---|---|---|---|
| HU-04 | Restringir las funciones según el rol | `@PreAuthorize` con la clase `Roles` | Menú y rutas filtrados por rol (`rolGuard`) |
| HU-07 | Registrar un producto nuevo | `POST /api/productos` | `productoinsertcomponent` |
| HU-11 | Agregar productos a una venta | `POST /api/ventas` suma cantidades repetidas | `ventainsertcomponent` acumula el producto repetido |
| HU-12 | Indicar la cantidad de cada producto | `@Min(1)` en cada línea | Validación de entero mayor que 0 |
| HU-13 | Calcular el total con los precios vigentes | El precio sale de la base de datos | Total de referencia en pantalla |
| HU-14 | Rechazar la venta si el stock no alcanza | Responde 409 con las unidades disponibles | Muestra el mensaje |
| HU-15 | Descontar el stock al registrar la venta | Una sola transacción y movimiento VENTA | — |
| HU-16 | Registrar la venta con su vendedor y su fecha | Número `V-000001`, vendedor de la sesión, fecha del sistema | Muestra la venta registrada |
| HU-17 | Consultar el historial de ventas | `GET /api/ventas?desde=&hasta=` | `ventalistcomponent` |
| HU-21 | Registrar proveedores | `POST /api/proveedores` | `proveedorcomponent` |
| HU-22 | Consultar los datos del proveedor por RUC | `ConsultaRucClient` con 3 segundos de espera | Botón "Consultar RUC" |
| HU-23 | Registrar la entrada de mercadería | `POST /api/movimientos/entrada` | `inventariocomponent` |
| HU-24 | Registrar la salida de mercadería | `POST /api/movimientos/salida` | `inventariocomponent` |
| TS-07 | Diseñar los casos de prueba de integración | `docs/pruebas/prueba_sprint2.sh` | — |

## Decisiones del Sprint

- **API de RUC:** el adaptador consulta `GET {url}/{ruc}` con un token. Como el proveedor aún no está definido, la dirección y el token quedan vacíos en `application.properties` (`app.ruc.url` y `app.ruc.token`). Sin ellos, el sistema avisa y permite escribir la razón social a mano (RES-05 y ADR-07).
- **Venta armada a mano (CC-03):** `VentaDTO` y el servicio construyen la venta sin mapeo automático.
- **Pantallas con señales:** Angular 21 no actualiza la vista sola cuando llega una respuesta del servidor. Los datos que cambian después de una petición se guardan en `signal`.
- **Datos ilegibles:** si llega un JSON mal formado, el backend responde 400 con el mensaje "El formato de los datos enviados no es válido".

## Verificación

| Comprobación | Resultado |
|---|---|
| `./mvnw -DskipTests package` | Compila sin errores |
| `npx ng build` | Compila sin errores |
| Venta desde el navegador | Se registró la venta `V-000004` y la pantalla mostró el número y el total |

Resultado de `docs/pruebas/prueba_sprint2.sh`:

```text
== HU-07 Registrar un producto (CP-07)
registrado id 6 con stock 0
código repetido: 409
precio -1: 400
== HU-21 Registrar proveedores (CP-21)
RUC de 11 dígitos registrado: id 2
RUC de 10 dígitos: 400
RUC repetido: 409
== HU-22 Consultar RUC sin servicio configurado (CP-22)
disponible: False | La consulta de RUC no está configurada. Ingrese la razón social manualmente.
== HU-23 Registrar la entrada de mercadería (CP-23)
entrada de 5 -> stock 5
cantidad 0: 400
== HU-24 Registrar la salida de mercadería (CP-24)
salida de 6 con stock 5: 409
salida sin motivo: 400
salida de 1 -> stock 4
== HU-11 a HU-16 Registrar una venta (CP-11 a CP-16)
venta V-000002 | estado REGISTRADA | vendedor admin | total S/ 250.0 | líneas [('PRB-001332', 2), ('PRD-002', 1)]
stock del producto nuevo después de vender 2: 2 | stock de PRD-002: 9 -> 8
venta sin productos: 400
cantidad 0: 400
venta con un producto sin stock: 409 | Stock insuficiente para Producto de prueba 001332. Unidades disponibles: 2
stock de PRD-002 sin cambios tras el rechazo: 8
== HU-17 Historial de ventas (CP-17)
ventas de hoy: 2 | la más reciente primero: V-000002
== HU-04 Restringir funciones según el rol (CP-04), seguridad activa
vendedor registra una entrada: 403
almacenero registra una venta: 403
vendedor registra un producto: 403
almacenero registra un proveedor (permitido): 400 (400 por RUC inválido, no 403)
```

La venta de prueba agregó dos veces el mismo producto (una unidad cada vez) y el sistema las unió en una línea de 2 unidades. El total fue 2 × S/ 100.00 + 1 × S/ 50.00 = S/ 250.00.

## Pendiente para el Sprint 3

Detalle de producto y de venta, modificación de precio, ajuste de stock, kardex, ventas simultáneas, administración de usuarios, seguridad e interfaz.
