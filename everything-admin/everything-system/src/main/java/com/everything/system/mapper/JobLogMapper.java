package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.everything.system.entity.JobLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 定时任务日志Mapper
 */
@Mapper
public interface JobLogMapper extends BaseMapper<JobLog> {
}
