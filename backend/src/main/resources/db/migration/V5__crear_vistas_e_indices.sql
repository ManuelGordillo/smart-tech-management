
-- V5: Índices y vistas de consulta

-- =============================================
-- 1. ÍNDICES DE RENDIMIENTO
-- =============================================

CREATE INDEX idx_inventario_ubicacion
    ON app.inventario (ubicacion_id, producto_id);

CREATE INDEX idx_usuario_ubicacion
    ON app.usuario_ubicacion (ubicacion_id);

CREATE INDEX idx_operacion_fecha_tipo
    ON app.operacion_inventario (fecha, tipo);

CREATE INDEX idx_movimiento_producto_ubicacion
    ON app.movimiento_inventario (
        producto_id, ubicacion_id, id
    );

CREATE INDEX idx_movimiento_operacion
    ON app.movimiento_inventario (operacion_id);

CREATE INDEX idx_movimiento_detalle
    ON app.movimiento_inventario (detalle_venta_id);

CREATE INDEX idx_venta_sesion_fecha
    ON app.venta (sesion_id, fecha);

CREATE INDEX idx_venta_usuario_fecha
    ON app.venta (usuario_id, fecha);

CREATE INDEX idx_detalle_venta
    ON app.detalle_venta (venta_id);

CREATE INDEX idx_detalle_producto
    ON app.detalle_venta (producto_id);

CREATE INDEX idx_pago_venta
    ON app.pago (venta_id);

CREATE INDEX idx_sesion_caja_fecha
    ON app.sesion_caja (caja_id, abierto_en);

CREATE INDEX idx_reversion_anulacion
    ON app.reversion_pago (anulacion_id);

-- =============================================
-- 2. STOCK POR UBICACIÓN
-- =============================================

CREATE VIEW app.v_stock_por_ubicacion AS
SELECT
    p.id AS producto_id,
    p.sku,
    p.modelo,
    m.nombre AS marca,
    c.nombre AS categoria,
    u.id AS ubicacion_id,
    u.codigo AS codigo_ubicacion,
    u.nombre AS ubicacion,
    i.cantidad_disponible,
    i.cantidad_retenida,
    i.cantidad_disponible::BIGINT
        + i.cantidad_retenida AS cantidad_fisica,
    p.activo
FROM app.inventario i
JOIN app.producto p ON p.id = i.producto_id
JOIN app.marca m ON m.id = p.marca_id
JOIN app.categoria c ON c.id = p.categoria_id
JOIN app.ubicacion u ON u.id = i.ubicacion_id;

-- =============================================
-- 3. STOCK GLOBAL
-- =============================================

CREATE VIEW app.v_stock_global AS
SELECT
    p.id AS producto_id,
    p.sku,
    p.modelo,
    m.nombre AS marca,
    c.nombre AS categoria,
    p.ram_gb,
    p.almacenamiento_gb,
    p.color,
    p.stock_minimo,
    p.activo,

    COALESCE(
        SUM(i.cantidad_disponible)
        FILTER (WHERE u.codigo = 'T01'), 0
    ) AS stock_tienda_1,

    COALESCE(
        SUM(i.cantidad_disponible)
        FILTER (WHERE u.codigo = 'T02'), 0
    ) AS stock_tienda_2,

    COALESCE(
        SUM(i.cantidad_disponible)
        FILTER (WHERE u.codigo = 'ALM'), 0
    ) AS stock_almacen,

    COALESCE(
        SUM(i.cantidad_disponible), 0
    ) AS stock_total,

    COALESCE(
        SUM(i.cantidad_retenida), 0
    ) AS stock_retenido,

    (
        p.activo
        AND COALESCE(SUM(i.cantidad_disponible), 0)
            <= p.stock_minimo
    ) AS alerta_stock_minimo

FROM app.producto p
JOIN app.marca m ON m.id = p.marca_id
JOIN app.categoria c ON c.id = p.categoria_id
LEFT JOIN app.inventario i ON i.producto_id = p.id
LEFT JOIN app.ubicacion u ON u.id = i.ubicacion_id
GROUP BY p.id, m.nombre, c.nombre;

-- =============================================
-- 4. COSTO PROMEDIO PONDERADO GLOBAL
-- =============================================

CREATE VIEW app.v_costo_global AS
SELECT
    s.producto_id,
    s.sku,
    s.modelo,
    s.stock_total,
    s.stock_retenido,
    cg.valor_disponible,

    CASE
        WHEN s.stock_total > 0
        THEN ROUND(cg.valor_disponible / s.stock_total, 6)
        ELSE NULL
    END AS costo_promedio_ponderado,

    COALESCE(r.valor_retenido, 0) AS valor_retenido

