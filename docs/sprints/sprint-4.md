# Sprint 4 – Reportes, Calidad y Cierre

**Versión:** v1.0.0 · **Línea base:** LB-04 · **Fecha de registro:** 21/11/2026

## Objetivo

Agregar los reportes y la anulación de ventas, comprobar los requisitos de desempeño, disponibilidad y escalabilidad, y dejar definidos la estrategia de pruebas y el entorno de despliegue.

## Elementos trabajados

| ID | Elemento | Backend | Frontend |
|---|---|---|---|
| HU-10 | Identificar los productos con stock bajo | `GET /api/reportes/stock-bajo` (Administrador y Almacenero) | `reportecomponent`, opción "Reportes" del menú |
| HU-20 | Anular una venta y devolver el stock | `PATCH /api/ventas/{id}/anular` (solo Administrador) | Motivo y botón "Anular venta" en el detalle de la venta |
| HU-26 | Obtener el reporte de ventas por periodo | `GET /api/reportes/ventas?desde=&hasta=` (solo Administrador) | Sección "Ventas por periodo" en `reportecomponent` |
| RNF-01 | Eficiencia de desempeño | Índices `idx_ventas_fecha` e `idx_movimientos_producto` | — |
| RNF-04 | Fiabilidad (disponibilidad) | Respaldo diario y continuidad sin la API de RUC | — |
| RNF-05 | Flexibilidad (escalabilidad) | Prueba con 5 000 productos y 20 usuarios más | — |
| TS-08 | Definir la estrategia de pruebas | [docs/pruebas/estrategia_pruebas.md](../pruebas/estrategia_pruebas.md) | — |
| TS-10 | Definir el entorno de despliegue y la base de datos | [docs/despliegue/entorno.md](../despliegue/entorno.md) y `respaldo_bdmicrostar.ps1` | — |
| TS-11 | Ensayo y exposición final | Guion de demostración (al final de este documento) | — |

## Decisiones del Sprint

- **Anulación (HU-20):** la venta se bloquea al anularla, así dos anulaciones a la vez no devuelven el stock dos veces. Los productos se bloquean en el mismo orden que al vender (HU-19). Cada producto devuelto queda en el kardex como ANULACION, con el motivo.
- **Permisos por método:** `VentaController` permite la clase a Administrador y Vendedor, pero `anular` lleva su propia regla, solo para el Administrador.
- **Reporte (HU-26):** las ventas anuladas se cuentan aparte y no suman a los totales. Si no se indican fechas, el reporte toma desde el primer día del mes hasta hoy.
- **Base de carga (RNF-05):** la prueba de 5 000 productos usa la base `bdmicrostar_carga` y una instancia en el puerto 8085, para no llenar `bdmicrostar` con datos de prueba.

## Verificación

| Comprobación | Resultado |
|---|---|
| `./mvnw -DskipTests package` | Compila sin errores (`microstar-backend-springboot-1.0.0.jar`) |
| `npx ng build` | Compila sin errores |
| Reportes desde el navegador | Lista el stock bajo y el reporte del mes, con las anuladas aparte |
| Anulación desde el navegador | La venta `V-000062` pasó a ANULADA con su motivo y mostró "El stock fue restituido" |
| `respaldo_bdmicrostar.ps1` | Generó `bdmicrostar_20261121_0030.backup` (22 KB) |

Resultado de `docs/pruebas/prueba_sprint4.sh`:

```text
== HU-10 Productos con stock bajo (CP-10): stock mínimo 2
stock 3 -> aparece en el reporte: False
stock 2 -> aparece en el reporte: True
stock 1 -> aparece en el reporte: True
almacenero consulta el stock bajo: 200
vendedor consulta el stock bajo: 403
== HU-20 Anular una venta (CP-20)
stock después de vender 2: 3
anular sin motivo: 400
vendedor anula: 403
V-000050 | estado ANULADA | motivo error de registro
stock restituido: 5
último movimiento del kardex: ANULACION 2 -> stock 5
segundo intento: 409 | La venta V-000050 ya fue anulada.
== HU-26 Reporte de ventas por periodo (CP-26)
antes (ventas, monto, anuladas): 43 1710.0 7
después de 1 venta de S/ 40 y 1 venta anulada: 44 1750.0 8
por vendedor: [('admin', 44, 1750.0)]
fecha inicial posterior a la final: 400 | La fecha inicial no puede ser posterior a la fecha final.
vendedor obtiene el reporte: 403
== RNF-01 Tiempos de respuesta (CP-28)
consulta de productos, peor de 10 (s): 0.004965
registro de venta, peor de 10 (s): 0.009330 | registradas con 201: 10 de 10
== RNF-04 Falla de la API externa (CP-31), instancia 8084 sin servicio de RUC
consulta de RUC: disponible False | La API de consulta de RUC no respondió. Ingrese la razón social manualmente. | 0.005104 s
registro manual del proveedor: 201
listado de productos durante la falla: 200
== RNF-05 Capacidad prevista (CP-32), base bdmicrostar_carga
registrados: 5003 productos y 23 usuarios
listado completo de productos (s): 0.039119
productos devueltos: 5003
búsqueda entre 5000 productos (s): 0.005903
venta con 20 usuarios y 5000 productos: 201
```

Lectura de los resultados:

- **HU-26:** se registraron dos ventas de S/ 40. Una se anuló, así que el reporte subió en 1 venta y S/ 40, y en 1 anulada.
- **RNF-01:** la consulta más lenta tardó 0,005 s (límite de 2 s) y la venta más lenta 0,009 s (límite de 3 s). Los tiempos se midieron en el mismo equipo, sin la red de la tienda.
- **RNF-04:** como la API de RUC no responde, la consulta avisa y el proveedor se registra a mano. El resto del sistema sigue operando.
- **RNF-05:** con 5 003 productos y 23 usuarios, el listado completo tardó 0,04 s y la búsqueda 0,006 s. No hubo que cambiar la arquitectura.

## Guion de la demostración (TS-11)

1. Iniciar sesión como `admin` con la seguridad activa y mostrar el menú completo.
2. Registrar un producto y su entrada de mercadería con un proveedor.
3. Iniciar sesión como `vendedor`: el menú solo muestra Productos, Nueva venta y Ventas. Registrar una venta.
4. Intentar vender más unidades que el stock: el sistema rechaza la venta y el stock no cambia.
5. Volver como `admin`: anular la venta con su motivo y mostrar el kardex con la ANULACION.
6. Abrir Reportes: stock bajo y ventas del periodo, con la venta anulada fuera del total.
7. Abrir Swagger para mostrar los endpoints de cada módulo.

## Estado final

Con este Sprint se completan los cuatro Sprints del Product Backlog (43 elementos y 125 puntos de historia). La versión `v1.0.0` es la línea base de entrega.
