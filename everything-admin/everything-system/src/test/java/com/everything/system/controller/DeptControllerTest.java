package com.everything.system.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.Dept;
import com.everything.system.service.DeptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("DeptController 部门管理控制器")
class DeptControllerTest {

    private MockMvc mockMvc;
    private DeptService deptService;

    @BeforeEach
    void setUp() {
        deptService = mock(DeptService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new DeptController(deptService)).build();
    }

    @Test
    @DisplayName("GET /system/dept/tree 返回部门树")
    void tree_success() throws Exception {
        Dept dept = new Dept();
        dept.setId(1L);
        dept.setName("总公司");
        when(deptService.treeList()).thenReturn(List.of(dept));

        mockMvc.perform(get("/system/dept/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data[0].name").value("总公司"));
    }

    @Test
    @DisplayName("GET /system/dept/page 分页查询返回部门列表")
    void page_success() throws Exception {
        Page<Dept> page = new Page<>(1, 10);
        when(deptService.pageList(anyMap(), eq(1), eq(10))).thenReturn(page);

        mockMvc.perform(get("/system/dept/page")
                        .param("pageNum", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").exists());
    }

    @Test
    @DisplayName("GET /system/dept/{id} 根据ID查询部门")
    void getById_success() throws Exception {
        Dept dept = new Dept();
        dept.setId(1L);
        dept.setName("研发部");
        when(deptService.getById(1L)).thenReturn(dept);

        mockMvc.perform(get("/system/dept/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("研发部"));
    }

    @Test
    @DisplayName("POST /system/dept 新增部门成功")
    void add_success() throws Exception {
        doNothing().when(deptService).add(any());

        mockMvc.perform(post("/system/dept")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"新部门\",\"parentId\":0}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("PUT /system/dept/{id} 更新部门成功")
    void update_success() throws Exception {
        doNothing().when(deptService).update(any());

        mockMvc.perform(put("/system/dept/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"更新部门\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("DELETE /system/dept/{id} 删除部门成功")
    void delete_success() throws Exception {
        doNothing().when(deptService).delete(1L);

        mockMvc.perform(delete("/system/dept/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
