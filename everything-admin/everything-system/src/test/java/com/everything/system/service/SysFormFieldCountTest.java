package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.system.entity.SysFormData;
import com.everything.system.mapper.SysFormDataMapper;
import com.everything.system.mapper.SysFormFieldMapper;
import com.everything.system.service.impl.SysFormFieldServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("SysFormFieldService countDataByFormId")
class SysFormFieldCountTest {

    private SysFormFieldServiceImpl fieldService;
    private SysFormFieldMapper fieldMapper;
    private SysFormDataMapper formDataMapper;

    @BeforeEach
    void setUp() {
        fieldMapper = mock(SysFormFieldMapper.class);
        formDataMapper = mock(SysFormDataMapper.class);
        fieldService = new SysFormFieldServiceImpl(formDataMapper);
        // 注入 baseMapper
        try {
            var mapperField = com.baomidou.mybatisplus.extension.service.impl.ServiceImpl.class.getDeclaredField("baseMapper");
            mapperField.setAccessible(true);
            mapperField.set(fieldService, fieldMapper);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("统计表单数据条数：有数据时返回正确数量")
    void countDataByFormId_withData_returnsCount() {
        when(formDataMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(42L);

        long count = fieldService.countDataByFormId(1L);

        assertThat(count).isEqualTo(42L);
        verify(formDataMapper).selectCount(any(LambdaQueryWrapper.class));
    }

    @Test
    @DisplayName("统计表单数据条数：无数据时返回 0")
    void countDataByFormId_noData_returnsZero() {
        when(formDataMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        long count = fieldService.countDataByFormId(99L);

        assertThat(count).isZero();
    }
}
