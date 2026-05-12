package com.everything.system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import oshi.SystemInfo;

@Configuration
public class MonitorConfig {

    @Bean
    public SystemInfo systemInfo() {
        return new SystemInfo();
    }
}
