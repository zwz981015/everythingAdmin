package com.everything.system.service;

import com.everything.system.entity.Dict;
import com.everything.system.entity.DictItem;
import com.everything.system.mapper.DictMapper;
import com.everything.system.service.impl.DictServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DictServiceTest {

    @Mock
    private DictMapper dictMapper;

    @InjectMocks
    private DictServiceImpl dictService;

    @Test
    void list_shouldReturnAllDicts() {
        Dict dict = new Dict();
        dict.setId(1L);
        dict.setName("性别");
        dict.setCode("sys_gender");
        dict.setType("C");
        dict.setSort(1);
        dict.setStatus(1);

        when(dictMapper.selectList(any())).thenReturn(List.of(dict));

        var result = dictService.list();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("性别", result.get(0).getName());
    }

    @Test
    void getByType_shouldReturnDictsOfType() {
        Dict dict = new Dict();
        dict.setId(1L);
        dict.setName("性别");
        dict.setCode("sys_gender");
        dict.setType("C");

        when(dictMapper.selectList(any())).thenReturn(List.of(dict));

        var result = dictService.getByType("C");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("sys_gender", result.get(0).getCode());
    }

    @Test
    void getItemsByCode_shouldReturnDictItems() {
        when(dictMapper.selectItemsByCode("sys_gender")).thenReturn(List.of(
            createDictItem(1L, "男", "0", 1),
            createDictItem(2L, "女", "1", 2)
        ));

        var result = dictService.getItemsByCode("sys_gender");

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    private DictItem createDictItem(Long id, String label, String value, Integer sort) {
        DictItem item = new DictItem();
        item.setId(id);
        item.setLabel(label);
        item.setValue(value);
        item.setSort(sort);
        return item;
    }
}
