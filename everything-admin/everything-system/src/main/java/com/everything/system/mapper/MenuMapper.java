package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.everything.system.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;
import java.util.Set;

/**
 * 菜单Mapper
 */
@Mapper
public interface MenuMapper extends BaseMapper<Menu> {

    /**
     * 根据角色ID集合查询菜单
     */
    List<Menu> selectMenusByRoleIds(@Param("roleIds") Set<Long> roleIds);

    /**
     * 根据code查询菜单（忽略软删除状态，用于唯一键冲突检查）
     */
    @Select("SELECT id, deleted FROM sys_menu WHERE code = #{code} LIMIT 1")
    Menu selectByCodeIgnoreDeleted(@Param("code") String code);

    /**
     * 恢复软删除的菜单记录
     */
    @Update("UPDATE sys_menu SET deleted = 0, parent_id = #{parentId}, name = #{name}, " +
            "type = #{type}, path = #{path}, component = #{component}, icon = #{icon}, " +
            "form_key = #{formKey}, menu_mode = #{menuMode}, sort = #{sort}, visible = #{visible}, status = #{status} " +
            "WHERE id = #{id}")
    int restoreMenu(@Param("id") Long id, @Param("parentId") Long parentId,
                     @Param("name") String name, @Param("type") String type,
                     @Param("path") String path, @Param("component") String component,
                     @Param("icon") String icon, @Param("formKey") String formKey,
                     @Param("menuMode") String menuMode,
                     @Param("sort") Integer sort, @Param("visible") Integer visible,
                     @Param("status") Integer status);
}
