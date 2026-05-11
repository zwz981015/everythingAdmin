package com.everything.system.service.impl;

import com.everything.system.mapper.SysConfigMapper;
import com.everything.system.service.ConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 系统配置服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConfigServiceImpl implements ConfigService {

    private final SysConfigMapper sysConfigMapper;

    private static final int DEFAULT_LOGIN_MAX_FAIL_COUNT = 5;
    private static final int DEFAULT_PASSWORD_MIN_LENGTH = 8;
    private static final long DEFAULT_TOKEN_EXPIRE = 86400L;
    private static final boolean DEFAULT_CAPTCHA_ENABLED = true;
    private static final int DEFAULT_UPLOAD_MAX_SIZE = 10;
    private static final String DEFAULT_UPLOAD_ALLOW_TYPES = "jpg,jpeg,png,gif,pdf";
    private static final String DEFAULT_SYSTEM_NAME = "EverythingAdmin";
    private static final String DEFAULT_SYSTEM_LOGO = "";
    private static final String DEFAULT_COPYRIGHT = "Copyright © 2024 EverythingAdmin";
    private static final String DEFAULT_RUSTFS_ENDPOINT = "http://140.143.209.189:9001";
    private static final String DEFAULT_RUSTFS_ACCESS_KEY = "";
    private static final String DEFAULT_RUSTFS_SECRET_KEY = "";
    private static final String DEFAULT_RUSTFS_BUCKET = "everything";
    private static final String DEFAULT_RUSTFS_REGION = "us-east-1";

    @Override
    public int getLoginMaxFailCount() {
        return getIntValue("sys.login.maxFailCount", DEFAULT_LOGIN_MAX_FAIL_COUNT);
    }

    @Override
    public int getPasswordMinLength() {
        return getIntValue("sys.password.minLength", DEFAULT_PASSWORD_MIN_LENGTH);
    }

    @Override
    public long getTokenExpire() {
        String value = sysConfigMapper.selectByKey("sys.token.expire");
        if (value == null || value.isEmpty()) {
            return DEFAULT_TOKEN_EXPIRE;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            log.warn("Invalid token expire config: {}", value);
            return DEFAULT_TOKEN_EXPIRE;
        }
    }

    @Override
    public boolean isCaptchaEnabled() {
        String value = sysConfigMapper.selectByKey("sys.login.captcha");
        if (value == null || value.isEmpty()) {
            return DEFAULT_CAPTCHA_ENABLED;
        }
        return "true".equalsIgnoreCase(value) || "1".equals(value);
    }

    @Override
    public int getUploadMaxSize() {
        return getIntValue("sys.upload.maxSize", DEFAULT_UPLOAD_MAX_SIZE);
    }

    @Override
    public String getUploadAllowTypes() {
        String value = sysConfigMapper.selectByKey("sys.upload.allowTypes");
        return value != null && !value.isEmpty() ? value : DEFAULT_UPLOAD_ALLOW_TYPES;
    }

    @Override
    public String getSystemName() {
        String value = sysConfigMapper.selectByKey("sys.system.name");
        return value != null && !value.isEmpty() ? value : DEFAULT_SYSTEM_NAME;
    }

    @Override
    public String getSystemLogo() {
        String value = sysConfigMapper.selectByKey("sys.system.logo");
        return value != null ? value : DEFAULT_SYSTEM_LOGO;
    }

    @Override
    public String getCopyright() {
        String value = sysConfigMapper.selectByKey("sys.copyright");
        return value != null && !value.isEmpty() ? value : DEFAULT_COPYRIGHT;
    }

    @Override
    public String getRustFsEndpoint() {
        String value = sysConfigMapper.selectByKey("rustfs.endpoint");
        return value != null && !value.isEmpty() ? value : DEFAULT_RUSTFS_ENDPOINT;
    }

    @Override
    public String getRustFsAccessKey() {
        String value = sysConfigMapper.selectByKey("rustfs.access-key");
        return value != null && !value.isEmpty() ? value : DEFAULT_RUSTFS_ACCESS_KEY;
    }

    @Override
    public String getRustFsSecretKey() {
        String value = sysConfigMapper.selectByKey("rustfs.secret-key");
        return value != null && !value.isEmpty() ? value : DEFAULT_RUSTFS_SECRET_KEY;
    }

    @Override
    public String getRustFsBucket() {
        String value = sysConfigMapper.selectByKey("rustfs.bucket");
        return value != null && !value.isEmpty() ? value : DEFAULT_RUSTFS_BUCKET;
    }

    @Override
    public String getRustFsRegion() {
        String value = sysConfigMapper.selectByKey("rustfs.region");
        return value != null && !value.isEmpty() ? value : DEFAULT_RUSTFS_REGION;
    }

    private int getIntValue(String key, int defaultValue) {
        String value = sysConfigMapper.selectByKey(key);
        if (value == null || value.isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            log.warn("Invalid int config for key {}: {}", key, value);
            return defaultValue;
        }
    }
}
