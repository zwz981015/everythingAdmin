package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.everything.system.entity.LogOperation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志 Mapper
 */
@Mapper
public interface LogOperationMapper extends BaseMapper<LogOperation> {
}
