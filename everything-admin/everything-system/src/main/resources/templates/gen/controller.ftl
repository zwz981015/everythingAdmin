package ${packageName}.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.result.Result;
import com.everything.system.aspect.OperLog;
import ${packageName}.entity.${className};
import ${packageName}.service.${className}Service;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * ${tableComment}控制器
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/${moduleName}/${businessName}")
public class ${className}Controller {

    private final ${className}Service ${camelClassName}Service;

    /**
     * 分页查询列表
     */
    @GetMapping("/page")
    public Result<Page<${className}>> page(
            @RequestParam Map<String, Object> query,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<${className}> page = ${camelClassName}Service.pageList(query, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<${className}> getById(@PathVariable Long id) {
        ${className} ${camelClassName} = ${camelClassName}Service.getById(id);
        return Result.success(${camelClassName});
    }

    /**
     * 创建
     */
    @OperLog("创建${tableComment}")
    @PostMapping
    public Result<Void> create(@RequestBody ${className} ${camelClassName}) {
        ${camelClassName}Service.create(${camelClassName});
        return Result.success();
    }

    /**
     * 更新
     */
    @OperLog("更新${tableComment}")
    @PutMapping
    public Result<Void> update(@RequestBody ${className} ${camelClassName}) {
        ${camelClassName}Service.update(${camelClassName});
        return Result.success();
    }

    /**
     * 删除
     */
    @OperLog("删除${tableComment}")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        ${camelClassName}Service.delete(id);
        return Result.success();
    }
}
