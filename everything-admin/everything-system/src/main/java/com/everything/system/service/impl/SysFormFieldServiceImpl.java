package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.everything.system.entity.SysFormData;
import com.everything.system.entity.SysFormField;
import com.everything.system.mapper.SysFormDataMapper;
import com.everything.system.mapper.SysFormFieldMapper;
import com.everything.system.service.SysFormFieldService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysFormFieldServiceImpl extends ServiceImpl<SysFormFieldMapper, SysFormField> implements SysFormFieldService {

    private final SysFormDataMapper sysFormDataMapper;

    @Override
    public List<SysFormField> listByFormId(Long formId) {
        return baseMapper.selectByFormId(formId);
    }

    @Override
    public long countDataByFormId(Long formId) {
        LambdaQueryWrapper<SysFormData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysFormData::getFormId, formId);
        return sysFormDataMapper.selectCount(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatch(Collection<SysFormField> entityList) {
        log.info("Batch saving {} fields", entityList.size());
        Long formId = entityList.stream()
            .map(SysFormField::getFormId)
            .filter(id -> id != null)
            .findFirst()
            .orElse(null);
        if (formId != null) {
            baseMapper.deleteByFormId(formId);
        }
        entityList.forEach(field -> {
            field.setId(null);
            if (field.getOptions() != null && field.getOptions().isBlank()) {
                field.setOptions(null);
            }
        });
        return super.saveBatch(entityList);
    }
}
