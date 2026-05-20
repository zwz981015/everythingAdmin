package com.everything.system.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("登录频率限制测试")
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
                MockHttpServletResponse res = new MockHttpServletResponse();
                FilterChain chain = (request, response) -> ((HttpServletResponse) response).setStatus(200);

                filter.doFilterInternal(req, res, chain);
                assertEquals(200, res.getStatus(), "Request " + (i + 1) + " should pass");
            }

            MockHttpServletRequest req = new MockHttpServletRequest();
            req.setRemoteAddr(clientIp);
            req.setServletPath("/auth/login");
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
            MockHttpServletResponse resA = new MockHttpServletResponse();
            FilterChain passChain = (r, res) -> ((HttpServletResponse) res).setStatus(200);

            filter.doFilterInternal(reqA, resA, passChain);
            assertEquals(200, resA.getStatus());

            MockHttpServletRequest reqB = new MockHttpServletRequest();
            reqB.setRemoteAddr("10.0.0.2");
            reqB.setServletPath("/auth/login");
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
}
