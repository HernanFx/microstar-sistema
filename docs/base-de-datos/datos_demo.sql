-- Datos de demostración para la exposición (bdmicrostar / Supabase)
-- Ejecutar en Supabase: SQL Editor → New query → pegar todo → Run.
-- Se puede ejecutar más de una vez: los productos que ya existen no se duplican.
-- El stock inicial se registra como movimiento AJUSTE "inventario inicial" (igual que SUP-05),
-- así el kardex de cada producto queda consistente con su stock.

BEGIN;

-- 1. Nombres comerciales para los tres productos de prueba (el stock no cambia)
UPDATE productos SET nombre = 'Laptop Lenovo IdeaPad 3 15.6" Ryzen 5 8 GB 512 GB SSD', precio = 2199.00 WHERE codigo = 'PRD-001';
UPDATE productos SET nombre = 'Mouse inalámbrico Logitech M170', precio = 39.90 WHERE codigo = 'PRD-002';
UPDATE productos SET nombre = 'Teclado USB Logitech K120', precio = 49.90 WHERE codigo = 'PRD-003';

-- 2. Cinco productos nuevos con su inventario inicial
--    PRD-005 y PRD-007 quedan en o bajo su stock mínimo para que aparezcan en "Productos por reponer"
WITH nuevos AS (
    INSERT INTO productos (codigo, nombre, precio, stock, stock_minimo) VALUES
        ('PRD-004', 'Monitor LG 24" Full HD IPS 24MK430H', 549.00, 6, 2),
        ('PRD-005', 'Disco sólido Kingston NV2 1 TB NVMe', 259.00, 3, 4),
        ('PRD-006', 'Memoria RAM Kingston Fury 16 GB DDR4 3200', 189.00, 12, 4),
        ('PRD-007', 'Impresora multifuncional Epson EcoTank L3250', 799.00, 2, 2),
        ('PRD-008', 'Audífonos HyperX Cloud Stinger 2', 229.00, 7, 2)
    ON CONFLICT (codigo) DO NOTHING
    RETURNING id_producto, stock
)
INSERT INTO movimientos_inventario (cantidad, fecha, motivo, stock_resultante, tipo, id_producto, id_usuario)
SELECT n.stock, now(), 'inventario inicial', n.stock, 'AJUSTE', n.id_producto,
       (SELECT id_usuario FROM usuarios WHERE nombre_usuario = 'admin')
FROM nuevos n;

COMMIT;

-- Comprobación
SELECT codigo, nombre, precio, stock, stock_minimo,
       CASE WHEN stock <= stock_minimo THEN 'Reponer' ELSE 'OK' END AS estado
FROM productos
ORDER BY codigo;
