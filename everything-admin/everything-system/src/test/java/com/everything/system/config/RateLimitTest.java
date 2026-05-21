package com.everything.system.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("频率限制测试")
class RateLimitTest {

    @Nested
    @DisplayName("RateLimitFilter 直接测试")
    class RateLimitFilterUnit {

        @Test
        @DisplayName("超过限制后返回 429")
        void shouldReturn429WhenExceedLimit() throws Exception {
            RateLimitFilter filter = new RateLimitFilter(2, 60);
            String clientIp = "192.168.1.100";

            for (int i = 0; i < 2; i++) {
                MockHttpServletRequest req = new MockHttpServletRequest();
                req.setRemoteAddr(clientIp);
                req.setServletPath("/auth/login");
                req.setMethod("POST");
                MockHttpServletResponse res = new MockHttpServletResponse();
                FilterChain chain = (request, response) -> ((HttpServletResponse) response).setStatus(200);

                filter.doFilterInternal(req, res, chain);
                assertEquals(200, res.getStatus(), "Request " + (i + 1) + " should pass");
            }

            MockHttpServletRequest req = new MockHttpServletRequest();
            req.setRemoteAddr(clientIp);
            req.setServletPath("/auth/login");
            req.setMethod("POST");
            MockHttpServletResponse res = new MockHttpServletResponse();
            FilterChain chain = (request, response) -> ((HttpServletResponse) response).setStatus(200);

            filter.doFilterInternal(req, res, chain);
            assertEquals(429, res.getStatus());
        }

        @Test
        @DisplayName("不同 IP 地址独立计数")
        void shouldCountByIpIndependently() throws Exception {
            RateLimitFilter filter = new RateLimitFilter(1, 60);

            MockHttpServletRequest reqA = new MockHttpServletRequest();
            reqA.setRemoteAddr("10.0.0.1");
            reqA.setServletPath("/auth/login");
            reqA.setMethod("POST");
            MockHttpServletResponse resA = new MockHttpServletResponse();
            FilterChain passChain = (r, res) -> ((HttpServletResponse) res).setStatus(200);

            filter.doFilterInternal(reqA, resA, passChain);
            assertEquals(200, resA.getStatus());

            MockHttpServletRequest reqB = new MockHttpServletRequest();
            reqB.setRemoteAddr("10.0.0.2");
            reqB.setServletPath("/auth/login");
            reqB.setMethod("POST");
            MockHttpServletResponse resB = new MockHttpServletResponse();

            filter.doFilterInternal(reqB, resB, passChain);
            assertEquals(200, resB.getStatus());
        }

        @Test
        @DisplayName("窗口过期后应重置计数")
        void shouldResetAfterWindowExpires() throws Exception {
            RateLimitFilter filter = new RateLimitFilter(1, 1);

            MockHttpServletRequest req = new MockHttpServletRequest();
            req.setRemoteAddr("172.16.0.1");
            req.setServletPath("/auth/login");
            req.setMethod("POST");
            FilterChain passChain = (r, res) -> ((HttpServletResponse) res).setStatus(200);

            MockHttpServletResponse res1 = new MockHttpServletResponse();
            filter.doFilterInternal(req, res1, passChain);
            assertEquals(200, res1.getStatus());

            Thread.sleep(1100);

            MockHttpServletResponse res2 = new MockHttpServletResponse();
            filter.doFilterInternal(req, res2, passChain);
            assertEquals(200, res2.getStatus());
        }
    }

    @Nested
    @DisplayName("扩展频率限制 - 覆盖所有写操作端点")
    class ExtendedRateLimiting {

        @Test
        @DisplayName("POST /system/user 创建用户应受频率限制")
        void shouldRateLimitPostUser() throws Exception {
            RateLimitFilter filter = new RateLimitFilter(2, 60);
            String ip = "10.0.0.1";

            for (int i = 0; i < 2; i++) {
                MockHttpServletRequest req = createRequest(ip, "/system/user", "POST");
                MockHttpServletResponse res = new MockHttpServletResponse();
                filter.doFilterInternal(req, res, passChain());
                assertEquals(200, res.getStatus());
            }

            MockHttpServletRequest req = createRequest(ip, "/system/user", "POST");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilterInternal(req, res, passChain());
            assertEquals(429, res.getStatus());
        }

