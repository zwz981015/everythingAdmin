package ${packageName}.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import ${packageName}.entity.${className};

import java.util.List;
import java.util.Map;

/**
 * ${tableComment}服务接口
 */
public interface ${className}Service {

    /**
     * 分页查询列表
     */
    Page<${className}> pageList(Map<String, Object> query, int pageNum, int pageSize);

    /**
     * 根据ID查询
     */
    ${className} getById(Long id);

    /**
     * 创建
     */
    void create(${className} ${camelClassName});

    /**
     * 更新
     */
    void update(${className} ${camelClassName});

    /**
     * 删除
     */
    void delete(Long id);
}
