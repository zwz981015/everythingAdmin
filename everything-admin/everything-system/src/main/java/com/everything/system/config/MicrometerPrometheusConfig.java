package com.everything.system.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.prometheusmetrics.PrometheusConfig;
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry;
import org.springframework.boot.actuate.autoconfigure.metrics.MeterRegistryCustomizer;
import org.springframework.boot.actuate.endpoint.annotation.Endpoint;
import org.springframework.boot.actuate.endpoint.annotation.ReadOperation;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(PrometheusMeterRegistry.class)
public class MicrometerPrometheusConfig {

    @Bean
    @ConditionalOnMissingBean
    public PrometheusMeterRegistry prometheusMeterRegistry() {
        return new PrometheusMeterRegistry(PrometheusConfig.DEFAULT);
    }

    @Bean
    public MeterRegistryCustomizer<MeterRegistry> metricsCommonTags() {
        return registry -> registry.config().commonTags("application", "everything-admin");
    }

    @Bean
    @ConditionalOnMissingBean(name = "prometheusScrapeEndpoint")
    public PrometheusScrapeEndpoint prometheusScrapeEndpoint(PrometheusMeterRegistry registry) {
        return new PrometheusScrapeEndpoint(registry);
    }

    @Endpoint(id = "prometheus")
    public static class PrometheusScrapeEndpoint {

        private final PrometheusMeterRegistry registry;

        public PrometheusScrapeEndpoint(PrometheusMeterRegistry registry) {
            this.registry = registry;
        }

        @ReadOperation(produces = "text/plain;charset=utf-8")
        public String scrape() {
            return registry.scrape();
        }
    }
}
