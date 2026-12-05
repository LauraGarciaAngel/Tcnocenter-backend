-- ============================================================================
-- V3__checkout_qr_pedidos.sql
-- Ampliación de la tabla pedidos para Checkout en 3 etapas, pago Billetera Virtual QR,
-- vigencia de 24 horas y estados del flujo Tcnocenter.
-- ============================================================================

ALTER TABLE pedidos
    ADD COLUMN IF NOT EXISTS cedula VARCHAR(40),
    ADD COLUMN IF NOT EXISTS departamento VARCHAR(100),
    ADD COLUMN IF NOT EXISTS correo_contacto VARCHAR(255),
    ADD COLUMN IF NOT EXISTS transportadora VARCHAR(80) NOT NULL DEFAULT 'ServiEntrega',
    ADD COLUMN IF NOT EXISTS costo_envio NUMERIC(14, 2) NOT NULL DEFAULT 0,
    ADD COLUMN IF NOT EXISTS metodo_pago VARCHAR(100) NOT NULL DEFAULT 'Pago de contado por Billetera Virtual QR',
    ADD COLUMN IF NOT EXISTS terminos_aceptados BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN IF NOT EXISTS expira_en TIMESTAMPTZ;

ALTER TABLE pedidos
    DROP CONSTRAINT IF EXISTS pedidos_estado_valido;

ALTER TABLE pedidos
    ALTER COLUMN estado TYPE VARCHAR(30),
    ALTER COLUMN estado SET DEFAULT 'pendiente_pago';

UPDATE pedidos
   SET estado = 'pendiente_pago'
 WHERE estado = 'pendiente';

UPDATE pedidos
   SET estado = 'cancelado_expirado'
 WHERE estado = 'cancelado';

ALTER TABLE pedidos
    ADD CONSTRAINT pedidos_estado_valido CHECK (
        estado IN (
            'pendiente_pago',
            'pagado',
            'verificado',
            'en_preparacion',
            'enviado',
            'completado',
            'cancelado_expirado'
        )
    );

ALTER TABLE pedidos
    DROP CONSTRAINT IF EXISTS pedidos_costo_envio_no_negativo;

ALTER TABLE pedidos
    ADD CONSTRAINT pedidos_costo_envio_no_negativo CHECK (costo_envio >= 0);
