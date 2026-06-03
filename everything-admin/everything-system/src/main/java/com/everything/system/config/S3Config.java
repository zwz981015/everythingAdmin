package com.everything.system.config;

import com.everything.system.service.ConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import java.net.URI;

/**
 * RustFS S3 兼容存储配置
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class S3Config {

    private final ConfigService configService;

    @Bean
    public S3Client s3Client() {
        String endpoint = configService.getRustFsEndpoint();
        String accessKey = configService.getRustFsAccessKey();
        String secretKey = configService.getRustFsSecretKey();
        String bucket = configService.getRustFsBucket();
        String region = configService.getRustFsRegion();

        if (accessKey == null || accessKey.isBlank() || secretKey == null || secretKey.isBlank()) {
            log.warn("S3 credentials not configured, S3Client will not be available");
            return null;
        }

        log.info("Initializing S3Client with endpoint: {}, bucket: {}", endpoint, bucket);

        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);

        return S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .forcePathStyle(true)
                .build();
    }
}
