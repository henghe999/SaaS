USE cloudpos;
SET NAMES utf8mb4;

INSERT INTO t_tenant (id, tenant_name, contact_name, contact_phone, address, logo_url, status, expire_time)
VALUES (1, '演示商户', '张店长', '13800000000', '上海市浦东新区', NULL, 1, '2027-12-31 23:59:59')
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_name = new_row.tenant_name,
    contact_name = new_row.contact_name,
    contact_phone = new_row.contact_phone,
    address = new_row.address,
    logo_url = new_row.logo_url,
    status = new_row.status,
    expire_time = new_row.expire_time;

INSERT INTO t_tenant (id, tenant_name, contact_name, contact_phone, address, logo_url, status, expire_time)
VALUES
    (2, '轻食实验店', '王店长', '13800000010', '杭州市西湖区', NULL, 1, '2027-12-31 23:59:59'),
    (3, '便利旗舰店', '陈店长', '13800000011', '深圳市南山区', NULL, 1, '2027-12-31 23:59:59'),
    (4, '待审核示例店', '林申请', '13800000012', '成都市高新区', NULL, 0, '2027-12-31 23:59:59'),
    (5, '冻结示例店', '赵运营', '13800000013', '重庆市渝北区', NULL, 2, '2027-12-31 23:59:59')
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_name = new_row.tenant_name,
    contact_name = new_row.contact_name,
    contact_phone = new_row.contact_phone,
    address = new_row.address,
    logo_url = new_row.logo_url,
    status = new_row.status,
    expire_time = new_row.expire_time;

INSERT INTO t_role (id, tenant_id, role_name, role_code, status)
VALUES
    (1, 0, '平台管理员', 'platform_admin', 1),
    (2, 1, '商户管理员', 'merchant_admin', 1),
    (3, 2, '商户管理员', 'merchant_admin', 1),
    (4, 3, '商户管理员', 'merchant_admin', 1),
    (5, 1, '收银员', 'cashier', 1),
    (6, 2, '收银员', 'cashier', 1),
    (7, 3, '收银员', 'cashier', 1)
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    role_name = new_row.role_name,
    role_code = new_row.role_code,
    status = new_row.status;

INSERT INTO t_permission (id, permission_name, permission_code)
VALUES
    (1, '租户查看', 'tenant:view'),
    (2, '租户新增', 'tenant:add'),
    (3, '租户编辑', 'tenant:edit'),
    (44, '租户删除', 'tenant:delete'),
    (4, '商品查看', 'product:view'),
    (5, '商品新增', 'product:add'),
    (6, '商品编辑', 'product:edit'),
    (7, '商品删除', 'product:delete'),
    (8, '分类查看', 'category:view'),
    (9, '分类新增', 'category:add'),
    (10, '分类编辑', 'category:edit'),
    (11, '分类删除', 'category:delete'),
    (12, '订单查看', 'order:view'),
    (13, '订单创建', 'order:create'),
    (14, '订单退款', 'order:refund'),
    (15, '会员查看', 'member:view'),
    (16, '会员新增', 'member:add'),
    (17, '会员编辑', 'member:edit'),
    (18, '会员充值', 'member:recharge'),
    (19, '优惠券查看', 'coupon:view'),
    (20, '优惠券新增', 'coupon:add'),
    (21, '优惠券编辑', 'coupon:edit'),
    (22, '优惠券发放', 'coupon:issue'),
    (23, '促销查看', 'promotion:view'),
    (24, '促销新增', 'promotion:add'),
    (25, '促销编辑', 'promotion:edit'),
    (26, '报表查看', 'report:view'),
    (27, '套餐查看', 'subscription:view'),
    (28, '套餐新增', 'subscription:add'),
    (29, '套餐编辑', 'subscription:edit'),
    (30, '平台大盘查看', 'platform:dashboard'),
    (31, '员工查看', 'employee:view'),
    (32, '员工新增', 'employee:add'),
    (33, '员工编辑', 'employee:edit'),
    (34, '商品导入', 'product:import'),
    (35, '订单导出', 'order:export'),
    (36, '租户审核', 'tenant:audit'),
    (37, '套餐定义查看', 'package:view'),
    (38, '套餐定义新增', 'package:add'),
    (39, '套餐定义编辑', 'package:edit'),
    (40, '系统配置查看', 'config:view'),
    (41, '系统配置编辑', 'config:edit'),
    (42, '店铺设置', 'store:setting'),
    (43, '交班结算', 'pos:shift')
AS new_row
ON DUPLICATE KEY UPDATE
    permission_name = new_row.permission_name,
    permission_code = new_row.permission_code;

