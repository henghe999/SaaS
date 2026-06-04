USE cloudpos;

SET @tenant_audit_remark_sql = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 't_tenant'
          AND COLUMN_NAME = 'audit_remark'
    ),
    'SELECT 1',
    'ALTER TABLE t_tenant ADD COLUMN audit_remark VARCHAR(255) DEFAULT NULL'
);
PREPARE tenant_audit_remark_stmt FROM @tenant_audit_remark_sql;
EXECUTE tenant_audit_remark_stmt;
DEALLOCATE PREPARE tenant_audit_remark_stmt;

SET @tenant_audit_time_sql = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 't_tenant'
          AND COLUMN_NAME = 'audit_time'
    ),
    'SELECT 1',
    'ALTER TABLE t_tenant ADD COLUMN audit_time DATETIME DEFAULT NULL'
);
PREPARE tenant_audit_time_stmt FROM @tenant_audit_time_sql;
EXECUTE tenant_audit_time_stmt;
DEALLOCATE PREPARE tenant_audit_time_stmt;

SET @tenant_auditor_id_sql = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 't_tenant'
          AND COLUMN_NAME = 'auditor_id'
    ),
    'SELECT 1',
    'ALTER TABLE t_tenant ADD COLUMN auditor_id BIGINT DEFAULT NULL'
);
PREPARE tenant_auditor_id_stmt FROM @tenant_auditor_id_sql;
EXECUTE tenant_auditor_id_stmt;
DEALLOCATE PREPARE tenant_auditor_id_stmt;

SET @subscription_package_definition_sql = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 't_tenant_subscription'
          AND COLUMN_NAME = 'package_definition_id'
    ),
    'SELECT 1',
    'ALTER TABLE t_tenant_subscription ADD COLUMN package_definition_id BIGINT DEFAULT NULL'
);
PREPARE subscription_package_definition_stmt FROM @subscription_package_definition_sql;
EXECUTE subscription_package_definition_stmt;
DEALLOCATE PREPARE subscription_package_definition_stmt;

SET @subscription_price_sql = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 't_tenant_subscription'
          AND COLUMN_NAME = 'subscription_price'
    ),
    'SELECT 1',
    'ALTER TABLE t_tenant_subscription ADD COLUMN subscription_price DECIMAL(10, 2) NOT NULL DEFAULT 0'
);
PREPARE subscription_price_stmt FROM @subscription_price_sql;
EXECUTE subscription_price_stmt;
DEALLOCATE PREPARE subscription_price_stmt;

SET @subscription_feature_summary_sql = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 't_tenant_subscription'
          AND COLUMN_NAME = 'feature_summary'
    ),
    'SELECT 1',
    'ALTER TABLE t_tenant_subscription ADD COLUMN feature_summary VARCHAR(500) DEFAULT NULL'
);
PREPARE subscription_feature_summary_stmt FROM @subscription_feature_summary_sql;
EXECUTE subscription_feature_summary_stmt;
DEALLOCATE PREPARE subscription_feature_summary_stmt;

SET @subscription_feature_codes_sql = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 't_tenant_subscription'
          AND COLUMN_NAME = 'feature_codes'
    ),
    'SELECT 1',
    'ALTER TABLE t_tenant_subscription ADD COLUMN feature_codes VARCHAR(1000) DEFAULT NULL'
);
PREPARE subscription_feature_codes_stmt FROM @subscription_feature_codes_sql;
EXECUTE subscription_feature_codes_stmt;
DEALLOCATE PREPARE subscription_feature_codes_stmt;

CREATE TABLE IF NOT EXISTS t_package_definition (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    package_name VARCHAR(50) NOT NULL,
    package_code VARCHAR(50) NOT NULL,
    package_price DECIMAL(10, 2) NOT NULL DEFAULT 0,
    feature_codes VARCHAR(1000) DEFAULT NULL,
    feature_summary VARCHAR(1000) DEFAULT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_package_definition_code (package_code)
);

CREATE TABLE IF NOT EXISTS t_system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_group VARCHAR(50) NOT NULL,
    config_key VARCHAR(100) NOT NULL,
    config_name VARCHAR(100) NOT NULL,
    config_value VARCHAR(2000) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_system_config_key (config_key)
);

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

CREATE TABLE IF NOT EXISTS t_store_setting (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    store_name VARCHAR(100) NOT NULL,
    receipt_template VARCHAR(2000) DEFAULT NULL,
    payment_config VARCHAR(1000) DEFAULT NULL,
    store_notice VARCHAR(500) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_store_setting_tenant (tenant_id)
);

