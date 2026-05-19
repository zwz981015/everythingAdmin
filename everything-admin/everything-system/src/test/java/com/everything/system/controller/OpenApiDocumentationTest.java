package com.everything.system.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("OpenAPI 文档端点")
class OpenApiDocumentationTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(
                new HealthController()
        ).build();
    }

    @Test
    @DisplayName("HealthController 应有 @Tag 注解标记为健康检查")
    void healthController_hasTagAnnotation() {
        var cls = HealthController.class;
        var tags = cls.getAnnotationsByType(io.swagger.v3.oas.annotations.tags.Tag.class);
        assert tags.length > 0 : "HealthController should have @Tag annotation for OpenAPI grouping";
    }

    @Test
    @DisplayName("GET /health 方法应有 @Operation 注解")
    void healthEndpoint_hasOperationAnnotation() throws NoSuchMethodException {
        var method = HealthController.class.getMethod("health");
        var operation = method.getAnnotation(io.swagger.v3.oas.annotations.Operation.class);
        assert operation != null : "health() should have @Operation annotation for OpenAPI";
    }
}
