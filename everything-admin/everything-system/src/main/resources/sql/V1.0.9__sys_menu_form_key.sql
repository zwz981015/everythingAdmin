-- 菜单关联表单：新增 form_key 字段
ALTER TABLE sys_menu ADD COLUMN form_key VARCHAR(100) DEFAULT NULL COMMENT '关联表单key' AFTER component;
ALTER TABLE sys_menu ADD INDEX idx_form_key (form_key);
