-- 系统配置表
CREATE TABLE IF NOT EXISTS `sys_config` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    `name` VARCHAR(100) NOT NULL COMMENT '配置名称',
    `config_key` VARCHAR(100) NOT NULL COMMENT '配置键名',
    `config_value` VARCHAR(500) NOT NULL COMMENT '配置值',
    `type` VARCHAR(20) DEFAULT 'custom' COMMENT '配置类型：system=系统配置，custom=自定义',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `status` TINYINT DEFAULT 1 COMMENT '状态：1正常，0禁用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '删除标志：0未删除，1已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统配置表';

-- 初始化系统配置数据
INSERT INTO `sys_config` (`name`, `config_key`, `config_value`, `type`, `remark`, `status`) VALUES
('系统名称', 'sys.system.name', 'EverythingAdmin', 'system', '系统名称', 1),
('系统Logo', 'sys.system.logo', '', 'system', '系统Logo URL', 1),
('版权信息', 'sys.copyright', 'Copyright © 2024 EverythingAdmin', 'system', '底部版权信息', 1),
('用户初始密码', 'sys.user.defaultPassword', '123456', 'system', '新建用户默认密码', 1),
('登录验证码', 'sys.login.captcha', 'true', 'system', '是否开启登录验证码', 1),
('最大登录失败次数', 'sys.login.maxFailCount', '5', 'system', '登录失败最大次数', 1),
('密码最小长度', 'sys.password.minLength', '8', 'system', '密码最小长度要求', 1);
