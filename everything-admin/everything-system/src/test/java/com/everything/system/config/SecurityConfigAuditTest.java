package com.everything.system.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("安全配置审计")
class SecurityConfigAuditTest {

    @Test
    @DisplayName("JWT secret 不应有默认回退值")
    void jwtSecret_shouldNotHaveDefaultFallback() throws Exception {
        var yaml = new Yaml();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application.yml")) {
            assertNotNull(in, "application.yml should exist");
            Map<String, Object> config = yaml.load(in);

            @SuppressWarnings("unchecked")
            Map<String, Object> jwt = (Map<String, Object>) config.get("jwt");
            String secret = (String) jwt.get("secret");

            assertFalse(secret.contains(":"),
                "JWT secret should not have a default fallback: " + secret +
                ". Use ${JWT_SECRET} without a colon-default so the app fails fast if not set.");
        }
    }

    @Test
    @DisplayName("生产环境应存在 application-prod.yml 配置文件")
    void productionProfile_shouldHaveProdConfig() {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application-prod.yml")) {
            assertNotNull(in, "application-prod.yml should exist for production security overrides");
        } catch (Exception e) {
            fail("application-prod.yml must exist: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("生产环境 Swagger UI 应默认禁用")
    void prodConfig_shouldDisableSwagger() throws Exception {
        var yaml = new Yaml();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("application-prod.yml")) {
            assertNotNull(in, "application-prod.yml must exist");
            Map<String, Object> config = yaml.load(in);

            @SuppressWarnings("unchecked")
            Map<String, Object> springdoc = (Map<String, Object>) config.get("springdoc");
            assertNotNull(springdoc, "springdoc config should exist in application-prod.yml");

            @SuppressWarnings("unchecked")
            Map<String, Object> swaggerUi = (Map<String, Object>) springdoc.get("swagger-ui");
            @SuppressWarnings("unchecked")
            Map<String, Object> apiDocs = (Map<String, Object>) springdoc.get("api-docs");

            boolean swaggerEnabled = swaggerUi != null && !Boolean.FALSE.equals(swaggerUi.get("enabled"));
            boolean apiDocsEnabled = apiDocs != null && !Boolean.FALSE.equals(apiDocs.get("enabled"));

            assertFalse(swaggerEnabled, "Swagger UI should be disabled in production");
            assertFalse(apiDocsEnabled, "API docs should be disabled in production");
        }
    }
}
