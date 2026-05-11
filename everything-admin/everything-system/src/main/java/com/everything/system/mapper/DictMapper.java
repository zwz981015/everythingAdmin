package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.everything.system.entity.Dict;
import com.everything.system.entity.DictItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 字典 Mapper
 */
@Mapper
public interface DictMapper extends BaseMapper<Dict> {

    @Select("SELECT * FROM sys_dict_item WHERE dict_id = #{dictId} AND deleted = 0 ORDER BY sort")
    List<DictItem> selectItemsByDictId(Long dictId);

    @Select("SELECT di.* FROM sys_dict_item di " +
            "INNER JOIN sys_dict d ON di.dict_id = d.id " +
            "WHERE d.code = #{code} AND di.deleted = 0 AND d.deleted = 0 " +
            "ORDER BY di.sort")
    List<DictItem> selectItemsByCode(String code);
}
