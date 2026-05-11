package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.SysFile;
import com.everything.system.mapper.SysConfigMapper;
import com.everything.system.mapper.SysFileMapper;
import com.everything.system.service.ConfigService;
import com.everything.system.service.FileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 文件服务实现 - RustFS S3 存储
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final SysConfigMapper sysConfigMapper;
    private final S3Client s3Client;
    private final ConfigService configService;
    private final SysFileMapper sysFileMapper;

    private static final int DEFAULT_MAX_SIZE = 10; // MB
    private static final String DEFAULT_ALLOW_TYPES = "jpg,jpeg,png,gif,pdf";

    @Override
    public Map<String, String> upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("上传文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        if (!isAllowedType(originalFilename)) {
            throw new ServiceException("不允许的文件类型：" + getExtension(originalFilename));
        }

        if (!isAllowedSize(file)) {
            throw new ServiceException("文件大小超出限制，最大" + getMaxSize() + "MB");
        }

        String extension = getExtension(originalFilename);
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + extension;

        try {
            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(configService.getRustFsBucket())
                    .key(filename)
                    .contentType(file.getContentType())
                    .build();

            s3Client.putObject(putRequest, RequestBody.fromBytes(file.getBytes()));

            String url = configService.getRustFsEndpoint() + "/" + configService.getRustFsBucket() + "/" + filename;

            // 保存文件记录到数据库
            SysFile sysFile = new SysFile();
            sysFile.setFileName(filename);
            sysFile.setOriginalName(originalFilename);
            sysFile.setFilePath(url);
            sysFile.setFileSize(file.getSize());
            sysFile.setFileType(extension);
            sysFile.setMimeType(file.getContentType());
            sysFile.setStorageType("s3");
            sysFileMapper.insert(sysFile);

            Map<String, String> result = new HashMap<>();
            result.put("filename", filename);
            result.put("originalFilename", originalFilename);
            result.put("size", String.valueOf(file.getSize()));
            result.put("url", url);
            return result;
        } catch (IOException e) {
            log.error("文件上传到 RustFS 失败", e);
            throw new ServiceException("文件上传失败：" + e.getMessage());
        }
    }

    @Override
    public void delete(String filename) {
        if (filename == null || filename.isBlank()) {
            return;
        }
        try {
            DeleteObjectRequest deleteRequest = DeleteObjectRequest.builder()
                    .bucket(configService.getRustFsBucket())
                    .key(filename)
                    .build();
            s3Client.deleteObject(deleteRequest);
        } catch (Exception e) {
            log.error("文件删除失败: {}", filename, e);
            throw new ServiceException("文件删除失败");
        }
    }

    @Override
    public Page<SysFile> listFiles(int pageNum, int pageSize, String originalName, String fileType) {
        Page<SysFile> page = new Page<>(pageNum, pageSize);
        QueryWrapper<SysFile> wrapper = new QueryWrapper<>();
        if (originalName != null && !originalName.isBlank()) {
            wrapper.like("original_name", originalName);
        }
        if (fileType != null && !fileType.isBlank()) {
            wrapper.eq("file_type", fileType);
        }
        wrapper.orderByDesc("create_time");
        return sysFileMapper.selectPage(page, wrapper);
    }

    @Override
    public SysFile getFileById(Long fileId) {
        return sysFileMapper.selectById(fileId);
    }

    @Override
    public void deleteFileById(Long fileId) {
        SysFile sysFile = sysFileMapper.selectById(fileId);
        if (sysFile == null) {
            throw new ServiceException("文件不存在");
        }
        // 删除S3文件
        delete(sysFile.getFileName());
        // 逻辑删除数据库记录
        sysFileMapper.deleteById(fileId);
    }

    @Override
    public String getAllowTypes() {
        String value = sysConfigMapper.selectByKey("sys.upload.allowTypes");
        return value != null && !value.isEmpty() ? value : DEFAULT_ALLOW_TYPES;
    }

    @Override
    public int getMaxSize() {
        String value = sysConfigMapper.selectByKey("sys.upload.maxSize");
        if (value == null || value.isEmpty()) {
            return DEFAULT_MAX_SIZE;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return DEFAULT_MAX_SIZE;
        }
    }

    @Override
    public boolean isAllowedType(String filename) {
        String extension = getExtension(filename);
        if (extension == null) {
            return false;
        }
        String allowTypes = getAllowTypes();
        return allowTypes.toLowerCase().contains(extension.toLowerCase());
    }

    @Override
    public boolean isAllowedSize(MultipartFile file) {
        if (file == null) {
            return false;
        }
        long maxSizeBytes = (long) getMaxSize() * 1024 * 1024;
        return file.getSize() <= maxSizeBytes;
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return null;
        }
        return filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
    }
}