FROM app.v_stock_global s
LEFT JOIN app.costo_global cg
    ON cg.producto_id = s.producto_id
LEFT JOIN (
    SELECT
        producto_id,
        SUM(valor_delta) AS valor_retenido
    FROM app.movimiento_inventario
    WHERE estado_stock = 'RETENIDO'
    GROUP BY producto_id
) r ON r.producto_id = s.producto_id;

-- =============================================
-- 5. RESUMEN DE VENTAS
-- =============================================

CREATE VIEW app.v_resumen_ventas AS
SELECT
    v.id AS venta_id,
    v.fecha,
    v.usuario_id,
    u.nombre AS vendedor,
    ub.id AS ubicacion_id,
    ub.nombre AS tienda,
    v.sesion_id,
    v.estado,
    v.total AS importe_original,

    COALESCE(d.unidades, 0) AS unidades_originales,

    CASE
        WHEN v.estado = 'CONFIRMADA'
        THEN v.total
        ELSE 0
    END AS ingreso_vigente,

    CASE
        WHEN v.estado = 'CONFIRMADA'
        THEN COALESCE(d.unidades, 0)
        ELSE 0
    END AS unidades_vigentes

FROM app.venta v
JOIN app.usuario u ON u.id = v.usuario_id
JOIN app.sesion_caja sc ON sc.id = v.sesion_id
JOIN app.caja ca ON ca.id = sc.caja_id
JOIN app.ubicacion ub ON ub.id = ca.ubicacion_id
LEFT JOIN (
    SELECT
        venta_id,
        SUM(cantidad) AS unidades
    FROM app.detalle_venta
    GROUP BY venta_id
) d ON d.venta_id = v.id;

-- =============================================
-- 6. RENTABILIDAD DE VENTAS
-- =============================================

CREATE VIEW app.v_rentabilidad_ventas AS
SELECT
    v.venta_id,
    v.fecha,
    v.tienda,
    v.vendedor,
    v.estado,
    v.importe_original,
    d.costo_total AS costo_historico,
    v.importe_original - d.costo_total
        AS ganancia_bruta_original,

    CASE
        WHEN v.estado = 'CONFIRMADA'
        THEN v.importe_original - d.costo_total
        ELSE 0
    END AS ganancia_bruta_vigente

FROM app.v_resumen_ventas v
JOIN (
    SELECT
        venta_id,
        SUM(costo_total) AS costo_total
    FROM app.detalle_venta
    GROUP BY venta_id
) d ON d.venta_id = v.venta_id;

-- =============================================
-- 7. PAGOS POR SESIÓN Y MÉTODO
-- =============================================

CREATE VIEW app.v_caja_pagos_por_metodo AS
SELECT
    v.sesion_id,
    p.metodo,

    SUM(p.importe) AS cobros_originales,

    COALESCE(
        SUM(p.importe)
        FILTER (WHERE r.pago_id IS NOT NULL),
        0
    ) AS importe_revertido,

    SUM(p.importe) - COALESCE(
        SUM(p.importe)
        FILTER (WHERE r.pago_id IS NOT NULL),
        0
    ) AS importe_neto

FROM app.venta v
JOIN app.pago p ON p.venta_id = v.id
LEFT JOIN app.reversion_pago r ON r.pago_id = p.id
GROUP BY v.sesion_id, p.metodo;

-- =============================================
-- 8. RESUMEN DE CAJA
-- =============================================

CREATE VIEW app.v_caja_resumen AS
SELECT
    sc.id AS sesion_id,
    sc.caja_id,
    u.nombre AS tienda,
    sc.estado,
    sc.abierto_en,
    sc.cerrado_en,
    sc.saldo_inicial,

    COALESCE(p.importe_neto, 0) AS cobros_netos_efectivo,

    sc.saldo_inicial
        + COALESCE(p.importe_neto, 0)
        AS efectivo_esperado_calculado,

    sc.efectivo_esperado AS efectivo_esperado_cierre,
    sc.efectivo_contado,

    sc.efectivo_contado - sc.efectivo_esperado
        AS diferencia_cierre,

    sc.observacion_cierre

FROM app.sesion_caja sc
JOIN app.caja c ON c.id = sc.caja_id
JOIN app.ubicacion u ON u.id = c.ubicacion_id
LEFT JOIN app.v_caja_pagos_por_metodo p
    ON p.sesion_id = sc.id
    AND p.metodo = 'EFECTIVO';
