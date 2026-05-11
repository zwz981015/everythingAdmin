-- ${functionName}菜单
INSERT INTO sys_menu (parent_id, name, code, type, path, icon, component, sort, visible, status, create_by, create_time)
VALUES (0, '${functionName!}', '${moduleName}:${businessName}:menu', 'C', '${moduleName}/${businessName}', 'Table', '${moduleName}/${businessName}/index.vue', 1, 1, 1, '${functionAuthor!"admin"}', NOW());

-- 授权超级管理员访问
INSERT INTO sys_role_menu (role_id, menu_id)
VALUES (1, LAST_INSERT_ID());
