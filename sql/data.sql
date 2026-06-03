USE cloudpos;

INSERT INTO t_tenant (id, tenant_name, contact_name, contact_phone, address, logo_url, status, expire_time)
VALUES (1, '演示商户', '张店长', '13800000000', '上海市浦东新区', NULL, 1, '2027-12-31 23:59:59')
ON DUPLICATE KEY UPDATE tenant_name = VALUES(tenant_name);

INSERT INTO t_role (id, tenant_id, role_name, role_code, status)
VALUES
    (1, 0, '平台管理员', 'platform_admin', 1),
    (2, 1, '商户管理员', 'merchant_admin', 1)
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name);

INSERT INTO t_permission (id, permission_name, permission_code)
VALUES
    (1, '租户查看', 'tenant:view'),
    (2, '租户新增', 'tenant:add'),
    (3, '租户编辑', 'tenant:edit'),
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
    (33, '员工编辑', 'employee:edit')
ON DUPLICATE KEY UPDATE permission_name = VALUES(permission_name);

INSERT INTO t_user (id, tenant_id, username, password, nickname, phone, status)
VALUES
    (1, 0, 'platform_admin', '{noop}Admin@123456', '平台管理员', '13900000001', 1),
    (2, 1, 'merchant_admin', '{noop}Admin@123456', '商户管理员', '13900000002', 1)
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname);

INSERT INTO t_user_role (user_id, role_id)
VALUES (1, 1), (2, 2)
ON DUPLICATE KEY UPDATE user_id = VALUES(user_id);

INSERT INTO t_role_permission (role_id, permission_id)
VALUES
    (1, 1), (1, 2), (1, 3), (1, 27), (1, 28), (1, 29), (1, 30),
    (2, 4), (2, 5), (2, 6), (2, 7),
    (2, 8), (2, 9), (2, 10), (2, 11),
    (2, 12), (2, 13), (2, 14),
    (2, 15), (2, 16), (2, 17), (2, 18),
    (2, 19), (2, 20), (2, 21), (2, 22),
    (2, 23), (2, 24), (2, 25), (2, 26),
    (2, 31), (2, 32), (2, 33)
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id);

INSERT INTO t_tenant_subscription (id, tenant_id, package_name, package_code, status, expire_time)
VALUES
    (1, 1, '专业版', 'pro', 1, '2027-12-31 23:59:59')
ON DUPLICATE KEY UPDATE package_name = VALUES(package_name);

INSERT INTO t_member_level (id, tenant_id, level_name, discount_rate, points_threshold, status)
VALUES
    (1, 1, '普通会员', 1.00, 0, 1),
    (2, 1, '银卡会员', 0.95, 1000, 1),
    (3, 1, '金卡会员', 0.90, 3000, 1)
ON DUPLICATE KEY UPDATE level_name = VALUES(level_name);

INSERT INTO t_member (id, tenant_id, member_name, phone, level_id, balance, points, status)
VALUES
    (1, 1, '李会员', '13700000001', 1, 100.00, 120, 1)
ON DUPLICATE KEY UPDATE member_name = VALUES(member_name);

INSERT INTO t_coupon_template (id, tenant_id, template_name, coupon_type, threshold_amount, discount_amount, total_count, issued_count, status, expire_time)
VALUES
    (1, 1, '满 50 减 10', 1, 50.00, 10.00, 1000, 1, 1, '2027-12-31 23:59:59')
ON DUPLICATE KEY UPDATE template_name = VALUES(template_name);

INSERT INTO t_promotion (id, tenant_id, promotion_name, promotion_type, discount_value, start_time, end_time, status)
VALUES
    (1, 1, '会员日 9 折', 1, 0.90, '2026-06-01 00:00:00', '2026-12-31 23:59:59', 1)
ON DUPLICATE KEY UPDATE promotion_name = VALUES(promotion_name);

INSERT INTO t_category (id, tenant_id, category_name, sort_order, status)
VALUES
    (1, 1, '饮品', 1, 1),
    (2, 1, '零食', 2, 1)
ON DUPLICATE KEY UPDATE category_name = VALUES(category_name);

INSERT INTO t_product (id, tenant_id, category_id, product_name, barcode, price, cost_price, stock, image_url, status)
VALUES
    (1, 1, 1, '美式咖啡', '690100000001', 18.00, 8.00, 100, NULL, 1),
    (2, 1, 2, '海盐薯片', '690100000002', 12.00, 6.00, 200, NULL, 1)
ON DUPLICATE KEY UPDATE product_name = VALUES(product_name);
