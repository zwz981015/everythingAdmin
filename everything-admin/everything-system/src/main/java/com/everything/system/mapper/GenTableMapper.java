package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.everything.system.entity.GenTable;
import com.everything.system.entity.GenTableColumn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 代码生成业务表Mapper
 */
@Mapper
public interface GenTableMapper extends BaseMapper<GenTable> {

    /**
     * 查询数据库表列表（排除已导入的）
     */
    @Select("<script>" +
            "SELECT table_name AS tableName, table_comment AS tableComment, " +
            "create_time AS createTime, update_time AS updateTime " +
            "FROM information_schema.TABLES " +
            "WHERE table_schema = (SELECT DATABASE()) " +
            "<if test='params.tableName != null and params.tableName != \"\"'>" +
            "AND table_name LIKE CONCAT('%', #{params.tableName}, '%') " +
            "</if>" +
            "<if test='params.tableComment != null and params.tableComment != \"\"'>" +
            "AND table_comment LIKE CONCAT('%', #{params.tableComment}, '%') " +
            "</if>" +
            "AND table_name NOT IN (SELECT table_name FROM gen_table) " +
            "ORDER BY create_time DESC" +
            "</script>")
    List<GenTable> selectDbTableList(@Param("params") Map<String, Object> params);

    /**
     * 查询数据库表列信息
     */
    @Select("SELECT column_name AS columnName, column_comment AS columnComment, " +
            "column_type AS columnType, column_key AS columnKey, extra AS extra " +
            "FROM information_schema.COLUMNS " +
            "WHERE table_schema = (SELECT DATABASE()) AND table_name = #{tableName} " +
            "ORDER BY ordinal_position")
    List<GenTableColumn> selectDbColumns(@Param("tableName") String tableName);
}
