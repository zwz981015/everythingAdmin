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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务表';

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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务日志表';

-- ============================================================
-- 插入定时任务菜单（parent_id=1 为系统管理模块）
-- ============================================================
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time, update_time, deleted)
VALUES
(201, 1, '任务管理', 'system:job:list', 'C', 'system/job', 'system/job/index.vue', 'Timer', 6, 1, 1, 'system', NOW(), NOW(), 0),
(202, 1, '任务日志', 'system:job:log', 'C', 'system/job-log', 'system/job/jobLog.vue', 'Document', 7, 1, 1, 'system', NOW(), NOW(), 0);

-- 插入任务管理按钮权限
INSERT INTO sys_menu (id, parent_id, name, code, type, path, component, icon, sort, visible, status, create_by, create_time, update_time, deleted)
VALUES
(2011, 201, '任务查询', 'system:job:query', 'F', '', NULL, NULL, 1, 1, 1, 'system', NOW(), NOW(), 0),
(2012, 201, '任务新增', 'system:job:add', 'F', '', NULL, NULL, 2, 1, 1, 'system', NOW(), NOW(), 0),
(2013, 201, '任务修改', 'system:job:edit', 'F', '', NULL, NULL, 3, 1, 1, 'system', NOW(), NOW(), 0),
(2014, 201, '任务删除', 'system:job:remove', 'F', '', NULL, NULL, 4, 1, 1, 'system', NOW(), NOW(), 0),
(2016, 201, '任务暂停', 'system:job:pause', 'F', '', NULL, NULL, 6, 1, 1, 'system', NOW(), NOW(), 0),
(2017, 201, '任务恢复', 'system:job:resume', 'F', '', NULL, NULL, 7, 1, 1, 'system', NOW(), NOW(), 0),
(2018, 201, '任务执行', 'system:job:run', 'F', '', NULL, NULL, 8, 1, 1, 'system', NOW(), NOW(), 0);

-- 给admin角色授权
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE id IN (201, 202, 2011, 2012, 2013, 2014, 2016, 2017, 2018);
