-- 菜单关联表单：新增 form_key 字段
ALTER TABLE sys_menu ADD COLUMN form_key VARCHAR(100) DEFAULT NULL COMMENT '关联表单key' AFTER component;
ALTER TABLE sys_menu ADD INDEX idx_form_key (form_key);

-- 菜单模式：data=数据管理, render=表单填写
ALTER TABLE sys_menu ADD COLUMN menu_mode VARCHAR(20) DEFAULT 'data' COMMENT '菜单模式: data=数据管理, render=表单填写' AFTER form_key;