INSERT INTO t_user (id, tenant_id, username, password, nickname, phone, status)
VALUES
    (1, 0, 'platform_admin', '{noop}Admin@123456', '平台管理员', '13900000001', 1),
    (2, 1, 'merchant_admin', '{noop}Admin@123456', '商户管理员', '13900000002', 1),
    (3, 2, 'merchant_admin', '{noop}Admin@123456', '商户管理员', '13900000003', 1),
    (4, 3, 'merchant_admin', '{noop}Admin@123456', '商户管理员', '13900000004', 1),
    (5, 1, 'cashier_01', '{noop}Admin@123456', '一号收银员', '13900000005', 1),
    (6, 2, 'cashier_02', '{noop}Admin@123456', '二号收银员', '13900000006', 1),
    (7, 3, 'cashier_03', '{noop}Admin@123456', '三号收银员', '13900000007', 1)
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    password = new_row.password,
    nickname = new_row.nickname,
    phone = new_row.phone,
    status = new_row.status;

INSERT INTO t_user_role (user_id, role_id)
VALUES (1, 1), (2, 2), (3, 3), (4, 4), (5, 5), (6, 6), (7, 7)
AS new_row
ON DUPLICATE KEY UPDATE user_id = new_row.user_id;

INSERT INTO t_role_permission (role_id, permission_id)
VALUES
    (1, 1), (1, 2), (1, 3), (1, 44), (1, 27), (1, 28), (1, 29), (1, 30), (1, 36), (1, 37), (1, 38), (1, 39), (1, 40), (1, 41),
    (2, 4), (2, 5), (2, 6), (2, 7),
    (2, 8), (2, 9), (2, 10), (2, 11),
    (2, 12), (2, 13), (2, 14),
    (2, 35),
    (2, 15), (2, 16), (2, 17), (2, 18),
    (2, 34),
    (2, 19), (2, 20), (2, 21), (2, 22),
    (2, 23), (2, 24), (2, 25), (2, 26),
    (2, 31), (2, 32), (2, 33), (2, 42),
    (3, 4), (3, 5), (3, 6), (3, 7),
    (3, 8), (3, 9), (3, 10), (3, 11),
    (3, 12), (3, 13), (3, 14),
    (3, 35),
    (3, 15), (3, 16), (3, 17), (3, 18),
    (3, 34),
    (3, 19), (3, 20), (3, 21), (3, 22),
    (3, 23), (3, 24), (3, 25), (3, 26),
    (3, 31), (3, 32), (3, 33), (3, 42),
    (4, 4), (4, 5), (4, 6), (4, 7),
    (4, 8), (4, 9), (4, 10), (4, 11),
    (4, 12), (4, 13), (4, 14),
    (4, 35),
    (4, 15), (4, 16), (4, 17), (4, 18),
    (4, 34),
    (4, 19), (4, 20), (4, 21), (4, 22),
    (4, 23), (4, 24), (4, 25), (4, 26),
    (4, 31), (4, 32), (4, 33), (4, 42),
    (5, 4), (5, 8), (5, 13), (5, 15), (5, 19), (5, 43),
    (6, 4), (6, 8), (6, 13), (6, 15), (6, 19), (6, 43),
    (7, 4), (7, 8), (7, 13), (7, 15), (7, 19), (7, 43)
AS new_row
ON DUPLICATE KEY UPDATE role_id = new_row.role_id;

INSERT INTO t_package_definition (id, package_name, package_code, package_price, feature_codes, feature_summary, sort_order, status)
VALUES
    (1, '基础版', 'basic', 199.00, 'product_management,member_management,order_management,store_setting,pos_checkout,pos_shift', '商品中心、会员中心、订单中心、店铺设置、POS 收银、交班结算', 1, 1),
    (2, '专业版', 'pro', 399.00, 'merchant_dashboard,product_management,member_management,employee_management,order_management,marketing_management,report_view,store_setting,pos_checkout,pos_shift', '商户总览、商品中心、会员中心、员工管理、订单中心、营销中心、经营报表、店铺设置、POS 收银、交班结算', 2, 1),
    (3, '旗舰版', 'enterprise', 699.00, 'merchant_dashboard,product_management,member_management,employee_management,order_management,marketing_management,report_view,store_setting,pos_checkout,pos_shift', '商户总览、商品中心、会员中心、员工管理、订单中心、营销中心、经营报表、店铺设置、POS 收银、交班结算', 3, 1)
