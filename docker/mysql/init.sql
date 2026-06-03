-- ============================================================
-- Everything Admin 数据库初始化脚本
-- 数据库: everything_admin
-- 字符集: utf8mb4（支持中文及多语言）
-- ============================================================

CREATE DATABASE IF NOT EXISTS everything_admin DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE everything_admin;

-- ============================================================
-- 用户表 sys_user
-- ============================================================
CREATE TABLE sys_user (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(200) NOT NULL COMMENT '密码',
    nickname    VARCHAR(50)  COMMENT '昵称',
    email       VARCHAR(100) COMMENT '邮箱',
    phone       VARCHAR(20)  COMMENT '手机号',
    gender      VARCHAR(10)  COMMENT '性别',
    avatar      VARCHAR(255) COMMENT '头像',
    status      TINYINT      DEFAULT 1 COMMENT '状态 0禁用 1启用',
    dept_id     BIGINT       COMMENT '部门ID',
    create_by   VARCHAR(50)  COMMENT '创建者',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(50)  COMMENT '更新者',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      DEFAULT 0 COMMENT '是否删除',
    INDEX idx_dept_id (dept_id),
    INDEX idx_username (username),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='用户表';

-- ============================================================
-- 部门表 sys_dept
-- ============================================================
CREATE TABLE sys_dept (
    id          BIGINT      PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    parent_id   BIGINT      DEFAULT 0 COMMENT '父部门ID',
    name        VARCHAR(50) NOT NULL COMMENT '部门名称',
    code        VARCHAR(50) NOT NULL COMMENT '部门编码',
    leader      VARCHAR(50) COMMENT '负责人',
    leader_name VARCHAR(50) COMMENT '负责人姓名',
    phone       VARCHAR(20) COMMENT '联系电话',
    email       VARCHAR(100) COMMENT '邮箱',
    sort        INT         DEFAULT 0 COMMENT '排序',
    status      TINYINT     DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_by   VARCHAR(50) COMMENT '创建者',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(50) COMMENT '更新者',
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT     DEFAULT 0 COMMENT '是否删除',
    INDEX idx_parent_id (parent_id),
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='部门表';

-- ============================================================
-- 角色表 sys_role
-- ============================================================
CREATE TABLE sys_role (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    name        VARCHAR(50)  NOT NULL COMMENT '角色名称',
    code        VARCHAR(50)  NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '描述',
    data_scope  VARCHAR(50)  DEFAULT '1' COMMENT '数据范围 1全部 2本人 3本部门 4本部门及以下 5自定义',
    sort        INT          DEFAULT 0 COMMENT '排序',
    status      TINYINT      DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_by   VARCHAR(50)  COMMENT '创建者',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(50)  COMMENT '更新者',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      DEFAULT 0 COMMENT '是否删除',
    INDEX idx_code (code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='角色表';

-- ============================================================
-- 菜单表 sys_menu
-- ============================================================
CREATE TABLE sys_menu (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    parent_id   BIGINT       DEFAULT 0 COMMENT '父菜单ID',
    name        VARCHAR(50)  NOT NULL COMMENT '菜单名称',
    code        VARCHAR(100) NOT NULL UNIQUE COMMENT '菜单编码',
    type        VARCHAR(10)  NOT NULL COMMENT '类型 M目录 C菜单 F按钮',
    path        VARCHAR(200) COMMENT '路由路径',
    icon        VARCHAR(100) COMMENT '图标',
    component   VARCHAR(255) COMMENT '组件路径',
    sort        INT          DEFAULT 0 COMMENT '排序',
    visible     TINYINT      DEFAULT 1 COMMENT '是否显示 0否 1是',
    status      TINYINT      DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_by   VARCHAR(50)  COMMENT '创建者',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(50)  COMMENT '更新者',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      DEFAULT 0 COMMENT '是否删除',
    INDEX idx_parent_id (parent_id),
    INDEX idx_code (code),
    INDEX idx_type (type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='菜单表';

-- ============================================================
-- 用户角色关联表 sys_user_role
-- ============================================================
CREATE TABLE sys_user_role (
    id      BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    INDEX idx_user_id (user_id),
    INDEX idx_role_id (role_id),
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- ============================================================
-- 角色菜单关联表 sys_role_menu
-- ============================================================
CREATE TABLE sys_role_menu (
    id      BIGINT PRIMARY KEY AUTO_INCREMENT,
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    INDEX idx_role_id (role_id),
    INDEX idx_menu_id (menu_id),
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='角色菜单关联表';

-- ============================================================
-- 角色数据权限表 sys_role_data_scope
-- ============================================================
CREATE TABLE sys_role_data_scope (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    role_id     BIGINT       NOT NULL COMMENT '角色ID',
    scope_type  VARCHAR(10)  NOT NULL COMMENT '范围类型',
    scope_value VARCHAR(500) COMMENT '范围值 存储部门ID列表',
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='角色数据权限表';

-- ============================================================
-- 系统配置表 sys_config（与 SysConfig.java 实体一致）
-- ============================================================
CREATE TABLE sys_config (
    id           BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    config_key   VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键名',
    config_value VARCHAR(500) NOT NULL COMMENT '配置值',
    config_type  VARCHAR(10)  DEFAULT 'string' COMMENT '类型 string number boolean json',
    config_group VARCHAR(50)  COMMENT '分组',
    description  VARCHAR(200) COMMENT '描述',
    status       TINYINT      DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_by    VARCHAR(50)  COMMENT '创建者',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by    VARCHAR(50)  COMMENT '更新者',
    update_time  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      DEFAULT 0 COMMENT '是否删除',
    INDEX idx_config_key (config_key),
    INDEX idx_config_group (config_group)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='系统配置表';

-- ============================================================
-- 操作日志表 sys_log_operation
-- ============================================================
CREATE TABLE sys_log_operation (
    id             BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id        BIGINT       COMMENT '用户ID',
    username       VARCHAR(50)  COMMENT '用户名',
    operation      VARCHAR(100) COMMENT '操作名称',
    method         VARCHAR(200) COMMENT '请求方法',
    request_url    VARCHAR(500) COMMENT '请求URL',
    request_method VARCHAR(10)  COMMENT '请求方式',
    request_params TEXT         COMMENT '请求参数',
    response_data  TEXT         COMMENT '返回数据',
    ip             VARCHAR(50)  COMMENT 'IP地址',
    location       VARCHAR(100) COMMENT '操作地点',
    status         TINYINT      COMMENT '状态 0异常 1成功',
    error_msg      TEXT         COMMENT '错误信息',
    operation_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_user_id (user_id),
    INDEX idx_username (username),
    INDEX idx_operation (operation),
    INDEX idx_operation_time (operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='操作日志表';

-- ============================================================
-- 登录日志表 sys_log_login
-- ============================================================
CREATE TABLE sys_log_login (
    id         BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id    BIGINT       COMMENT '用户ID',
    username   VARCHAR(50)  COMMENT '用户名',
    login_type VARCHAR(10)  COMMENT '登录类型 1登录 2登出',
    ip         VARCHAR(50)  COMMENT 'IP地址',
    location   VARCHAR(100) COMMENT '登录地点',
    device     VARCHAR(100) COMMENT '设备信息',
    status     TINYINT      COMMENT '状态 0失败 1成功',
    error_msg  VARCHAR(200) COMMENT '错误信息',
    login_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    INDEX idx_user_id (user_id),
    INDEX idx_username (username),
    INDEX idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='登录日志表';

-- ============================================================
-- 代码生成业务表 gen_table（与 GenTable.java 实体一致）
-- ============================================================
CREATE TABLE gen_table (
    table_id        BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '编号',
    table_name      VARCHAR(200) DEFAULT '' COMMENT '表名称',
    table_comment   VARCHAR(500) DEFAULT '' COMMENT '表描述',
    class_name      VARCHAR(100) DEFAULT '' COMMENT '实体类名称',
    tpl_category    VARCHAR(200) DEFAULT 'crud' COMMENT '使用的模板（crud单表操作 tree树表操作）',
    package_name    VARCHAR(100) DEFAULT '' COMMENT '生成包路径',
    module_name     VARCHAR(30)  DEFAULT '' COMMENT '生成模块名',
    business_name   VARCHAR(30)  DEFAULT '' COMMENT '生成业务名',
    function_name   VARCHAR(50)  DEFAULT '' COMMENT '生成功能名',
    function_author VARCHAR(50)  DEFAULT '' COMMENT '生成功能作者',
    gen_type        CHAR         DEFAULT '0' COMMENT '生成代码方式（0zip压缩包 1自定义路径）',
    gen_path        VARCHAR(200) DEFAULT '/' COMMENT '生成路径（不填默认项目路径）',
    options         VARCHAR(1000) DEFAULT '' COMMENT '其它生成选项',
    create_by       VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       VARCHAR(64)  DEFAULT '' COMMENT '更新者',
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark          VARCHAR(500) DEFAULT NULL COMMENT '备注',
    deleted         TINYINT      DEFAULT 0 COMMENT '删除标志：0未删除，1已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='代码生成业务表';

-- ============================================================
-- 代码生成业务表字段 gen_table_column（与 GenTableColumn.java 实体一致）
-- ============================================================
CREATE TABLE gen_table_column (
    column_id      BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '编号',
    table_id       BIGINT       DEFAULT 0 COMMENT '归属表编号',
    column_name    VARCHAR(200) DEFAULT '' COMMENT '列名称',
    column_comment VARCHAR(500) DEFAULT '' COMMENT '列描述',
    column_type    VARCHAR(100) DEFAULT '' COMMENT '列类型',
    java_type      VARCHAR(500) DEFAULT '' COMMENT 'JAVA类型',
    java_field     VARCHAR(200) DEFAULT '' COMMENT 'JAVA字段名',
    is_pk          CHAR         DEFAULT '0' COMMENT '是否主键（1是）',
    is_increment   CHAR         DEFAULT '0' COMMENT '是否自增（1是）',
    is_required    CHAR         DEFAULT '0' COMMENT '是否必填（1是）',
    is_insert      CHAR         DEFAULT '0' COMMENT '是否为插入字段（1是）',
    is_edit        CHAR         DEFAULT '0' COMMENT '是否编辑字段（1是）',
    is_list        CHAR         DEFAULT '0' COMMENT '是否列表字段（1是）',
    is_query       CHAR         DEFAULT '0' COMMENT '是否查询字段（1是）',
    query_type     VARCHAR(200) DEFAULT 'EQ' COMMENT '查询方式（等于、不等于、大于、小于、范围）',
    html_type      VARCHAR(200) DEFAULT '' COMMENT '显示类型（文本框、文本域、下拉框、复选框、单选框、日期控件）',
    dict_type      VARCHAR(200) DEFAULT '' COMMENT '字典类型',
    sort           INT          DEFAULT 0 COMMENT '排序',
    create_by      VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    create_time    DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by      VARCHAR(64)  DEFAULT '' COMMENT '更新者',
    update_time    DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark         VARCHAR(500) DEFAULT NULL COMMENT '备注',
    deleted        TINYINT      DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
    INDEX idx_table_id (table_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='代码生成业务表字段';

-- ============================================================
-- 定时任务表 sys_job
-- ============================================================
CREATE TABLE sys_job (
    job_id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '任务ID',
    job_name        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '任务名称',
    job_group       VARCHAR(64)  NOT NULL DEFAULT 'DEFAULT' COMMENT '任务组名',
    invoke_target   VARCHAR(500) NOT NULL COMMENT '调用目标字符串',
    cron_expression VARCHAR(255) NOT NULL DEFAULT '' COMMENT 'cron执行表达式',
    misfire_policy  VARCHAR(20)  DEFAULT '3' COMMENT '计划执行错误策略（1立即执行 2执行一次 3放弃执行）',
    concurrent      TINYINT      DEFAULT 1 COMMENT '是否并发执行（0允许 1禁止）',
    status          TINYINT      DEFAULT 1 COMMENT '状态（0暂停 1正常）',
    create_by       VARCHAR(64)  DEFAULT '' COMMENT '创建者',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by       VARCHAR(64)  DEFAULT '' COMMENT '更新者',
    update_time     DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark          VARCHAR(500) DEFAULT '' COMMENT '备注信息',
    deleted         TINYINT      DEFAULT 0 COMMENT '是否删除',
    INDEX idx_status (status),
    INDEX idx_job_group (job_group)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='定时任务表';

-- ============================================================
-- 定时任务日志表 sys_job_log
-- ============================================================
CREATE TABLE sys_job_log (
    job_log_id      BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '任务日志ID',
    job_id          BIGINT       NOT NULL COMMENT '任务ID',
    job_name        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '任务名称',
    job_group       VARCHAR(64)  NOT NULL DEFAULT 'DEFAULT' COMMENT '任务组名',
    invoke_target   VARCHAR(500) NOT NULL COMMENT '调用目标字符串',
    job_message     VARCHAR(500) DEFAULT '' COMMENT '日志信息',
    status          TINYINT      DEFAULT 1 COMMENT '执行状态（0失败 1正常）',
    exception_info  TEXT         COMMENT '异常信息',
    start_time      DATETIME     COMMENT '开始时间',
    stop_time       DATETIME     COMMENT '结束时间',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_job_id (job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='定时任务日志表';

-- ============================================================
-- 文件管理表 sys_file
-- ============================================================
CREATE TABLE sys_file (
    file_id         BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '文件ID',
    file_name       VARCHAR(255) NOT NULL COMMENT '存储文件名',
    original_name   VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_path       VARCHAR(500) NOT NULL COMMENT '文件路径/URL',
    file_size       BIGINT       NOT NULL DEFAULT 0 COMMENT '文件大小(字节)',
    file_type       VARCHAR(50)  DEFAULT '' COMMENT '文件扩展名',
    mime_type       VARCHAR(100) DEFAULT '' COMMENT 'MIME类型',
    storage_type    VARCHAR(20)  DEFAULT 's3' COMMENT '存储类型(local/s3)',
    create_by       VARCHAR(64)  DEFAULT '' COMMENT '上传人',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    deleted         TINYINT      DEFAULT 0 COMMENT '逻辑删除(0正常 1删除)'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='文件管理表';

-- ============================================================
-- 数据字典表 sys_dict
-- ============================================================
CREATE TABLE sys_dict (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '字典ID',
    name        VARCHAR(100) NOT NULL COMMENT '字典名称',
    code        VARCHAR(100) NOT NULL COMMENT '字典编码',
    type        VARCHAR(10)  DEFAULT 'D' COMMENT '字典类型 C分类 D数据项',
    sort        INT          DEFAULT 0 COMMENT '排序',
    status      TINYINT      DEFAULT 1 COMMENT '状态 0禁用 1正常',
    remark      VARCHAR(500) COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      DEFAULT 0 COMMENT '删除标志',
    UNIQUE KEY uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='数据字典表';

-- ============================================================
-- 数据字典项表 sys_dict_item
-- ============================================================
CREATE TABLE sys_dict_item (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '字典项ID',
    dict_id     BIGINT       NOT NULL COMMENT '字典ID',
    label       VARCHAR(100) NOT NULL COMMENT '字典项标签',
    value       VARCHAR(100) NOT NULL COMMENT '字典项值',
    sort        INT          DEFAULT 0 COMMENT '排序',
    status      TINYINT      DEFAULT 1 COMMENT '状态 0禁用 1正常',
    remark      VARCHAR(500) COMMENT '备注',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      DEFAULT 0 COMMENT '删除标志',
    INDEX idx_dict_id (dict_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='数据字典项表';

-- ============================================================
-- 通知表 sys_notification
-- ============================================================
CREATE TABLE sys_notification (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    user_id     BIGINT       NOT NULL COMMENT '接收用户ID',
    title       VARCHAR(200) NOT NULL COMMENT '标题',
    content     TEXT         COMMENT '内容',
    type        TINYINT      DEFAULT 1 COMMENT '类型 1系统通知 2消息 3待办',
    is_read     TINYINT      DEFAULT 0 COMMENT '是否已读 0未读 1已读',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted     TINYINT      DEFAULT 0 COMMENT '删除标志',
    INDEX idx_user_id (user_id),
    INDEX idx_user_read (user_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE utf8mb4_unicode_ci COMMENT='通知表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 初始化部门
INSERT INTO sys_dept (id, parent_id, name, code, leader, leader_name, phone, email, sort, status, create_by, create_time)
VALUES
(1, 0, '总公司', 'TOP', 'admin', '管理员', '13800000001', 'admin@everything.com', 1, 1, 'system', NOW()),
(2, 1, '技术部', 'TECH', 'zhangsan', '张三', '13800000002', 'tech@everything.com', 1, 1, 'system', NOW()),
(3, 1, '产品部', 'PRODUCT', 'lisi', '李四', '13800000003', 'product@everything.com', 2, 1, 'system', NOW()),
(4, 1, '运营部', 'OPS', 'wangwu', '王五', '13800000004', 'ops@everything.com', 3, 1, 'system', NOW());

-- 初始化角色
INSERT INTO sys_role (id, name, code, description, data_scope, status, create_by, create_time)
VALUES
(1, '超级管理员', 'SUPER_ADMIN', '系统内置超级管理员，拥有所有权限', '1', 1, 'system', NOW()),
(2, '普通用户', 'USER', '普通用户，拥有基础权限', '3', 1, 'system', NOW());

-- 初始化用户（密码: admin123，BCrypt 加密）
INSERT INTO sys_user (id, username, password, nickname, email, phone, gender, status, dept_id, create_by, create_time)
VALUES
(1, 'admin', '$2a$10$LZ7OmSnmKNza/cKT9XfxJ.3fGSyk6DBgSqZl6ig7vYgx8B5JD6zJC', '管理员', 'admin@everything.com', '13800000001', '1', 1, 1, 'system', NOW()),
(2, 'zhangsan', '$2a$10$LZ7OmSnmKNza/cKT9XfxJ.3fGSyk6DBgSqZl6ig7vYgx8B5JD6zJC', '张三', 'zhangsan@everything.com', '13800000002', '1', 1, 2, 'system', NOW());

-- 绑定用户与角色
INSERT INTO sys_user_role (user_id, role_id)
VALUES
(1, 1),
(2, 2);

-- ============================================================
-- 菜单数据
-- ============================================================

-- 一级菜单：仪表盘
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (1, 0, '仪表盘', 'dashboard', 'C', 'dashboard', 'dashboard/index.vue', 'Odometer', 1, 1, 1, 'system', NOW());

-- 一级菜单：系统管理（目录）
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (2, 0, '系统管理', 'system', 'M', 'system', NULL, 'Setting', 2, 1, 1, 'system', NOW());

-- 二级菜单：用户管理
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (10, 2, '用户管理', 'system:user:list', 'C', 'system/user', 'system/user/index.vue', 'User', 1, 1, 1, 'system', NOW());

-- 用户管理按钮权限
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(101, 10, '用户查询', 'system:user:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(102, 10, '用户新增', 'system:user:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(103, 10, '用户修改', 'system:user:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW()),
(104, 10, '用户删除', 'system:user:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW()),
(105, 10, '用户导出', 'system:user:export', 'F', '', NULL, NULL, 5, 1, 1, 'system', NOW()),
(106, 10, '重置密码', 'system:user:resetPwd', 'F', '', NULL, NULL, 6, 1, 1, 'system', NOW());

-- 二级菜单：角色管理
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (11, 2, '角色管理', 'system:role:list', 'C', 'system/role', 'system/role/index.vue', 'Avatar', 2, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(111, 11, '角色查询', 'system:role:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(112, 11, '角色新增', 'system:role:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(113, 11, '角色修改', 'system:role:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW()),
(114, 11, '角色删除', 'system:role:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW());

-- 二级菜单：菜单管理
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (12, 2, '菜单管理', 'system:menu:list', 'C', 'system/menu', 'system/menu/index.vue', 'Menu', 3, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(121, 12, '菜单查询', 'system:menu:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(122, 12, '菜单新增', 'system:menu:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(123, 12, '菜单修改', 'system:menu:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW()),
(124, 12, '菜单删除', 'system:\1:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW());

-- 二级菜单：部门管理
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (13, 2, '部门管理', 'system:dept:list', 'C', 'system/dept', 'system/dept/index.vue', 'OfficeBuilding', 4, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(131, 13, '部门查询', 'system:dept:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(132, 13, '部门新增', 'system:dept:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(133, 13, '部门修改', 'system:dept:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW()),
(134, 13, '部门删除', 'system:dept:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW());

-- 二级菜单：字典管理
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (14, 2, '字典管理', 'system:dict:list', 'C', 'system/dict', 'system/dict/index.vue', 'Collection', 5, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(141, 14, '字典查询', 'system:dict:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(142, 14, '字典新增', 'system:dict:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(143, 14, '字典修改', 'system:dict:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW()),
(144, 14, '字典删除', 'system:\1:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW());

-- 二级菜单：系统配置
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (15, 2, '系统配置', 'system:config:list', 'C', 'system/config', 'system/config/index.vue', 'Tools', 6, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(151, 15, '配置查询', 'system:config:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(152, 15, '配置新增', 'system:config:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(153, 15, '配置修改', 'system:config:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW()),
(154, 15, '配置删除', 'system:\1:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW());

-- 二级菜单：在线用户
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (16, 2, '在线用户', 'system:online:list', 'C', 'system/online', 'system/online/index.vue', 'Connection', 7, 1, 1, 'system', NOW());

-- 二级菜单：通知管理
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (17, 2, '通知管理', 'system:notification:list', 'C', 'system/notification', 'system/notification/index.vue', 'Bell', 8, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(171, 17, '通知查询', 'system:notification:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(172, 17, '通知新增', 'system:notification:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(173, 17, '通知删除', 'system:\1:delete', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW());

-- 二级菜单：日志管理（目录）
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (18, 2, '日志管理', 'log', 'M', 'log', NULL, 'Document', 9, 1, 1, 'system', NOW());

-- 三级菜单：登录日志
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (20, 18, '登录日志', 'system:log:login:list', 'C', 'system/log-login', 'system/logLogin/index.vue', 'Notebook', 1, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(201, 20, '登录日志查询', 'system:log:login:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(202, 20, '登录日志删除', 'system:\1:delete', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(203, 20, '登录日志导出', 'system:log:login:export', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW());

-- 三级菜单：操作日志
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (21, 18, '操作日志', 'system:log:operation:list', 'C', 'system/log-operation', 'system/logOperation/index.vue', 'Tickets', 2, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(211, 21, '操作日志查询', 'system:log:operation:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(212, 21, '操作日志删除', 'system:\1:delete', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(213, 21, '操作日志导出', 'system:log:operation:export', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW());

-- 二级菜单：定时任务
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (22, 2, '任务管理', 'system:job:list', 'C', 'system/job', 'system/job/index.vue', 'Timer', 10, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(221, 22, '任务查询', 'system:job:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(222, 22, '任务新增', 'system:job:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(223, 22, '任务修改', 'system:job:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW()),
(224, 22, '任务删除', 'system:\1:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW()),
(225, 22, '任务暂停', 'system:job:pause', 'F', '', NULL, NULL, 5, 1, 1, 'system', NOW()),
(226, 22, '任务恢复', 'system:job:resume', 'F', '', NULL, NULL, 6, 1, 1, 'system', NOW()),
(227, 22, '任务执行', 'system:job:run', 'F', '', NULL, NULL, 7, 1, 1, 'system', NOW());

-- 三级菜单：任务日志
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (23, 22, '任务日志', 'system:job:log:list', 'C', 'system/job-log', 'system/job/jobLog.vue', 'Document', 8, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(231, 23, '任务日志查询', 'system:job:log:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(232, 23, '任务日志删除', 'system:\1:delete', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW());

-- 二级菜单：文件管理
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (24, 2, '文件管理', 'system:file:list', 'C', 'system/file', 'system/file/index.vue', 'Folder', 11, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(241, 24, '文件上传', 'system:file:upload', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(242, 24, '文件下载', 'system:file:download', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(243, 24, '文件删除', 'system:file:delete', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW());

-- 二级菜单：代码生成
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (25, 2, '代码生成', 'system:gen:list', 'C', 'system/gen', 'system/gen/index.vue', 'MagicStick', 12, 1, 1, 'system', NOW());

INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(251, 25, '代码生成查询', 'system:gen:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(252, 25, '代码生成导入', 'system:gen:import', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(253, 25, '代码生成修改', 'system:gen:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW()),
(254, 25, '代码生成删除', 'system:\1:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW()),
(255, 25, '代码生成预览', 'system:gen:preview', 'F', '', NULL, NULL, 5, 1, 1, 'system', NOW()),
(256, 25, '代码生成下载', 'system:gen:code', 'F', '', NULL, NULL, 6, 1, 1, 'system', NOW());

-- 二级菜单：系统监控
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (26, 2, '系统监控', 'system:monitor:list', 'C', 'system/monitor', 'system/monitor/index.vue', 'Monitor', 13, 1, 1, 'system', NOW());

-- 二级菜单：缓存管理
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (27, 2, '缓存管理', 'system:cache:list', 'C', 'system/cache', 'system/cache/index.vue', 'Coin', 14, 1, 1, 'system', NOW());

-- 二级菜单：Swagger文档
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (28, 2, '接口文档', 'system:swagger', 'C', 'system/swagger', 'system/swagger/index.vue', 'Link', 15, 1, 1, 'system', NOW());

-- 二级菜单：数据导出
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (29, 2, '数据导出', 'system:export', 'C', 'system/export', 'system/export/index.vue', 'Download', 16, 1, 1, 'system', NOW());

-- 目录：自定义表单
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (30, 2, '自定义表单', 'form', 'M', 'form', NULL, 'Postcard', 17, 1, 1, 'system', NOW());

-- 页面：表单管理
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (31, 30, '表单管理', 'system:form:definition:list', 'C', 'system/form', 'system/form/index.vue', 'EditPen', 1, 1, 1, 'system', NOW());

-- 表单管理按钮权限（code 必须唯一，:list 权限由菜单页面 31 提供）
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(311, 31, '表单查询', 'system:form:definition:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(312, 31, '表单新增', 'system:form:definition:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(313, 31, '表单修改', 'system:form:definition:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW()),
(314, 31, '表单删除', 'system:form:definition:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW());

-- 页面：表单数据
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES (32, 30, '表单数据', 'system:form:data:list', 'C', 'system/form-data', 'system/form/data.vue', 'DataBoard', 2, 1, 1, 'system', NOW());

-- 表单数据按钮权限（:list 权限由菜单页面 32 提供）
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time)
VALUES
(321, 32, '数据查询', 'system:form:data:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW()),
(322, 32, '数据新增', 'system:form:data:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW()),
(323, 32, '数据修改', 'system:form:data:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW()),
(324, 32, '数据删除', 'system:form:data:delete', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW());

-- ============================================================
-- 超级管理员角色菜单授权（所有菜单）
-- ============================================================
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu;

-- 普通用户角色菜单授权（仅仪表盘）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 2, id FROM sys_menu WHERE id IN (1);

-- ============================================================
-- 系统配置初始数据
-- ============================================================
INSERT INTO sys_config (config_key, config_value, config_type, config_group, description, status, create_by)
VALUES
('sys.token.expire',     '86400',                 'number',  'auth',   'Token 有效期（秒）',       1, 'system'),
('sys.token.secret',     'everything-admin-secret','string',  'auth',   'Token 签名密钥',           1, 'system'),
('sys.upload.maxSize',   '10',                    'number',  'upload', '上传文件最大大小（MB）',    1, 'system'),
('sys.upload.allowTypes','jpg,jpeg,png,gif,pdf',  'string',  'upload', '允许上传的文件类型',        1, 'system'),
('sys.log.retain.days',  '90',                    'number',  'log',    '日志保留天数',              1, 'system'),
('sys.system.name',      'EverythingAdmin',       'string',  'system', '系统名称',                  1, 'system'),
('sys.system.logo',      '',                      'string',  'system', '系统Logo',                  1, 'system'),
('sys.copyright',        'Copyright © 2024 EverythingAdmin', 'string', 'system', '底部版权信息',    1, 'system'),
('sys.user.defaultPassword', '123456',            'string',  'system', '新建用户默认密码',          1, 'system'),
('sys.login.captcha',    'false',                 'boolean', 'auth',   '是否开启登录验证码',        1, 'system'),
('sys.login.maxFailCount','5',                    'number',  'auth',   '登录失败最大次数',          1, 'system'),
('sys.password.minLength','8',                    'number',  'auth',   '密码最小长度要求',          1, 'system'),
('rustfs.endpoint',       'http://140.143.209.189:9001', 'string',  'rustfs', 'RustFS 服务端点',           1, 'system'),
('rustfs.access-key',     '',                            'string',  'rustfs', 'RustFS 访问密钥',           1, 'system'),
('rustfs.secret-key',     '',                            'string',  'rustfs', 'RustFS 秘密密钥',           1, 'system'),
('rustfs.bucket',         'everything',                  'string',  'rustfs', 'RustFS 存储桶名称',         1, 'system'),
('rustfs.region',         'us-east-1',                   'string',  'rustfs', 'RustFS 区域',               1, 'system');

-- ============================================================
-- 数据字典初始数据
-- ============================================================

-- 用户状态
INSERT INTO sys_dict (id, name, code, type, sort, status, remark) VALUES
(1, '用户状态', 'sys_user_status', 'D', 1, 1, '用户状态字典');
INSERT INTO sys_dict_item (dict_id, label, value, sort, status) VALUES
(1, '正常', '1', 1, 1),
(1, '禁用', '0', 2, 1);

-- 性别
INSERT INTO sys_dict (id, name, code, type, sort, status, remark) VALUES
(2, '性别', 'sys_user_sex', 'D', 2, 1, '用户性别字典');
INSERT INTO sys_dict_item (dict_id, label, value, sort, status) VALUES
(2, '男', '1', 1, 1),
(2, '女', '2', 2, 1),
(2, '未知', '0', 3, 1);

-- 菜单类型
INSERT INTO sys_dict (id, name, code, type, sort, status, remark) VALUES
(3, '菜单类型', 'sys_menu_type', 'D', 3, 1, '菜单类型字典');
INSERT INTO sys_dict_item (dict_id, label, value, sort, status) VALUES
(3, '目录', 'M', 1, 1),
(3, '菜单', 'C', 2, 1),
(3, '按钮', 'F', 3, 1);

-- 显示状态
INSERT INTO sys_dict (id, name, code, type, sort, status, remark) VALUES
(4, '显示状态', 'sys_show_hide', 'D', 4, 1, '显示状态字典');
INSERT INTO sys_dict_item (dict_id, label, value, sort, status) VALUES
(4, '显示', '1', 1, 1),
(4, '隐藏', '0', 2, 1);

-- 通用状态
INSERT INTO sys_dict (id, name, code, type, sort, status, remark) VALUES
(5, '通用状态', 'sys_normal_disable', 'D', 5, 1, '通用状态字典');
INSERT INTO sys_dict_item (dict_id, label, value, sort, status) VALUES
(5, '正常', '1', 1, 1),
(5, '停用', '0', 2, 1);

-- 操作状态
INSERT INTO sys_dict (id, name, code, type, sort, status, remark) VALUES
(6, '操作状态', 'sys_operation_status', 'D', 6, 1, '操作状态字典');
INSERT INTO sys_dict_item (dict_id, label, value, sort, status) VALUES
(6, '成功', '1', 1, 1),
(6, '失败', '0', 2, 1);

-- 登录类型
INSERT INTO sys_dict (id, name, code, type, sort, status, remark) VALUES
(7, '登录类型', 'sys_login_type', 'D', 7, 1, '登录类型字典');
INSERT INTO sys_dict_item (dict_id, label, value, sort, status) VALUES
(7, '登录', '1', 1, 1),
(7, '登出', '2', 2, 1);

-- 通知类型
INSERT INTO sys_dict (id, name, code, type, sort, status, remark) VALUES
(8, '通知类型', 'sys_notice_type', 'D', 8, 1, '通知类型字典');
INSERT INTO sys_dict_item (dict_id, label, value, sort, status) VALUES
(8, '系统通知', '1', 1, 1),
(8, '消息提醒', '2', 2, 1),
(8, '待办事项', '3', 3, 1);

-- 任务状态
INSERT INTO sys_dict (id, name, code, type, sort, status, remark) VALUES
(9, '任务状态', 'sys_job_status', 'D', 9, 1, '定时任务状态字典');
INSERT INTO sys_dict_item (dict_id, label, value, sort, status) VALUES
(9, '运行', '1', 1, 1),
(9, '暂停', '0', 2, 1);

-- 任务策略
INSERT INTO sys_dict (id, name, code, type, sort, status, remark) VALUES
(10, '任务策略', 'sys_job_misfire', 'D', 10, 1, '计划执行错误策略字典');
INSERT INTO sys_dict_item (dict_id, label, value, sort, status) VALUES
(10, '立即执行', '1', 1, 1),
(10, '执行一次', '2', 2, 1),
(10, '放弃执行', '3', 3, 1);

-- 通知初始数据
INSERT INTO sys_notification (user_id, title, content, type, is_read) VALUES
(1, '欢迎使用 EverythingAdmin', '欢迎登录 EverythingAdmin 管理系统！本系统提供了用户管理、角色管理、菜单管理、部门管理、字典管理、系统配置、日志管理、定时任务、文件管理、代码生成等功能，祝您使用愉快！', 1, 0),
(1, '系统初始化完成', '系统已完成初始化配置，默认管理员账号为 admin，请及时修改默认密码。', 1, 0);