        @Test
        @DisplayName("PUT /system/user/{id}/password 修改密码应受频率限制")
        void shouldRateLimitPutPassword() throws Exception {
            RateLimitFilter filter = new RateLimitFilter(2, 60);
            String ip = "10.0.0.2";

            for (int i = 0; i < 2; i++) {
                MockHttpServletRequest req = createRequest(ip, "/system/user/1/password", "PUT");
                MockHttpServletResponse res = new MockHttpServletResponse();
                filter.doFilterInternal(req, res, passChain());
                assertEquals(200, res.getStatus());
            }

            MockHttpServletRequest req = createRequest(ip, "/system/user/1/password", "PUT");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilterInternal(req, res, passChain());
            assertEquals(429, res.getStatus());
        }

        @Test
        @DisplayName("DELETE /system/user/1 删除用户应受频率限制")
        void shouldRateLimitDeleteUser() throws Exception {
            RateLimitFilter filter = new RateLimitFilter(2, 60);
            String ip = "10.0.0.3";

            for (int i = 0; i < 2; i++) {
                MockHttpServletRequest req = createRequest(ip, "/system/user/1", "DELETE");
                MockHttpServletResponse res = new MockHttpServletResponse();
                filter.doFilterInternal(req, res, passChain());
                assertEquals(200, res.getStatus());
            }

            MockHttpServletRequest req = createRequest(ip, "/system/user/1", "DELETE");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilterInternal(req, res, passChain());
            assertEquals(429, res.getStatus());
        }

        @Test
        @DisplayName("GET 请求不受频率限制")
        void shouldNotRateLimitGetRequests() throws Exception {
            RateLimitFilter filter = new RateLimitFilter(1, 60);
            String ip = "10.0.0.4";

            for (int i = 0; i < 10; i++) {
                MockHttpServletRequest req = createRequest(ip, "/system/user/list", "GET");
                MockHttpServletResponse res = new MockHttpServletResponse();
                filter.doFilterInternal(req, res, passChain());
                assertEquals(200, res.getStatus(), "GET request " + i + " should not be limited");
            }
        }

        @Test
        @DisplayName("OPTIONS 预检请求不受频率限制")
        void shouldNotRateLimitOptionsRequests() throws Exception {
            RateLimitFilter filter = new RateLimitFilter(1, 60);
            String ip = "10.0.0.5";

            for (int i = 0; i < 5; i++) {
                MockHttpServletRequest req = createRequest(ip, "/system/user", "OPTIONS");
                MockHttpServletResponse res = new MockHttpServletResponse();
                filter.doFilterInternal(req, res, passChain());
                assertEquals(200, res.getStatus());
            }
        }

        @Test
        @DisplayName("POST /auth/login 应受频率限制")
        void shouldRateLimitLoginEndpoint() throws Exception {
            RateLimitFilter filter = new RateLimitFilter(1, 60);
            String ip = "10.0.0.6";

            MockHttpServletRequest req = createRequest(ip, "/auth/login", "POST");
            MockHttpServletResponse res = new MockHttpServletResponse();
            filter.doFilterInternal(req, res, passChain());
            assertEquals(200, res.getStatus());

            req = createRequest(ip, "/auth/login", "POST");
            res = new MockHttpServletResponse();
            filter.doFilterInternal(req, res, passChain());
            assertEquals(429, res.getStatus());
        }

        @Test
        @DisplayName("不同路径的写操作共享同一 IP 限制桶")
        void shouldShareLimitAcrossDifferentPaths() throws Exception {
            RateLimitFilter filter = new RateLimitFilter(3, 60);
            String ip = "10.0.0.7";

            MockHttpServletRequest req = createRequest(ip, "/system/user", "POST");
            filter.doFilterInternal(req, new MockHttpServletResponse(), passChain());

            req = createRequest(ip, "/system/role", "POST");
            filter.doFilterInternal(req, new MockHttpServletResponse(), passChain());

            req = createRequest(ip, "/system/dept/1", "DELETE");
            MockHttpServletResponse res3 = new MockHttpServletResponse();
            filter.doFilterInternal(req, res3, passChain());
            assertEquals(200, res3.getStatus());

            req = createRequest(ip, "/system/menu", "POST");
            MockHttpServletResponse res4 = new MockHttpServletResponse();
            filter.doFilterInternal(req, res4, passChain());
            assertEquals(429, res4.getStatus());
        }

        private MockHttpServletRequest createRequest(String ip, String path, String method) {
            MockHttpServletRequest req = new MockHttpServletRequest();
            req.setRemoteAddr(ip);
            req.setServletPath(path);
            req.setMethod(method);
            return req;
        }

        private FilterChain passChain() {
            return (request, response) -> ((HttpServletResponse) response).setStatus(200);
        }
    }
}
