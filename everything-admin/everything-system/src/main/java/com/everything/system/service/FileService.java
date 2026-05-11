package com.everything.system.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.SysFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 文件服务接口
 */
public interface FileService {

    /**
     * 上传文件
     * @param file 文件
     * @return 文件信息（url, filename, size）
     */
    Map<String, String> upload(MultipartFile file);

    /**
     * 删除文件（旧接口，按文件名）
     * @param filename 文件名
     */
    void delete(String filename);

    /**
     * 分页查询文件列表
     */
    Page<SysFile> listFiles(int pageNum, int pageSize, String originalName, String fileType);

    /**
     * 根据ID获取文件详情
     */
    SysFile getFileById(Long fileId);

    /**
     * 根据ID删除文件（逻辑删除+S3删除）
     */
    void deleteFileById(Long fileId);

    /**
     * 获取允许的文件类型
     */
    String getAllowTypes();

    /**
     * 获取允许的文件大小（MB）
     */
    int getMaxSize();

    /**
     * 检查文件类型是否允许
     */
    boolean isAllowedType(String filename);

    /**
     * 检查文件大小是否允许
     */
    boolean isAllowedSize(MultipartFile file);
}
