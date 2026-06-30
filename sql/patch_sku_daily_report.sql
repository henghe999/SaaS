USE cloudpos;

CREATE TABLE IF NOT EXISTS t_product_sku (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    sku_code VARCHAR(50) NOT NULL,
    sku_name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_product_sku_code (tenant_id, sku_code)
);

SET @has_sku_id = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 't_order_item'
      AND column_name = 'sku_id'
);
SET @sql = IF(@has_sku_id = 0,
    'ALTER TABLE t_order_item ADD COLUMN sku_id BIGINT DEFAULT NULL AFTER product_id',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_sku_code = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 't_order_item'
      AND column_name = 'sku_code'
);
SET @sql = IF(@has_sku_code = 0,
    'ALTER TABLE t_order_item ADD COLUMN sku_code VARCHAR(50) DEFAULT NULL AFTER sku_id',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_sku_name = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 't_order_item'
      AND column_name = 'sku_name'
);
SET @sql = IF(@has_sku_name = 0,
    'ALTER TABLE t_order_item ADD COLUMN sku_name VARCHAR(100) DEFAULT NULL AFTER sku_code',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS t_daily_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    report_date DATE NOT NULL,
    order_count INT NOT NULL DEFAULT 0,
    sales_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    discount_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    member_order_count INT NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_daily_report_date (tenant_id, report_date)
);

INSERT INTO t_product_sku (tenant_id, product_id, sku_code, sku_name, price, stock, status)
SELECT
    p.tenant_id,
    p.id,
    COALESCE(NULLIF(p.barcode, ''), CONCAT('P', p.id, '-DEFAULT')),
    '默认规格',
    p.price,
    p.stock,
    p.status
FROM t_product p
LEFT JOIN t_product_sku s ON s.tenant_id = p.tenant_id AND s.product_id = p.id
WHERE s.id IS NULL;

UPDATE t_order_item oi
JOIN t_product_sku s ON s.tenant_id = oi.tenant_id AND s.product_id = oi.product_id
SET
    oi.sku_id = s.id,
    oi.sku_code = s.sku_code,
    oi.sku_name = s.sku_name
WHERE oi.sku_id IS NULL;

UPDATE t_product p
SET p.stock = (
    SELECT COALESCE(SUM(s.stock), 0)
    FROM t_product_sku s
    WHERE s.product_id = p.id AND s.status = 1
);

INSERT INTO t_daily_report (tenant_id, report_date, order_count, sales_amount, discount_amount, member_order_count)
SELECT
    o.tenant_id,
    DATE(o.create_time),
    COALESCE(SUM(CASE WHEN o.status = 1 THEN 1 ELSE 0 END), 0),
    COALESCE(SUM(CASE WHEN o.status = 1 THEN o.pay_amount ELSE 0 END), 0),
    COALESCE(SUM(CASE WHEN o.status = 1 THEN o.discount_amount ELSE 0 END), 0),
    COALESCE(SUM(CASE WHEN o.status = 1 AND o.member_id IS NOT NULL THEN 1 ELSE 0 END), 0)
FROM t_order o
GROUP BY o.tenant_id, DATE(o.create_time)
ON DUPLICATE KEY UPDATE
    order_count = VALUES(order_count),
    sales_amount = VALUES(sales_amount),
    discount_amount = VALUES(discount_amount),
    member_order_count = VALUES(member_order_count),
    update_time = NOW();
