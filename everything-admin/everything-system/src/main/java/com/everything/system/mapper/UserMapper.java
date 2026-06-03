package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 带部门关联的分页查询（支持数据权限）
     *
     * @param page 分页参数
     * @param ew 查询条件
     * @return 分页结果
     */
    Page<User> selectPageWithDept(@Param("page") Page<User> page,
                                  @Param("ew") LambdaQueryWrapper<User> ew);
}
