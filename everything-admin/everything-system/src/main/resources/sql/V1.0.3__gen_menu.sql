-- 代码生成菜单
INSERT INTO sys_menu (parent_id, name, code, type, path, icon, component, sort, visible, status, create_by, create_time)
VALUES (0, '代码生成', 'system:gen:menu', 'C', 'system/gen', 'MagicStick', 'system/gen/index.vue', 11, 1, 1, 'system', NOW());

-- 授权超级管理员访问
INSERT INTO sys_role_menu (role_id, menu_id)
VALUES (1, LAST_INSERT_ID());
