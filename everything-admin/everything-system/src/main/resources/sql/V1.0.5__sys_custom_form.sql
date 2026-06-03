-- 自定义表单定义表
CREATE TABLE IF NOT EXISTS `sys_form_definition` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '表单ID',
    `form_name` VARCHAR(100) NOT NULL COMMENT '表单名称',
    `form_key` VARCHAR(100) NOT NULL COMMENT '表单标识',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '表单描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1正常，0禁用',
    `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_form_key` (`form_key`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='自定义表单定义表';

-- 自定义表单字段表
CREATE TABLE IF NOT EXISTS `sys_form_field` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '字段ID',
    `form_id` BIGINT NOT NULL COMMENT '归属表单ID',
    `field_name` VARCHAR(100) NOT NULL COMMENT '字段名称',
    `field_label` VARCHAR(100) NOT NULL COMMENT '字段标签',
    `field_type` VARCHAR(50) NOT NULL COMMENT '字段类型：input,select,radio,checkbox,textarea,date,datetime,number,file等',
    `sort_order` INT DEFAULT 0 COMMENT '排序',
    `required` TINYINT DEFAULT 0 COMMENT '是否必填：1是，0否',
    `options` JSON DEFAULT NULL COMMENT '选项配置（JSON格式）',
    `validation_rules` VARCHAR(500) DEFAULT NULL COMMENT '验证规则',
    `placeholder` VARCHAR(200) DEFAULT NULL COMMENT '占位提示',
    `default_value` VARCHAR(500) DEFAULT NULL COMMENT '默认值',
    `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_form_id` (`form_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='自定义表单字段表';

-- 自定义表单数据表
CREATE TABLE IF NOT EXISTS `sys_form_data` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '数据ID',
    `form_id` BIGINT NOT NULL COMMENT '表单ID',
    `data_json` JSON NOT NULL COMMENT '表单数据（JSON格式）',
    `submitter_id` BIGINT DEFAULT NULL COMMENT '提交者ID',
    `submit_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
    `create_by` VARCHAR(64) DEFAULT '' COMMENT '创建者',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` VARCHAR(64) DEFAULT '' COMMENT '更新者',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
    PRIMARY KEY (`id`),
    KEY `idx_form_id` (`form_id`),
    KEY `idx_submitter` (`submitter_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='自定义表单数据表';

-- ============================================================
-- 自定义表单菜单（parent_id=2 为系统管理模块）
-- ============================================================

-- 目录：自定义表单
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time, update_time, deleted)
VALUES (30, 2, '自定义表单', 'form', 'M', 'form', NULL, 'Postcard', 17, 1, 1, 'system', NOW(), NOW(), 0);

-- 页面：表单管理
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time, update_time, deleted)
VALUES (31, 30, '表单管理', 'system:form:definition:list', 'C', 'system/form', 'system/form/index.vue', 'EditPen', 1, 1, 1, 'system', NOW(), NOW(), 0);

-- 表单管理按钮权限（code 必须唯一，:list 权限由菜单页面 31 提供）
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time, update_time, deleted)
VALUES
(311, 31, '表单查询', 'system:form:definition:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW(), NOW(), 0),
(312, 31, '表单新增', 'system:form:definition:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW(), NOW(), 0),
(313, 31, '表单修改', 'system:form:definition:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW(), NOW(), 0),
(314, 31, '表单删除', 'system:form:definition:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW(), NOW(), 0);

-- 页面：表单数据
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time, update_time, deleted)
VALUES (32, 30, '表单数据', 'system:form:data:list', 'C', 'system/form-data', 'system/form/data.vue', 'DataBoard', 2, 1, 1, 'system', NOW(), NOW(), 0);

-- 表单数据按钮权限（:list 权限由菜单页面 32 提供）
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time, update_time, deleted)
VALUES
(321, 32, '数据查询', 'system:form:data:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW(), NOW(), 0),
(322, 32, '数据新增', 'system:form:data:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW(), NOW(), 0),
(323, 32, '数据修改', 'system:form:data:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW(), NOW(), 0),
(324, 32, '数据删除', 'system:form:data:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW(), NOW(), 0);

-- 给admin角色授权
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE id IN (30, 31, 32, 311, 312, 313, 314, 321, 322, 323, 324);
