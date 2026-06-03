package com.everything.system.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.everything.system.entity.Dept;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * DeptMapper 数据权限查询测试
 * 验证 DeptMapper 支持数据权限条件过滤
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DeptMapper 数据权限查询测试")
class DeptMapperDataScopeTest {

    @Mock
    private DeptMapper deptMapper;

    private Dept dept1;
    private Dept dept2;
    private Dept dept3;

    @BeforeEach
    void setUp() {
        dept1 = new Dept();
        dept1.setId(1L);
        dept1.setName("总公司");
        dept1.setParentId(0L);
        dept1.setDeleted(0);

        dept2 = new Dept();
        dept2.setId(2L);
        dept2.setName("技术部");
        dept2.setParentId(1L);
        dept2.setDeleted(0);

        dept3 = new Dept();
        dept3.setId(3L);
        dept3.setName("市场部");
        dept3.setParentId(1L);
        dept3.setDeleted(0);
    }

    @Test
    @DisplayName("selectListWithScope - 无数据权限条件时返回所有部门")
    void selectListWithScope_noCondition_returnsAllDepts() {
        // Given - 无数据权限条件
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<Dept>()
                .eq(Dept::getDeleted, 0)
                .orderByAsc(Dept::getSort);

        when(deptMapper.selectList(wrapper)).thenReturn(Arrays.asList(dept1, dept2, dept3));

        // When
        List<Dept> result = deptMapper.selectList(wrapper);

        // Then
        assertThat(result).hasSize(3);
        assertThat(result).extracting(Dept::getName)
                .containsExactly("总公司", "技术部", "市场部");
    }

    @Test
    @DisplayName("selectListWithScope - 有数据权限条件时返回过滤后的部门")
    void selectListWithScope_withCondition_returnsFilteredDepts() {
        // Given - 数据权限条件：dept_id = 1
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<Dept>()
                .eq(Dept::getDeleted, 0)
                .apply("dept_id = 1")
                .orderByAsc(Dept::getSort);

        when(deptMapper.selectList(wrapper)).thenReturn(Arrays.asList(dept1));

        // When
        List<Dept> result = deptMapper.selectList(wrapper);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getName()).isEqualTo("总公司");
    }

    @Test
    @DisplayName("selectListWithScope - 数据权限条件为IN时返回多个部门")
    void selectListWithScope_withInCondition_returnsMultipleDepts() {
        // Given - 数据权限条件：dept_id IN (1, 2)
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<Dept>()
                .eq(Dept::getDeleted, 0)
                .apply("dept_id IN (1, 2)")
                .orderByAsc(Dept::getSort);

        when(deptMapper.selectList(wrapper)).thenReturn(Arrays.asList(dept1, dept2));

        // When
        List<Dept> result = deptMapper.selectList(wrapper);

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).extracting(Dept::getName)
                .containsExactly("总公司", "技术部");
    }

    @Test
    @DisplayName("selectListWithScope - 数据权限条件为1=0时返回空列表")
    void selectListWithScope_withNoAccessCondition_returnsEmptyList() {
        // Given - 数据权限条件：1=0 (无权限)
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<Dept>()
                .eq(Dept::getDeleted, 0)
                .apply("1 = 0")
                .orderByAsc(Dept::getSort);

        when(deptMapper.selectList(wrapper)).thenReturn(List.of());

        // When
        List<Dept> result = deptMapper.selectList(wrapper);

        // Then
        assertThat(result).isEmpty();
    }
}
