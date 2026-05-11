package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.everything.system.entity.SysFile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 文件管理Mapper
 */
@Mapper
public interface SysFileMapper extends BaseMapper<SysFile> {
}
