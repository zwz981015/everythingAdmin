package com.everything.system.service;

import java.util.Map;

/**
 * 验证码服务接口
 */
public interface CaptchaService {

    /**
     * 生成验证码
     * @return 验证码信息（key, code, image），如果关闭验证码则返回null
     */
    Map<String, String> generateCaptcha();

    /**
     * 校验验证码
     * @param captchaKey 验证码key
     * @param captchaCode 用户输入的验证码
     * @return 是否验证通过
     */
    boolean verifyCaptcha(String captchaKey, String captchaCode);

    /**
     * 验证码是否启用
     */
    boolean isCaptchaEnabled();
}
