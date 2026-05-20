package com.everything.system.config;

import com.everything.common.exception.GlobalExceptionHandler;
import com.everything.common.exception.ServiceException;
import com.everything.common.result.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("错误响应脱敏测试")
class ErrorResponseSanitizationTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Nested
    @DisplayName("系统异常不应泄露内部信息")
    class InternalErrorSanitization {

        @Test
        @DisplayName("通用 Exception 返回安全消息")
        void shouldReturnSafeMessageForGenericException() {
            Result<Void> result = handler.handleException(
                    new RuntimeException("数据库连接失败: jdbc:mysql://192.168.1.1:3306/db"));
            assertEquals("服务器内部错误", result.getMessage());
        }

        @Test
        @DisplayName("类型不匹配异常不泄露参数名")
        void shouldNotLeakParamNameInTypeMismatch() throws Exception {
            var exception = new MethodArgumentTypeMismatchException(
                    "value", Integer.class, "abc", null, null);
            Result<Void> result = handler.handleTypeMismatchException(exception);
            assertEquals("参数类型不匹配", result.getMessage());
        }
    }

    @Nested
    @DisplayName("ServiceException 消息控制")
    class ServiceExceptionSanitization {

        @Test
        @DisplayName("ServiceException 消息正常返回")
        void shouldReturnServiceExceptionMessage() {
            Result<Void> result = handler.handleServiceException(
                    new ServiceException(400, "用户名不能为空"));
            assertEquals("用户名不能为空", result.getMessage());
        }
    }
}
