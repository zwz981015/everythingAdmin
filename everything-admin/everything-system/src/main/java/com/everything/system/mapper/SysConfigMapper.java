package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.everything.system.entity.SysConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 系统配置Mapper
 */
@Mapper
public interface SysConfigMapper extends BaseMapper<SysConfig> {

    /**
     * 根据配置键名查询配置值
     */
    @Select("SELECT config_value FROM sys_config WHERE config_key = #{configKey} AND deleted = 0 AND status = 1")
    String selectByKey(String configKey);
}
