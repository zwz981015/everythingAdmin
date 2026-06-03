package com.everything.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.result.Result;
import com.everything.system.entity.SysFile;
import com.everything.system.service.FileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

/**
 * 文件控制器
 */
@Tag(name = "文件管理")
@RestController
@RequestMapping("/system/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    /**
     * 上传文件
     */
    @Operation(summary = "上传文件")
    @PostMapping("/upload")
    @PreAuthorize("hasAuthority('system:file:upload')")
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        Map<String, String> result = fileService.upload(file);
        return Result.success(result);
    }

    /**
     * 分页查询文件列表
     */
    @Operation(summary = "分页查询文件列表")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:file:list')")
    public Result<Page<SysFile>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String originalName,
            @RequestParam(required = false) String fileType) {
        Page<SysFile> page = fileService.listFiles(pageNum, pageSize, originalName, fileType);
        return Result.success(page);
    }

    /**
     * 获取文件详情
     */
    @Operation(summary = "获取文件详情")
    @GetMapping("/{fileId}")
    @PreAuthorize("hasAuthority('system:file:list')")
    public Result<SysFile> getInfo(@PathVariable Long fileId) {
        SysFile sysFile = fileService.getFileById(fileId);
        return Result.success(sysFile);
    }

    /**
     * 删除文件（按ID）
     */
    @Operation(summary = "删除文件")
    @DeleteMapping("/{fileId}")
    @PreAuthorize("hasAuthority('system:file:delete')")
    public Result<Void> deleteById(@PathVariable Long fileId) {
        fileService.deleteFileById(fileId);
        return Result.success();
    }

    /**
     * 流式输出本地存储的文件（用于预览/下载）
     */
    @Operation(summary = "流式获取本地文件")
    @GetMapping("/stream/{filename}")
    public void streamFile(@PathVariable String filename, HttpServletResponse response) throws IOException {
        Path filePath = Paths.get("./uploads").toAbsolutePath().normalize().resolve(filename);
        if (!Files.exists(filePath)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String mimeType = Files.probeContentType(filePath);
        response.setContentType(mimeType != null ? mimeType : "application/octet-stream");
        try (OutputStream out = response.getOutputStream()) {
            Files.copy(filePath, out);
        }
    }
}
