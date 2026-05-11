package com.everything.system.service.impl;

import com.everything.system.mapper.SysConfigMapper;
import com.everything.system.service.CaptchaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 验证码服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CaptchaServiceImpl implements CaptchaService {

    private final SysConfigMapper sysConfigMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CAPTCHA_PREFIX = "admin:captcha:";
    private static final int CAPTCHA_EXPIRE_MINUTES = 5;
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int CODE_LENGTH = 4;

    @Override
    public Map<String, String> generateCaptcha() {
        if (!isCaptchaEnabled()) {
            return null;
        }

        String code = generateRandomCode();
        String captchaKey = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        String imageBase64 = generateCaptchaImage(code);

        // 存入Redis，5分钟过期
        redisTemplate.opsForValue().set(CAPTCHA_PREFIX + captchaKey, code,
                CAPTCHA_EXPIRE_MINUTES, TimeUnit.MINUTES);

        Map<String, String> result = new HashMap<>();
        result.put("captchaKey", captchaKey);
        result.put("code", code); // 调试模式使用，生产环境应移除
        result.put("image", imageBase64);
        return result;
    }

    @Override
    public boolean verifyCaptcha(String captchaKey, String captchaCode) {
        if (captchaKey == null || captchaCode == null) {
            return false;
        }

        String key = CAPTCHA_PREFIX + captchaKey;
        Object storedCode = redisTemplate.opsForValue().get(key);

        if (storedCode == null) {
            return false;
        }

        boolean matches = storedCode.toString().equalsIgnoreCase(captchaCode);
        if (matches) {
            // 验证成功后删除验证码
            redisTemplate.delete(key);
        }
        return matches;
    }

    @Override
    public boolean isCaptchaEnabled() {
        String value = sysConfigMapper.selectByKey("sys.login.captcha");
        return "true".equalsIgnoreCase(value) || "1".equals(value);
    }

    private String generateRandomCode() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder code = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }

    private String generateCaptchaImage(String code) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // 背景
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // 干扰线
        Random random = new Random();
        for (int i = 0; i < 5; i++) {
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
            g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT),
                    random.nextInt(WIDTH), random.nextInt(HEIGHT));
        }

        // 验证码
        g.setFont(new Font("Arial", Font.BOLD, 24));
        for (int i = 0; i < code.length(); i++) {
            g.setColor(new Color(random.nextInt(50), random.nextInt(150), random.nextInt(100)));
            g.drawString(String.valueOf(code.charAt(i)), 20 + i * 25, 28);
        }

        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "png", baos);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (IOException e) {
            log.error("生成验证码图片失败", e);
            return "";
        }
    }
}