CREATE TABLE IF NOT EXISTS t_shift_handover (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL,
    cashier_id BIGINT NOT NULL,
    shift_no VARCHAR(32) NOT NULL,
    started_at DATETIME NOT NULL,
    ended_at DATETIME DEFAULT NULL,
    order_count INT NOT NULL DEFAULT 0,
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    cash_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    wechat_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    alipay_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    member_balance_amount DECIMAL(10, 2) NOT NULL DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 0,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_shift_handover_shift_no (tenant_id, shift_no)
);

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

SET @promotion_member_only_sql = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 't_promotion'
          AND COLUMN_NAME = 'member_only'
    ),
    'SELECT 1',
    'ALTER TABLE t_promotion ADD COLUMN member_only TINYINT NOT NULL DEFAULT 0 AFTER status'
);
PREPARE promotion_member_only_stmt FROM @promotion_member_only_sql;
EXECUTE promotion_member_only_stmt;
DEALLOCATE PREPARE promotion_member_only_stmt;

UPDATE t_promotion
SET member_only = 1
WHERE id = 1
  AND member_only = 0;

SET @package_definition_feature_codes_sql = IF(
    EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 't_package_definition'
          AND COLUMN_NAME = 'feature_codes'
    ),
    'SELECT 1',
    'ALTER TABLE t_package_definition ADD COLUMN feature_codes VARCHAR(1000) DEFAULT NULL'
);
PREPARE package_definition_feature_codes_stmt FROM @package_definition_feature_codes_sql;
EXECUTE package_definition_feature_codes_stmt;
DEALLOCATE PREPARE package_definition_feature_codes_stmt;

UPDATE t_package_definition
SET feature_codes = CASE LOWER(package_code)
    WHEN 'basic' THEN 'product_management,member_management,order_management,store_setting,pos_checkout,pos_shift'
    WHEN 'pro' THEN 'merchant_dashboard,product_management,member_management,employee_management,order_management,marketing_management,report_view,store_setting,pos_checkout,pos_shift'
    WHEN 'enterprise' THEN 'merchant_dashboard,product_management,member_management,employee_management,order_management,marketing_management,report_view,store_setting,pos_checkout,pos_shift'
    ELSE feature_codes
END,
feature_summary = CASE LOWER(package_code)
    WHEN 'basic' THEN '商品中心、会员中心、订单中心、店铺设置、POS 收银、交班结算'
    WHEN 'pro' THEN '商户总览、商品中心、会员中心、员工管理、订单中心、营销中心、经营报表、店铺设置、POS 收银、交班结算'
    WHEN 'enterprise' THEN '商户总览、商品中心、会员中心、员工管理、订单中心、营销中心、经营报表、店铺设置、POS 收银、交班结算'
    ELSE feature_summary
END
WHERE feature_codes IS NULL OR feature_codes = '';

UPDATE t_tenant_subscription ts
LEFT JOIN t_package_definition pd ON ts.package_definition_id = pd.id
SET ts.feature_codes = COALESCE(pd.feature_codes, CASE LOWER(ts.package_code)
        WHEN 'basic' THEN 'product_management,member_management,order_management,store_setting,pos_checkout,pos_shift'
        WHEN 'pro' THEN 'merchant_dashboard,product_management,member_management,employee_management,order_management,marketing_management,report_view,store_setting,pos_checkout,pos_shift'
        WHEN 'enterprise' THEN 'merchant_dashboard,product_management,member_management,employee_management,order_management,marketing_management,report_view,store_setting,pos_checkout,pos_shift'
        ELSE ts.feature_codes
    END),
    ts.feature_summary = COALESCE(pd.feature_summary, CASE LOWER(ts.package_code)
        WHEN 'basic' THEN '商品中心、会员中心、订单中心、店铺设置、POS 收银、交班结算'
        WHEN 'pro' THEN '商户总览、商品中心、会员中心、员工管理、订单中心、营销中心、经营报表、店铺设置、POS 收银、交班结算'
        WHEN 'enterprise' THEN '商户总览、商品中心、会员中心、员工管理、订单中心、营销中心、经营报表、店铺设置、POS 收银、交班结算'
        ELSE ts.feature_summary
    END)
WHERE ts.feature_codes IS NULL OR ts.feature_codes = '';
