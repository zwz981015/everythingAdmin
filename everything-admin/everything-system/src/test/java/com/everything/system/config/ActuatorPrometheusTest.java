package com.everything.system.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@DisplayName("Actuator Prometheus 指标暴露")
class ActuatorPrometheusTest {

    @Autowired
    private MockMvc mockMvc;

    @Nested
    @DisplayName("Prometheus 端点")
    class PrometheusEndpoint {

        @Test
        @DisplayName("GET /actuator/prometheus 返回 200 和 text/plain")
        void prometheus_returnsOkAndTextPlain() throws Exception {
            mockMvc.perform(get("/api/actuator/prometheus"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith("text/plain"));
        }

        @Test
        @DisplayName("响应包含 JVM 指标（jvm_memory）")
        void prometheus_containsJvmMetrics() throws Exception {
            mockMvc.perform(get("/api/actuator/prometheus"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("jvm_memory")));
        }

        @Test
        @DisplayName("响应包含 HTTP 指标（http_server_requests）")
        void prometheus_containsHttpMetrics() throws Exception {
            mockMvc.perform(get("/api/actuator/prometheus"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("http_server_requests")));
        }

        @Test
        @DisplayName("响应包含进程运行时长指标（process_uptime）")
        void prometheus_containsProcessUptime() throws Exception {
            mockMvc.perform(get("/api/actuator/prometheus"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("process_uptime")));
        }
    }

    @Nested
    @DisplayName("Health 端点")
    class HealthEndpoint {

        @Test
        @DisplayName("GET /actuator/health 返回 200")
        void health_returnsOk() throws Exception {
            mockMvc.perform(get("/api/actuator/health"))
                    .andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Metrics 端点")
    class MetricsEndpoint {

        @Test
        @DisplayName("GET /actuator/metrics 返回 200")
        void metrics_returnsOk() throws Exception {
            mockMvc.perform(get("/api/actuator/metrics"))
                    .andExpect(status().isOk());
        }
    }
}
