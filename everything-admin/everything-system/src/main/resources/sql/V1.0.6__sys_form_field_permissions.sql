-- 自定义表单字段按钮权限
INSERT IGNORE INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time, update_time, deleted)
VALUES
(315, 31, '字段查询', 'system:form:field:list', 'F', '', NULL, NULL, 5, 1, 1, 'system', NOW(), NOW(), 0),
(316, 31, '字段新增', 'system:form:field:add', 'F', '', NULL, NULL, 6, 1, 1, 'system', NOW(), NOW(), 0),
(317, 31, '字段修改', 'system:form:field:edit', 'F', '', NULL, NULL, 7, 1, 1, 'system', NOW(), NOW(), 0),
(318, 31, '字段删除', 'system:form:field:delete', 'F', '', NULL, NULL, 8, 1, 1, 'system', NOW(), NOW(), 0);

INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE id IN (315, 316, 317, 318);
