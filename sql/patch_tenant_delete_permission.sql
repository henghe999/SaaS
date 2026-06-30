USE cloudpos;
SET NAMES utf8mb4;

INSERT INTO t_permission (id, permission_name, permission_code)
VALUES (44, '租户删除', 'tenant:delete')
AS new_row
ON DUPLICATE KEY UPDATE
    permission_name = new_row.permission_name,
    permission_code = new_row.permission_code;

INSERT INTO t_role_permission (role_id, permission_id)
VALUES (1, 44)
AS new_row
ON DUPLICATE KEY UPDATE
    role_id = new_row.role_id;
