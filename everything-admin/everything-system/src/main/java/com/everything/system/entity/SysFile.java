package com.everything.system.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 文件管理实体
 */
@Data
@TableName("sys_file")
public class SysFile implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long fileId;

    /** 存储文件名 */
    private String fileName;

    /** 原始文件名 */
    private String originalName;

    /** 文件路径/URL */
    private String filePath;

    /** 文件大小(字节) */
    private Long fileSize;

    /** 文件扩展名 */
    private String fileType;

    /** MIME类型 */
    private String mimeType;

    /** 存储类型(local/s3) */
    private String storageType;

    /** 上传人 */
    private String createBy;

    /** 上传时间 */
    private Date createTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