AS new_row
ON DUPLICATE KEY UPDATE
    package_name = new_row.package_name,
    package_code = new_row.package_code,
    package_price = new_row.package_price,
    feature_codes = new_row.feature_codes,
    feature_summary = new_row.feature_summary,
    sort_order = new_row.sort_order,
    status = new_row.status;

INSERT INTO t_tenant_subscription (id, tenant_id, package_definition_id, package_name, package_code, subscription_price, feature_codes, feature_summary, status, expire_time)
VALUES
    (1, 1, 2, '专业版', 'pro', 399.00, 'merchant_dashboard,product_management,member_management,employee_management,order_management,marketing_management,report_view,store_setting,pos_checkout,pos_shift', '商户总览、商品中心、会员中心、员工管理、订单中心、营销中心、经营报表、店铺设置、POS 收银、交班结算', 1, '2027-12-31 23:59:59'),
    (2, 2, 1, '基础版', 'basic', 199.00, 'product_management,member_management,order_management,store_setting,pos_checkout,pos_shift', '商品中心、会员中心、订单中心、店铺设置、POS 收银、交班结算', 1, '2027-12-31 23:59:59'),
    (3, 3, 3, '旗舰版', 'enterprise', 699.00, 'merchant_dashboard,product_management,member_management,employee_management,order_management,marketing_management,report_view,store_setting,pos_checkout,pos_shift', '商户总览、商品中心、会员中心、员工管理、订单中心、营销中心、经营报表、店铺设置、POS 收银、交班结算', 1, '2027-12-31 23:59:59'),
    (4, 4, 1, '基础版', 'basic', 199.00, 'product_management,member_management,order_management,store_setting,pos_checkout,pos_shift', '商品中心、会员中心、订单中心、店铺设置、POS 收银、交班结算', 0, '2027-12-31 23:59:59'),
    (5, 5, 2, '专业版', 'pro', 399.00, 'merchant_dashboard,product_management,member_management,employee_management,order_management,marketing_management,report_view,store_setting,pos_checkout,pos_shift', '商户总览、商品中心、会员中心、员工管理、订单中心、营销中心、经营报表、店铺设置、POS 收银、交班结算', 0, '2027-12-31 23:59:59')
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    package_definition_id = new_row.package_definition_id,
    package_name = new_row.package_name,
    package_code = new_row.package_code,
    subscription_price = new_row.subscription_price,
    feature_codes = new_row.feature_codes,
    feature_summary = new_row.feature_summary,
    status = new_row.status,
    expire_time = new_row.expire_time;

INSERT INTO t_system_config (id, config_group, config_key, config_name, config_value, status, remark)
VALUES
    (1, 'system', 'trial.days', '试用天数', '30', 1, '新租户默认试用时长'),
    (2, 'payment', 'payment.enabled', '启用支付方式', 'cash,wechat,alipay,member', 1, '平台默认支付方式'),
    (3, 'notify', 'notify.sms.enabled', '短信通知开关', 'false', 1, '短信通知总开关'),
    (4, 'register', 'register.enabled', '商户自助注册开关', 'true', 1, '控制登录页商户注册入口提交是否被后端接受'),
    (5, 'register', 'register.defaultPackageCode', '注册默认套餐编码', 'basic', 1, '自助注册租户默认绑定的套餐编码')
AS new_row
ON DUPLICATE KEY UPDATE
    config_group = new_row.config_group,
    config_key = new_row.config_key,
    config_name = new_row.config_name,
    config_value = new_row.config_value,
    status = new_row.status,
    remark = new_row.remark;

INSERT INTO t_member_level (id, tenant_id, level_name, discount_rate, points_threshold, status)
VALUES
    (1, 1, '普通会员', 1.00, 0, 1),
    (2, 1, '银卡会员', 0.95, 1000, 1),
    (3, 1, '金卡会员', 0.90, 3000, 1),
    (4, 2, '普通会员', 1.00, 0, 1),
    (5, 2, '黑卡会员', 0.88, 5000, 1),
    (6, 3, '普通会员', 1.00, 0, 1),
    (7, 3, '尊享会员', 0.92, 2000, 1)
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    level_name = new_row.level_name,
    discount_rate = new_row.discount_rate,
    points_threshold = new_row.points_threshold,
    status = new_row.status;

INSERT INTO t_member (id, tenant_id, member_name, phone, level_id, balance, points, status)
VALUES
    (1, 1, '李会员', '13700000001', 1, 100.00, 120, 1),
    (2, 2, '周会员', '13700000002', 4, 80.00, 40, 1),
    (3, 3, '吴会员', '13700000003', 6, 220.00, 680, 1)
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    member_name = new_row.member_name,
    phone = new_row.phone,
    level_id = new_row.level_id,
    balance = new_row.balance,
    points = new_row.points,
    status = new_row.status;

