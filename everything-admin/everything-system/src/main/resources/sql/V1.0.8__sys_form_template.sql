-- 表单模板预置数据（status=1 启用态，formKey tpl_ 前缀）
-- 模板表单定义

-- 请假申请模板
INSERT INTO sys_form_definition (id, form_name, form_key, description, status, create_by, deleted)
VALUES (1001, '请假申请', 'tpl_leave_request', '员工请假申请表模板，包含请假类型、起止时间和原因', 1, 'system', 0);

INSERT INTO sys_form_field (id, form_id, field_name, field_label, field_type, sort_order, required, placeholder, create_by, deleted)
VALUES
(1001, 1001, 'employee_name', '姓名', 'input', 0, 1, '请输入姓名', 'system', 0),
(1002, 1001, 'department', '部门', 'input', 1, 1, '请输入部门', 'system', 0),
(1003, 1001, 'leave_type', '请假类型', 'select', 2, 1, '请选择请假类型', 'system', 0),
(1004, 1001, 'start_date', '开始日期', 'date', 3, 1, '请选择开始日期', 'system', 0),
(1005, 1001, 'end_date', '结束日期', 'date', 4, 1, '请选择结束日期', 'system', 0),
(1006, 1001, 'reason', '请假原因', 'textarea', 5, 1, '请详细说明请假原因', 'system', 0);

UPDATE sys_form_field SET options = '["事假","病假","年假","调休","婚假","产假","其他"]' WHERE id = 1003;

-- 满意度调查模板
INSERT INTO sys_form_definition (id, form_name, form_key, description, status, create_by, deleted)
VALUES (1002, '满意度调查', 'tpl_satisfaction_survey', '客户或员工满意度调查模板，包含评分和建议', 1, 'system', 0);

INSERT INTO sys_form_field (id, form_id, field_name, field_label, field_type, sort_order, required, placeholder, create_by, deleted)
VALUES
(1007, 1002, 'satisfaction_rating', '整体满意度', 'rate', 0, 1, '', 'system', 0),
(1008, 1002, 'service_rating', '服务评价', 'rate', 1, 0, '', 'system', 0),
(1009, 1002, 'suggestions', '改进建议', 'textarea', 2, 0, '请留下您的宝贵建议', 'system', 0),
(1010, 1002, 'contact', '联系方式', 'input', 3, 0, '手机号或邮箱（选填）', 'system', 0);

-- 报名登记模板
INSERT INTO sys_form_definition (id, form_name, form_key, description, status, create_by, deleted)
VALUES (1003, '报名登记', 'tpl_registration', '活动或课程报名登记模板，包含基本信息收集', 1, 'system', 0);

INSERT INTO sys_form_field (id, form_id, field_name, field_label, field_type, sort_order, required, placeholder, create_by, deleted)
VALUES
(1011, 1003, 'name', '姓名', 'input', 0, 1, '请输入姓名', 'system', 0),
(1012, 1003, 'phone', '手机号', 'input', 1, 1, '请输入手机号', 'system', 0),
(1013, 1003, 'email', '邮箱', 'input', 2, 0, '请输入邮箱地址', 'system', 0),
(1014, 1003, 'notes', '备注', 'textarea', 3, 0, '其他需要说明的信息', 'system', 0);
