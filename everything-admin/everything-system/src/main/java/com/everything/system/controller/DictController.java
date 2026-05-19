package com.everything.system.controller;

import com.everything.common.result.Result;
import com.everything.system.aspect.OperLog;
import com.everything.system.entity.Dict;
import com.everything.system.entity.DictItem;
import com.everything.system.service.DictService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据字典控制器
 */
@Tag(name = "数据字典管理")
@RequiredArgsConstructor
@RestController
@RequestMapping("/system/dict")
public class DictController {

    private final DictService dictService;

    /**
     * 获取所有字典
     */
    @Operation(summary = "获取所有字典")
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<List<Dict>> list() {
        return Result.success(dictService.list());
    }

    /**
     * 根据ID获取字典
     */
    @Operation(summary = "根据ID获取字典")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<Dict> getById(@PathVariable Long id) {
        return Result.success(dictService.getById(id));
    }

    /**
     * 根据类型获取字典
     */
    @Operation(summary = "根据类型获取字典")
    @GetMapping("/type/{type}")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<List<Dict>> getByType(@PathVariable String type) {
        return Result.success(dictService.getByType(type));
    }

    /**
     * 根据编码获取字典项
     */
    @Operation(summary = "根据编码获取字典项")
    @GetMapping("/items/{code}")
    @PreAuthorize("hasAuthority('system:dict:list')")
    public Result<List<DictItem>> getItemsByCode(@PathVariable String code) {
        return Result.success(dictService.getItemsByCode(code));
    }

    /**
     * 创建字典
     */
    @OperLog("创建字典")
    @Operation(summary = "创建字典")
    @PostMapping
    @PreAuthorize("hasAuthority('system:dict:add')")
    public Result<Void> create(@RequestBody Dict dict) {
        dictService.create(dict);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    /**
     * 更新字典
     */
    @OperLog("更新字典")
    @Operation(summary = "更新字典")
    @PutMapping
    @PreAuthorize("hasAuthority('system:dict:edit')")
    public Result<Void> update(@RequestBody Dict dict) {
        dictService.update(dict);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    /**
     * 删除字典
     */
    @OperLog("删除字典")
    @Operation(summary = "删除字典")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:dict:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        dictService.delete(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }

    /**
     * 创建字典项
     */
    @OperLog("创建字典项")
    @Operation(summary = "创建字典项")
    @PostMapping("/item")
    @PreAuthorize("hasAuthority('system:dict:add')")
    public Result<Void> createItem(@RequestBody DictItem item) {
        dictService.createItem(item);
        Result<Void> result = Result.success();
        result.setMessage("创建成功");
        return result;
    }

    /**
     * 更新字典项
     */
    @OperLog("更新字典项")
    @Operation(summary = "更新字典项")
    @PutMapping("/item")
    @PreAuthorize("hasAuthority('system:dict:edit')")
    public Result<Void> updateItem(@RequestBody DictItem item) {
        dictService.updateItem(item);
        Result<Void> result = Result.success();
        result.setMessage("更新成功");
        return result;
    }

    /**
     * 删除字典项
     */
    @OperLog("删除字典项")
    @Operation(summary = "删除字典项")
    @DeleteMapping("/item/{id}")
    @PreAuthorize("hasAuthority('system:dict:delete')")
    public Result<Void> deleteItem(@PathVariable Long id) {
        dictService.deleteItem(id);
        Result<Void> result = Result.success();
        result.setMessage("删除成功");
        return result;
    }
}
