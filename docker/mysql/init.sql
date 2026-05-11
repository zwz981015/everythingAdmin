-- ============================================================
-- Everything Admin 数据库初始化脚本
-- 数据库: everything_admin
-- 字符集: utf8mb4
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================================
-- 部门表 sys_dept
-- ============================================================
CREATE TABLE sys_dept (
    id          BIGINT      PRIMARY KEY AUTO_INCREMENT COMMENT '部门ID',
    parent_id   BIGINT      DEFAULT 0 COMMENT '父部门ID',
    name        VARCHAR(50) NOT NULL COMMENT '部门名称',
    code        VARCHAR(50) NOT NULL COMMENT '部门编码',
    leader      VARCHAR(50) COMMENT '负责人',
    sort        INT         DEFAULT 0 COMMENT '排序',
    status      TINYINT     DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_by   VARCHAR(50) COMMENT '创建者',
    create_time DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(50) COMMENT '更新者',
    update_time DATETIME    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT     DEFAULT 0 COMMENT '是否删除',
    INDEX idx_parent_id (parent_id),
    INDEX idx_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- ============================================================
-- 角色表 sys_role
-- ============================================================
CREATE TABLE sys_role (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    name        VARCHAR(50)  NOT NULL COMMENT '角色名称',
    code        VARCHAR(50)  NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '描述',
    data_scope  VARCHAR(50)  DEFAULT '1' COMMENT '数据范围 1全部 2本人 3本部门 4本部门及以下 5自定义',
    status      TINYINT      DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_by   VARCHAR(50)  COMMENT '创建者',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by   VARCHAR(50)  COMMENT '更新者',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      DEFAULT 0 COMMENT '是否删除',
    INDEX idx_code (code),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================================
-- 菜单表 sys_menu
-- ============================================================
CREATE TABLE sys_menu (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '菜单ID',
    parent_id   BIGINT       DEFAULT 0 COMMENT '父菜单ID',
    name        VARCHAR(50)  NOT NULL COMMENT '菜单名称',
    code        VARCHAR(100) NOT NULL UNIQUE COMMENT '菜单编码',
    type        VARCHAR(10)  NOT NULL COMMENT '类型 M菜单 C按钮 A接口',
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ============================================================
-- 角色数据权限表 sys_role_data_scope
-- ============================================================
CREATE TABLE sys_role_data_scope (
    id          BIGINT       PRIMARY KEY AUTO_INCREMENT,
    role_id     BIGINT       NOT NULL COMMENT '角色ID',
    scope_type  VARCHAR(10)  NOT NULL COMMENT '范围类型',
    scope_value VARCHAR(500) COMMENT '范围值 存储部门ID列表',
    INDEX idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色数据权限表';

-- ============================================================
-- 系统参数表 sys_config
-- ============================================================
CREATE TABLE sys_config (
    id           BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '参数ID',
    config_key   VARCHAR(100) NOT NULL UNIQUE COMMENT '参数键',
    config_value VARCHAR(500) NOT NULL COMMENT '参数值',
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统参数表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- ============================================================
-- 代码生成配置表 gen_code_config
-- ============================================================
CREATE TABLE gen_code_config (
    id            BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    table_name    VARCHAR(100) NOT NULL COMMENT '表名',
    table_comment VARCHAR(200) COMMENT '表注释',
    entity_name   VARCHAR(100) COMMENT '实体名',
    module_name   VARCHAR(100) COMMENT '模块名',
    package_name  VARCHAR(200) COMMENT '包路径',
    author        VARCHAR(50)  COMMENT '作者',
    table_prefix  VARCHAR(50)  COMMENT '表前缀',
    generate_type VARCHAR(10)  DEFAULT 'zip' COMMENT '生成方式 zip war',
    front_type    VARCHAR(10)  DEFAULT 'vue' COMMENT '前端类型 vue react',
    status        TINYINT      DEFAULT 1 COMMENT '状态 0禁用 1启用',
    create_by     VARCHAR(50)  COMMENT '创建者',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_by     VARCHAR(50)  COMMENT '更新者',
    update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT      DEFAULT 0 COMMENT '是否删除',
    INDEX idx_table_name (table_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码生成配置表';

-- ============================================================
-- 代码生成字段表 gen_table_column
-- ============================================================
CREATE TABLE gen_table_column (
    id             BIGINT       PRIMARY KEY AUTO_INCREMENT COMMENT '字段ID',
    config_id      BIGINT       NOT NULL COMMENT '配置ID',
    column_name    VARCHAR(100) NOT NULL COMMENT '字段名',
    column_comment VARCHAR(200) COMMENT '字段注释',
    column_type    VARCHAR(50)  COMMENT '字段类型',
    java_type      VARCHAR(50)  COMMENT 'Java类型',
    java_field     VARCHAR(50)  COMMENT 'Java字段名',
    is_pk          TINYINT      COMMENT '是否主键',
    is_required    TINYINT      COMMENT '是否必填',
    is_list        TINYINT      COMMENT '是否列表显示',
    is_form        TINYINT      COMMENT '是否表单字段',
    query_type     VARCHAR(10)  DEFAULT 'EQ' COMMENT '查询方式',
    form_type      VARCHAR(20)  DEFAULT 'input' COMMENT '表单类型',
    grid_type      VARCHAR(20)  DEFAULT 'input' COMMENT '列表显示类型',
    sort           INT          DEFAULT 0 COMMENT '排序',
    INDEX idx_config_id (config_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='代码生成字段表';

-- ============================================================
-- 初始化数据
-- ============================================================

-- 初始化顶级部门
INSERT INTO sys_dept (id, parent_id, name, code, leader, sort, status, create_by, create_time)
VALUES (1, 0, '总公司', 'TOP', '管理员', 1, 1, 'system', NOW());

-- 初始化超级管理员角色
INSERT INTO sys_role (id, name, code, description, data_scope, status, create_by, create_time)
VALUES (1, '超级管理员', 'SUPER_ADMIN', '系统内置超级管理员，拥有所有权限', '1', 1, 'system', NOW());

-- 初始化超级管理员用户（密码: admin123，BCrypt 加密）
INSERT INTO sys_user (id, username, password, nickname, email, status, dept_id, create_by, create_time)
VALUES (1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE/TU9XaJq8WCa', '管理员', 'admin@everything.com', 1, 1, 'system', NOW());

-- 绑定超级管理员与角色
INSERT INTO sys_user_role (user_id, role_id)
VALUES (1, 1);

-- 初始化系统参数
INSERT INTO sys_config (config_key, config_value, config_type, config_group, description, status, create_by)
VALUES
    ('sys.token.expire',     '86400',                 'number',  'auth',   'Token 有效期（秒）',       1, 'system'),
    ('sys.token.secret',     'everything-admin-secret','string',  'auth',   'Token 签名密钥',           1, 'system'),
    ('sys.upload.maxSize',   '10',                    'number',  'upload', '上传文件最大大小（MB）',    1, 'system'),
    ('sys.upload.allowTypes','jpg,jpeg,png,gif,pdf',  'string',  'upload', '允许上传的文件类型',        1, 'system'),
    ('sys.log.retain.days',  '90',                    'number',  'log',    '日志保留天数',              1, 'system');

-- ============================================================
-- 定时任务表 sys_job
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_job (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务表';

-- ============================================================
-- 定时任务日志表 sys_job_log
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_job_log (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务日志表';

-- 定时任务菜单
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_time, update_time, deleted)
VALUES
(200, 1, '定时任务', NULL, 'dir', 'system/job', NULL, 'Timer', 6, 1, 1, NOW(), NOW(), 0),
(201, 200, '任务管理', 'system:job:list', 'menu', 'system/job', 'system/job/index.vue', 'Timer', 1, 1, 1, NOW(), NOW(), 0),
(202, 200, '任务日志', 'system:job:log', 'menu', 'system/job-log', 'system/job/jobLog.vue', 'Document', 2, 1, 1, NOW(), NOW(), 0),
(2011, 201, '任务查询', 'system:job:query', 'button', '', NULL, NULL, 1, 1, 1, NOW(), NOW(), 0),
(2012, 201, '任务新增', 'system:job:add', 'button', '', NULL, NULL, 2, 1, 1, NOW(), NOW(), 0),
(2013, 201, '任务修改', 'system:job:edit', 'button', '', NULL, NULL, 3, 1, 1, NOW(), NOW(), 0),
(2014, 201, '任务删除', 'system:job:remove', 'button', '', NULL, NULL, 4, 1, 1, NOW(), NOW(), 0),
(2015, 201, '任务导出', 'system:job:export', 'button', '', NULL, NULL, 5, 1, 1, NOW(), NOW(), 0),
(2016, 201, '任务暂停', 'system:job:pause', 'button', '', NULL, NULL, 6, 1, 1, NOW(), NOW(), 0),
(2017, 201, '任务恢复', 'system:job:resume', 'button', '', NULL, NULL, 7, 1, 1, NOW(), NOW(), 0),
(2018, 201, '任务执行', 'system:job:run', 'button', '', NULL, NULL, 8, 1, 1, NOW(), NOW(), 0);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE id BETWEEN 200 AND 202 OR id BETWEEN 2011 AND 2018;

-- ============================================================
-- 文件管理表 sys_file
-- ============================================================
CREATE TABLE IF NOT EXISTS sys_file (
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件管理表';

-- 文件管理菜单
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_time, update_time, deleted)
VALUES
(210, 1, '文件管理', 'system:file:list', 'C', '/system/file', 'system/file/index', 'Folder', 7, 1, 1, NOW(), NOW(), 0),
(211, 210, '文件上传', 'system:file:upload', 'F', NULL, NULL, NULL, 1, 1, 1, NOW(), NOW(), 0),
(212, 210, '文件下载', 'system:file:download', 'F', NULL, NULL, NULL, 2, 1, 1, NOW(), NOW(), 0),
(213, 210, '文件删除', 'system:file:delete', 'F', NULL, NULL, NULL, 3, 1, 1, NOW(), NOW(), 0);

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE id BETWEEN 210 AND 213;
