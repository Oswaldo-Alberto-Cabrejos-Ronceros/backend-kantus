-- ============================================================
-- cleanup_dev_db.sql
-- Limpia todos los datos transaccionales para empezar desde 0.
-- Se conservan: users, employee, person, products, categories,
--               restaurant_tables, suppliers, products_inventory,
--               categories_inventory, movements_inventory, promotions.
--
-- Ejecutar en psql o pgAdmin sobre la base de datos de desarrollo.
-- ============================================================

BEGIN;

-- 1. Comprobantes (referencia sales)
TRUNCATE TABLE comprobantes RESTART IDENTITY CASCADE;

-- 2. Movimientos de caja (referencia cash_boxes)
TRUNCATE TABLE movements_cashbox RESTART IDENTITY CASCADE;

-- 3. Ventas (referencia cash_boxes y orders)
TRUNCATE TABLE sales RESTART IDENTITY CASCADE;

-- 4. Cajas
TRUNCATE TABLE cash_boxes RESTART IDENTITY CASCADE;

-- 5. Ítems de pedido (referencia orders y products)
TRUNCATE TABLE order_items RESTART IDENTITY CASCADE;

-- 6. Pedidos (referencia restaurant_tables)
TRUNCATE TABLE orders RESTART IDENTITY CASCADE;

COMMIT;

-- Verificación rápida
SELECT 'comprobantes'     AS tabla, COUNT(*) AS filas FROM comprobantes
UNION ALL
SELECT 'movements_cashbox',          COUNT(*) FROM movements_cashbox
UNION ALL
SELECT 'sales',                      COUNT(*) FROM sales
UNION ALL
SELECT 'cash_boxes',                 COUNT(*) FROM cash_boxes
UNION ALL
SELECT 'order_items',                COUNT(*) FROM order_items
UNION ALL
SELECT 'orders',                     COUNT(*) FROM orders;
