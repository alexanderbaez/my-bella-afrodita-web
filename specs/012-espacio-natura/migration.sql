-- ============================================================================
-- Spec 012: Espacio Natura — Migración de Esquema para MySQL 8 Producción
-- Ejecutar en la base de datos `bella_afrodita_db` ANTES de reiniciar `prod`
-- (producción arranca con spring.jpa.hibernate.ddl-auto=validate).
-- Script idempotente: puede ejecutarse más de una vez sin error.
-- ============================================================================

SET @db_name = DATABASE();

-- 1. Columna discriminadora de sección ('LENCERIA' | 'NATURA')
SET @has_seccion = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = @db_name
      AND TABLE_NAME = 'productos'
      AND COLUMN_NAME = 'seccion'
);

SET @sql_seccion = IF(
    @has_seccion = 0,
    'ALTER TABLE productos ADD COLUMN seccion VARCHAR(20) NOT NULL DEFAULT ''LENCERIA''',
    'SELECT ''Columna productos.seccion ya existe'' AS info'
);
PREPARE stmt_seccion FROM @sql_seccion;
EXECUTE stmt_seccion;
DEALLOCATE PREPARE stmt_seccion;

-- 2. Columna de descuento promocional (% OFF, 0 a 90) para Espacio Natura
SET @has_descuento = (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = @db_name
      AND TABLE_NAME = 'productos'
      AND COLUMN_NAME = 'descuento_porcentaje'
);

SET @sql_descuento = IF(
    @has_descuento = 0,
    'ALTER TABLE productos ADD COLUMN descuento_porcentaje INT NOT NULL DEFAULT 0',
    'SELECT ''Columna productos.descuento_porcentaje ya existe'' AS info'
);
PREPARE stmt_descuento FROM @sql_descuento;
EXECUTE stmt_descuento;
DEALLOCATE PREPARE stmt_descuento;

-- 3. Normalización defensiva de filas existentes
UPDATE productos SET seccion = 'LENCERIA' WHERE seccion IS NULL OR seccion = '';
UPDATE productos SET descuento_porcentaje = 0 WHERE descuento_porcentaje IS NULL OR descuento_porcentaje < 0;
