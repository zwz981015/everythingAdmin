package com.everything.system.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.annotation.DataScope;
import com.everything.common.exception.ServiceException;
import com.everything.common.result.ExcelResultVO;
import com.everything.system.aspect.DataScopeAspect;
import com.everything.system.entity.Dept;
import com.everything.system.mapper.DeptMapper;
import com.everything.system.model.excel.DeptExcelModel;
import com.everything.system.service.DeptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门服务实现
 */
@RequiredArgsConstructor
@Service
public class DeptServiceImpl implements DeptService {

    private final DeptMapper deptMapper;

    @DataScope(deptAlias = "d")
    @Override
    public List<Dept> treeList() {
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<Dept>()
                .eq(Dept::getDeleted, 0)
                .orderByAsc(Dept::getSort);

        // 应用数据权限条件
        String dataScopeCondition = DataScopeAspect.getDataScopeCondition();
        if (dataScopeCondition != null && !dataScopeCondition.isEmpty()) {
            wrapper.apply(dataScopeCondition.replace("AND ", ""));
        }

        List<Dept> all = deptMapper.selectList(wrapper);
        return buildTree(all);
    }

    @DataScope(deptAlias = "d")
    @Override
    public Page<Dept> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<Dept>()
                .eq(Dept::getDeleted, 0);
        if (StringUtils.hasText((CharSequence) query.get("name"))) {
            wrapper.like(Dept::getName, query.get("name"));
        }
        if (StringUtils.hasText((CharSequence) query.get("status"))) {
            wrapper.eq(Dept::getStatus, query.get("status"));
        }

        // 应用数据权限条件
        String dataScopeCondition = DataScopeAspect.getDataScopeCondition();
        if (dataScopeCondition != null && !dataScopeCondition.isEmpty()) {
            wrapper.apply(dataScopeCondition.replace("AND ", ""));
        }

        wrapper.orderByAsc(Dept::getSort);
        Page<Dept> page = new Page<>(pageNum, pageSize);
        deptMapper.selectPage(page, wrapper);
        return page;
    }

    @Override
    public Dept getById(Long id) {
        Dept dept = deptMapper.selectById(id);
        if (dept == null || dept.getDeleted() == 1) {
            throw new ServiceException("部门不存在");
        }
        return dept;
    }

    @Override
    public void add(Dept dept) {
        deptMapper.insert(dept);
    }

    @Override
    public void update(Dept dept) {
        Dept existing = getById(dept.getId());
        existing.setName(dept.getName());
        existing.setCode(dept.getCode());
        existing.setParentId(dept.getParentId());
        existing.setLeader(dept.getLeader());
        existing.setLeaderName(dept.getLeaderName());
        existing.setPhone(dept.getPhone());
        existing.setEmail(dept.getEmail());
        existing.setSort(dept.getSort());
        existing.setStatus(dept.getStatus());
        deptMapper.updateById(existing);
    }

    @Override
    public void delete(Long id) {
        Dept dept = getById(id);
        dept.setDeleted(1);
        deptMapper.updateById(dept);
    }

    private List<Dept> buildTree(List<Dept> list) {
        Map<Long, List<Dept>> childrenMap = list.stream()
                .filter(d -> d.getParentId() != null && d.getParentId() != 0)
                .collect(Collectors.groupingBy(Dept::getParentId));

        List<Dept> roots = list.stream()
                .filter(d -> d.getParentId() == null || d.getParentId() == 0)
                .collect(Collectors.toList());

        roots.forEach(r -> buildChildren(r, childrenMap));
        return roots;
    }

    private void buildChildren(Dept parent, Map<Long, List<Dept>> childrenMap) {
        List<Dept> children = childrenMap.get(parent.getId());
        if (children != null && !children.isEmpty()) {
            parent.setChildren(new ArrayList<>(children));
            children.forEach(c -> buildChildren(c, childrenMap));
        }
    }

    @Override
    public List<DeptExcelModel> exportDepts() {
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dept::getDeleted, 0);
        wrapper.orderByAsc(Dept::getSort);
        List<Dept> depts = deptMapper.selectList(wrapper);

        return depts.stream().map(dept -> {
            DeptExcelModel model = new DeptExcelModel();
            model.setName(dept.getName());
            model.setCode(dept.getCode());
            model.setParentId(dept.getParentId());
            model.setLeader(dept.getLeader());
            model.setPhone(dept.getPhone());
            model.setEmail(dept.getEmail());
            model.setSort(dept.getSort());
            model.setStatus(dept.getStatus());
            return model;
        }).collect(Collectors.toList());
    }

    @Override
    public ExcelResultVO importDepts(InputStream inputStream) {
        List<String> errors = new ArrayList<>();
        int successRows = 0;
        int totalRows = 0;

        try {
            List<DeptExcelModel> models = EasyExcel.read(inputStream)
                    .head(DeptExcelModel.class)
                    .sheet()
                    .doReadSync();

            totalRows = models.size();

            for (int i = 0; i < models.size(); i++) {
                DeptExcelModel model = models.get(i);
                try {
                    // 检查部门编码是否已存在
                    if (StringUtils.hasText(model.getCode())) {
                        Dept existDept = deptMapper.selectOne(new LambdaQueryWrapper<Dept>()
                                .eq(Dept::getCode, model.getCode())
                                .eq(Dept::getDeleted, 0));
                        if (existDept != null) {
                            errors.add("第" + (i + 2) + "行: 部门编码[" + model.getCode() + "]已存在");
                            continue;
                        }
                    }

                    // 创建部门
                    Dept dept = new Dept();
                    dept.setName(model.getName());
                    dept.setCode(model.getCode());
                    dept.setParentId(model.getParentId() != null ? model.getParentId() : 0L);
                    dept.setLeader(model.getLeader());
                    dept.setLeaderName(model.getLeader());
                    dept.setPhone(model.getPhone());
                    dept.setEmail(model.getEmail());
                    dept.setSort(model.getSort() != null ? model.getSort() : 0);
                    dept.setStatus(model.getStatus() != null ? model.getStatus() : 1);
                    deptMapper.insert(dept);
                    successRows++;
                } catch (Exception e) {
                    errors.add("第" + (i + 2) + "行: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            return ExcelResultVO.fail("Excel文件解析失败: " + e.getMessage(), 0, null);
        }

        if (errors.isEmpty()) {
            return ExcelResultVO.success(totalRows, successRows);
        } else {
            return ExcelResultVO.success(totalRows, successRows, errors);
        }
    }
}
