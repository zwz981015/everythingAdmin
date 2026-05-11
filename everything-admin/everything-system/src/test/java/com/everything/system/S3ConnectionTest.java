package com.everything.system;

import com.everything.system.config.S3Config;
import com.everything.system.service.ConfigService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ListBucketsRequest;
import software.amazon.awssdk.services.s3.model.ListBucketsResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * S3 连接测试 - 集成测试
 * 需要实际的 RustFS 服务运行
 */
@ExtendWith(MockitoExtension.class)
public class S3ConnectionTest {

    @Mock
    private ConfigService configService;

    @Test
    @DisplayName("Test S3 connection and list buckets")
    void testS3Connection() {
        // Given
        when(configService.getRustFsEndpoint()).thenReturn("http://140.143.209.189:9001");
        when(configService.getRustFsAccessKey()).thenReturn("x5Om7fWQKFNVCBEOmaiQ");
        when(configService.getRustFsSecretKey()).thenReturn("Q5l8EIhTpkztglcSRam8lABjlE4eLiop8MxHJaLx");
        when(configService.getRustFsBucket()).thenReturn("everything");
        when(configService.getRustFsRegion()).thenReturn("us-east-1");

        S3Config s3Config = new S3Config(configService);
        S3Client s3Client = s3Config.s3Client();

        try {
            ListBucketsRequest request = ListBucketsRequest.builder().build();
            ListBucketsResponse response = s3Client.listBuckets(request);
            System.out.println("Buckets: " + response.buckets());
            assertNotNull(response.buckets());
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            fail("Should be able to connect to S3");
        }
    }
}
