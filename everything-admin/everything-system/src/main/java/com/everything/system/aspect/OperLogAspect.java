package com.everything.system.aspect;

import com.everything.common.security.JwtUtils;
import com.everything.common.security.LoginUser;
import com.everything.system.entity.LogOperation;
import com.everything.system.service.LogOperationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Date;

/**
 * 操作日志切面
 * 自动记录带有 @OperLog 注解的方法
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private final LogOperationService logOperationService;
    private final JwtUtils jwtUtils;

    @Pointcut("@annotation(com.everything.system.aspect.OperLog)")
    public void operLogPointcut() {}

    @Around("operLogPointcut()")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        int status = 1;
        String errorMsg = null;

        try {
            result = point.proceed();
            return result;
        } catch (Throwable e) {
            status = 0;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            long costTime = System.currentTimeMillis() - startTime;
            try {
                saveOperLog(point, result, status, errorMsg, costTime);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
    }

    @Async
    protected void saveOperLog(ProceedingJoinPoint point, Object result, int status, String errorMsg, long costTime) {
        try {
            LogOperation operLog = new LogOperation();
            operLog.setOperationTime(new Date());

            // 获取当前用户
            LoginUser loginUser = getCurrentLoginUser();
            if (loginUser != null) {
                operLog.setUserId(loginUser.getUserId());
                operLog.setUsername(loginUser.getUsername());
            }

            // 获取请求信息
            HttpServletRequest request = getHttpServletRequest();
            if (request != null) {
                operLog.setRequestUrl(request.getRequestURI());
                operLog.setRequestMethod(request.getMethod());
                operLog.setIp(getClientIp(request));
                // 获取请求参数
                operLog.setRequestParams(getRequestParams(request));
            }

            // 获取方法信息
            Method method = getMethod(point);
            if (method != null) {
                OperLog annotation = method.getAnnotation(OperLog.class);
                if (annotation != null) {
                    operLog.setOperation(annotation.value());
                }
                operLog.setMethod(method.getName());
            }

            operLog.setStatus(status);
            operLog.setErrorMsg(errorMsg);

            logOperationService.saveLog(operLog);
        } catch (Exception e) {
            log.error("保存操作日志异常", e);
        }
    }

    private LoginUser getCurrentLoginUser() {
        try {
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
                return (LoginUser) authentication.getPrincipal();
            }
        } catch (Exception e) {
            log.debug("获取当前登录用户失败", e);
        }
        return null;
    }

    private HttpServletRequest getHttpServletRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            return attributes != null ? attributes.getRequest() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private Method getMethod(ProceedingJoinPoint point) {
        try {
            String methodName = point.getSignature().getName();
            Class<?>[] parameterTypes = ((org.aspectj.lang.reflect.MethodSignature) point.getSignature()).getParameterTypes();
            return point.getTarget().getClass().getMethod(methodName, parameterTypes);
        } catch (Exception e) {
            return null;
        }
    }

    private String getRequestParams(HttpServletRequest request) {
        try {
            StringBuilder params = new StringBuilder();
            // GET parameters
            String queryString = request.getQueryString();
            if (queryString != null && !queryString.isEmpty()) {
                params.append("GET:").append(queryString);
            }
            // POST/PUT parameters from body
            Object body = RequestContextHolder.getRequestAttributes() != null ?
                    request.getAttribute("body") : null;
            if (body != null) {
                if (params.length() > 0) params.append("&");
                params.append("BODY:").append(body.toString());
            }
            return params.length() > 0 ? params.toString() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