INSERT INTO t_coupon_template (id, tenant_id, template_name, coupon_type, threshold_amount, discount_amount, total_count, issued_count, status, expire_time)
VALUES
    (1, 1, '满 50 减 10', 1, 50.00, 10.00, 1000, 1, 1, '2027-12-31 23:59:59'),
    (2, 2, '轻食店满 60 减 12', 1, 60.00, 12.00, 500, 0, 1, '2027-12-31 23:59:59'),
    (3, 3, '便利店立减 5 元', 2, 0.00, 5.00, 800, 0, 1, '2027-12-31 23:59:59')
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    template_name = new_row.template_name,
    coupon_type = new_row.coupon_type,
    threshold_amount = new_row.threshold_amount,
    discount_amount = new_row.discount_amount,
    total_count = new_row.total_count,
    issued_count = new_row.issued_count,
    status = new_row.status,
    expire_time = new_row.expire_time;

INSERT INTO t_promotion (id, tenant_id, promotion_name, promotion_type, discount_value, start_time, end_time, status, member_only)
VALUES
    (1, 1, '会员日 9 折', 1, 0.90, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 1, 1),
    (2, 2, '轻食周末立减', 2, 8.00, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 1, 0),
    (3, 3, '便利店夜场 95 折', 1, 0.95, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 1, 0)
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    promotion_name = new_row.promotion_name,
    promotion_type = new_row.promotion_type,
    discount_value = new_row.discount_value,
    start_time = new_row.start_time,
    end_time = new_row.end_time,
    status = new_row.status,
    member_only = new_row.member_only;

INSERT INTO t_category (id, tenant_id, category_name, sort_order, status)
VALUES
    (1, 1, '饮品', 1, 1),
    (2, 1, '零食', 2, 1),
    (3, 2, '轻食', 1, 1),
    (4, 3, '日用品', 1, 1)
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    category_name = new_row.category_name,
    sort_order = new_row.sort_order,
    status = new_row.status;

INSERT INTO t_product (id, tenant_id, category_id, product_name, barcode, price, cost_price, stock, image_url, status)
VALUES
    (1, 1, 1, '美式咖啡', '690100000001', 18.00, 8.00, 100, NULL, 1),
    (2, 1, 2, '海盐薯片', '690100000002', 12.00, 6.00, 200, NULL, 1),
    (3, 2, 3, '鸡胸三明治', '690100000003', 28.00, 15.00, 80, NULL, 1),
    (4, 3, 4, '纸巾家庭装', '690100000004', 16.00, 8.00, 300, NULL, 1)
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    category_id = new_row.category_id,
    product_name = new_row.product_name,
    barcode = new_row.barcode,
    price = new_row.price,
    cost_price = new_row.cost_price,
    stock = new_row.stock,
    image_url = new_row.image_url,
    status = new_row.status;

INSERT INTO t_product_sku (id, tenant_id, product_id, sku_code, sku_name, price, stock, status)
VALUES
    (1, 1, 1, '690100000001-S', '小杯', 18.00, 60, 1),
    (2, 1, 1, '690100000001-L', '大杯', 24.00, 40, 1),
    (3, 1, 2, '690100000002-DEFAULT', '默认规格', 12.00, 200, 1),
    (4, 2, 3, '690100000003-DEFAULT', '默认规格', 28.00, 80, 1),
    (5, 3, 4, '690100000004-DEFAULT', '默认规格', 16.00, 300, 1)
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    product_id = new_row.product_id,
    sku_code = new_row.sku_code,
    sku_name = new_row.sku_name,
    price = new_row.price,
    stock = new_row.stock,
    status = new_row.status;

INSERT INTO t_store_setting (id, tenant_id, store_name, receipt_template, payment_config, store_notice)
VALUES
    (1, 1, '演示商户门店', 'STANDARD', 'cash,wechat,alipay,member', '欢迎光临 CloudPOS 演示门店'),
    (2, 2, '轻食实验店', 'LIGHT', 'cash,wechat,alipay', '新品轻食已上线'),
    (3, 3, '便利旗舰店', 'CONVENIENCE', 'cash,wechat,alipay,member', '夜间购物满 39 元立减')
AS new_row
ON DUPLICATE KEY UPDATE
    tenant_id = new_row.tenant_id,
    store_name = new_row.store_name,
    receipt_template = new_row.receipt_template,
    payment_config = new_row.payment_config,
    store_notice = new_row.store_notice;
