package com.everything.system.service;

import com.everything.system.service.impl.FileServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * FileService 单元测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FileService 文件服务测试")
class FileServiceTest {

    @Mock
    private com.everything.system.mapper.SysConfigMapper sysConfigMapper;

    @Mock
    private S3Client s3Client;

    @Mock
    private com.everything.system.service.ConfigService configService;

    @Mock
    private com.everything.system.mapper.SysFileMapper sysFileMapper;

    @Mock
    private MultipartFile file;

    @Test
    @DisplayName("上传文件 - 获取允许的文件类型")
    void getAllowTypes_shouldReturnConfiguredValue() {
        // Given
        FileServiceImpl fileService = new FileServiceImpl(sysConfigMapper, s3Client, configService, sysFileMapper);
        when(sysConfigMapper.selectByKey("sys.upload.allowTypes")).thenReturn("jpg,jpeg,png,gif,pdf");

        // When
        String allowTypes = fileService.getAllowTypes();

        // Then
        assertThat(allowTypes).isEqualTo("jpg,jpeg,png,gif,pdf");
    }

    @Test
    @DisplayName("获取允许的文件大小")
    void getMaxSize_shouldReturnConfiguredValue() {
        // Given
        FileServiceImpl fileService = new FileServiceImpl(sysConfigMapper, s3Client, configService, sysFileMapper);
        when(sysConfigMapper.selectByKey("sys.upload.maxSize")).thenReturn("10");

        // When
        int maxSize = fileService.getMaxSize();

        // Then
        assertThat(maxSize).isEqualTo(10);
    }

    @Test
    @DisplayName("文件类型验证 - 允许的类型")
    void isAllowedType_withAllowedType_shouldReturnTrue() {
        // Given
        FileServiceImpl fileService = new FileServiceImpl(sysConfigMapper, s3Client, configService, sysFileMapper);
        when(sysConfigMapper.selectByKey("sys.upload.allowTypes")).thenReturn("jpg,jpeg,png,gif,pdf");

        // When
        boolean allowed = fileService.isAllowedType("test.jpg");

        // Then
        assertThat(allowed).isTrue();
    }

    @Test
    @DisplayName("文件类型验证 - 不允许的类型")
    void isAllowedType_withDisallowedType_shouldReturnFalse() {
        // Given
        FileServiceImpl fileService = new FileServiceImpl(sysConfigMapper, s3Client, configService, sysFileMapper);
        when(sysConfigMapper.selectByKey("sys.upload.allowTypes")).thenReturn("jpg,jpeg,png,gif,pdf");

        // When
        boolean allowed = fileService.isAllowedType("test.exe");

        // Then
        assertThat(allowed).isFalse();
    }

    @Test
    @DisplayName("文件大小验证 - 在限制内")
    void isAllowedSize_withinLimit_shouldReturnTrue() {
        // Given
        FileServiceImpl fileService = new FileServiceImpl(sysConfigMapper, s3Client, configService, sysFileMapper);
        when(sysConfigMapper.selectByKey("sys.upload.maxSize")).thenReturn("10");
        when(file.getSize()).thenReturn(5L * 1024 * 1024); // 5MB

        // When
        boolean allowed = fileService.isAllowedSize(file);

        // Then
        assertThat(allowed).isTrue();
    }

    @Test
    @DisplayName("文件大小验证 - 超出限制")
    void isAllowedSize_exceedLimit_shouldReturnFalse() {
        // Given
        FileServiceImpl fileService = new FileServiceImpl(sysConfigMapper, s3Client, configService, sysFileMapper);
        when(sysConfigMapper.selectByKey("sys.upload.maxSize")).thenReturn("10");
        when(file.getSize()).thenReturn(15L * 1024 * 1024); // 15MB

        // When
        boolean allowed = fileService.isAllowedSize(file);

        // Then
        assertThat(allowed).isFalse();
    }

    @Test
    @DisplayName("配置缺失时使用默认值")
    void getMaxSize_shouldReturnDefaultWhenNotConfigured() {
        // Given
        FileServiceImpl fileService = new FileServiceImpl(sysConfigMapper, s3Client, configService, sysFileMapper);
        when(sysConfigMapper.selectByKey("sys.upload.maxSize")).thenReturn(null);

        // When
        int maxSize = fileService.getMaxSize();

        // Then
        assertThat(maxSize).isEqualTo(10); // 默认10MB
    }
}
