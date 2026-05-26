package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.SysFormData;
import com.everything.system.mapper.SysFormDataMapper;
import com.everything.system.service.SysFormDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class SysFormDataServiceImpl extends ServiceImpl<SysFormDataMapper, SysFormData> implements SysFormDataService {

    @Override
    public Page<SysFormData> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        Page<SysFormData> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysFormData> wrapper = new LambdaQueryWrapper<>();

        if (query != null) {
            Long formId = query.get("formId") != null ? Long.parseLong(query.get("formId").toString()) : null;
            if (formId != null) {
                wrapper.eq(SysFormData::getFormId, formId);
            }
        }

        wrapper.orderByDesc(SysFormData::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    @Transactional
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择要删除的数据");
        }
        this.removeByIds(ids);
    }
}
