package com.everything.system.service;

import com.everything.system.entity.Dict;
import com.everything.system.entity.DictItem;

import java.util.List;

/**
 * 数据字典服务接口
 */
public interface DictService {

    /**
     * 获取所有字典
     */
    List<Dict> list();

    /**
     * 根据ID获取字典
     */
    Dict getById(Long id);

    /**
     * 根据类型获取字典
     */
    List<Dict> getByType(String type);

    /**
     * 根据编码获取字典项
     */
    List<DictItem> getItemsByCode(String code);

    /**
     * 创建字典
     */
    void create(Dict dict);

    /**
     * 更新字典
     */
    void update(Dict dict);

    /**
     * 删除字典
     */
    void delete(Long id);

    /**
     * 创建字典项
     */
    void createItem(DictItem item);

    /**
     * 更新字典项
     */
    void updateItem(DictItem item);

    /**
     * 删除字典项
     */
    void deleteItem(Long id);
}
