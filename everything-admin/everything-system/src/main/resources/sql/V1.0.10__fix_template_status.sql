-- 修复模板表单状态：启用模板以便菜单直接访问
UPDATE sys_form_definition SET status = 1 WHERE form_key LIKE 'tpl_%' AND status = 0;
