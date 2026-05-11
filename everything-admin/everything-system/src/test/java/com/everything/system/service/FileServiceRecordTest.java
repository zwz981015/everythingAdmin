package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.SysFile;
import com.everything.system.mapper.SysConfigMapper;
import com.everything.system.mapper.SysFileMapper;
import com.everything.system.service.impl.FileServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.s3.S3Client;

import java.util.Arrays;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * FileService 文件记录功能测试 (TDD RED)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("FileService 文件记录功能测试")
class FileServiceRecordTest {

    @Mock
    private SysConfigMapper sysConfigMapper;

    @Mock
    private S3Client s3Client;

    @Mock
    private ConfigService configService;

    @Mock
    private SysFileMapper sysFileMapper;

    @Mock
    private MultipartFile multipartFile;

    private FileServiceImpl fileService;

    @BeforeEach
    void setUp() {
        fileService = new FileServiceImpl(sysConfigMapper, s3Client, configService, sysFileMapper);
    }

    @Test
    @DisplayName("上传文件 - 应保存文件记录到数据库")
    void upload_shouldSaveRecordToDatabase() {
        // Given
        when(multipartFile.isEmpty()).thenReturn(false);
        when(multipartFile.getOriginalFilename()).thenReturn("test.jpg");
        when(multipartFile.getSize()).thenReturn(1024L);
        when(multipartFile.getContentType()).thenReturn("image/jpeg");
        try {
            when(multipartFile.getBytes()).thenReturn(new byte[]{1, 2, 3});
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        when(sysConfigMapper.selectByKey("sys.upload.allowTypes")).thenReturn("jpg,jpeg,png,gif,pdf");
        when(sysConfigMapper.selectByKey("sys.upload.maxSize")).thenReturn("10");
        when(configService.getRustFsBucket()).thenReturn("test-bucket");
        when(configService.getRustFsEndpoint()).thenReturn("http://localhost:9000");
        when(sysFileMapper.insert(any(SysFile.class))).thenReturn(1);

        // When
        Map<String, String> result = fileService.upload(multipartFile);

        // Then
        assertThat(result).containsKey("filename");
        assertThat(result).containsKey("url");
        assertThat(result).containsKey("originalFilename");
        verify(sysFileMapper, times(1)).insert(any(SysFile.class));
    }

    @Test
    @DisplayName("分页查询文件列表")
    void listFiles_shouldReturnPagedResults() {
        // Given
        Page<SysFile> page = new Page<>(1, 10);
        SysFile file1 = new SysFile();
        file1.setFileId(1L);
        file1.setOriginalName("test1.jpg");
        file1.setFileName("abc123.jpg");
        file1.setFileSize(1024L);
        file1.setFileType("jpg");
        page.setRecords(Arrays.asList(file1));
        page.setTotal(1);
        when(sysFileMapper.selectPage(any(Page.class), any(QueryWrapper.class))).thenReturn(page);

        // When
        Page<SysFile> result = fileService.listFiles(1, 10, null, null);

        // Then
        assertThat(result.getRecords()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
        verify(sysFileMapper, times(1)).selectPage(any(Page.class), any(QueryWrapper.class));
    }

    @Test
    @DisplayName("根据ID查询文件详情")
    void getFileById_shouldReturnFile() {
        // Given
        SysFile file = new SysFile();
        file.setFileId(1L);
        file.setOriginalName("test.jpg");
        file.setFileName("abc123.jpg");
        file.setFileSize(1024L);
        when(sysFileMapper.selectById(1L)).thenReturn(file);

        // When
        SysFile result = fileService.getFileById(1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getOriginalName()).isEqualTo("test.jpg");
    }

    @Test
    @DisplayName("删除文件 - 同时删除S3和数据库记录")
    void deleteFile_shouldDeleteFromS3AndDatabase() {
        // Given
        SysFile file = new SysFile();
        file.setFileId(1L);
        file.setFileName("abc123.jpg");
        file.setFilePath("http://localhost:9000/test-bucket/abc123.jpg");
        when(sysFileMapper.selectById(1L)).thenReturn(file);
        when(configService.getRustFsBucket()).thenReturn("test-bucket");
        when(sysFileMapper.deleteById(1L)).thenReturn(1);

        // When
        fileService.deleteFileById(1L);

        // Then
        verify(sysFileMapper, times(1)).deleteById(1L);
    }
}
