package com.everything.system.service;

/**
 * 系统配置服务接口
 */
public interface ConfigService {

    /**
     * 获取登录失败最大次数
     */
    int getLoginMaxFailCount();

    /**
     * 获取密码最小长度
     */
    int getPasswordMinLength();

    /**
     * 获取Token有效期（秒）
     */
    long getTokenExpire();

    /**
     * 是否开启验证码
     */
    boolean isCaptchaEnabled();

    /**
     * 获取文件上传大小限制（MB）
     */
    int getUploadMaxSize();

    /**
     * 获取允许上传的文件类型
     */
    String getUploadAllowTypes();

    /**
     * 获取系统名称
     */
    String getSystemName();

    /**
     * 获取系统Logo URL
     */
    String getSystemLogo();

    /**
     * 获取底部版权信息
     */
    String getCopyright();

    /**
     * 获取 RustFS Endpoint
     */
    String getRustFsEndpoint();

    /**
     * 获取 RustFS Access Key
     */
    String getRustFsAccessKey();

    /**
     * 获取 RustFS Secret Key
     */
    String getRustFsSecretKey();

    /**
     * 获取 RustFS Bucket
     */
    String getRustFsBucket();

    /**
     * 获取 RustFS Region
     */
    String getRustFsRegion();
}
