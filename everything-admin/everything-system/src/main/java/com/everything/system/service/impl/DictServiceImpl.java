package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.Dict;
import com.everything.system.entity.DictItem;
import com.everything.system.mapper.DictMapper;
import com.everything.system.mapper.DictItemMapper;
import com.everything.system.service.DictService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 数据字典服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DictServiceImpl implements DictService {

    private final DictMapper dictMapper;
    private final DictItemMapper dictItemMapper;

    @Override
    public List<Dict> list() {
        return dictMapper.selectList(new LambdaQueryWrapper<Dict>()
                .orderByAsc(Dict::getSort));
    }

    @Override
    public Dict getById(Long id) {
        Dict dict = dictMapper.selectById(id);
        if (dict != null) {
            dict.setItems(dictMapper.selectItemsByDictId(id));
        }
        return dict;
    }

    @Override
    public List<Dict> getByType(String type) {
        return dictMapper.selectList(new LambdaQueryWrapper<Dict>()
                .eq(Dict::getType, type)
                .orderByAsc(Dict::getSort));
    }

    @Override
    public List<DictItem> getItemsByCode(String code) {
        return dictMapper.selectItemsByCode(code);
    }

    @Override
    @Transactional
    public void create(Dict dict) {
        // 检查字典编码是否已存在
        Long count = dictMapper.selectCount(new LambdaQueryWrapper<Dict>()
                .eq(Dict::getCode, dict.getCode()));
        if (count != null && count > 0) {
            throw new ServiceException("字典编码已存在");
        }
        dictMapper.insert(dict);
    }

    @Override
    @Transactional
    public void update(Dict dict) {
        // 检查字典编码是否已被其他字典使用
        LambdaQueryWrapper<Dict> wrapper = new LambdaQueryWrapper<Dict>()
                .eq(Dict::getCode, dict.getCode());
        if (dict.getId() != null) {
            wrapper.ne(Dict::getId, dict.getId());
        }
        Long count = dictMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new ServiceException("字典编码已被其他字典使用");
        }
        dictMapper.updateById(dict);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // 先删除关联的字典项
        dictItemMapper.delete(new LambdaQueryWrapper<DictItem>().eq(DictItem::getDictId, id));
        // 再删除字典
        dictMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void createItem(DictItem item) {
        dictItemMapper.insert(item);
    }

    @Override
    @Transactional
    public void updateItem(DictItem item) {
        dictItemMapper.updateById(item);
    }

    @Override
    @Transactional
    public void deleteItem(Long id) {
        dictItemMapper.deleteById(id);
    }
}
