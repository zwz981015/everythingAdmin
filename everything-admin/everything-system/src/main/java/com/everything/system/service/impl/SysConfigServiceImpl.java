package com.everything.system.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.everything.common.exception.ServiceException;
import com.everything.common.result.ExcelResultVO;
import com.everything.system.entity.SysConfig;
import com.everything.system.mapper.SysConfigMapper;
import com.everything.system.model.excel.SysConfigExcelModel;
import com.everything.system.service.SysConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements SysConfigService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CONFIG_CACHE_PREFIX = "system:config:";
    private static final long CACHE_EXPIRE_HOURS = 24;

    @Override
    public Page<SysConfig> pageList(Map<String, Object> query, int pageNum, int pageSize) {
        Page<SysConfig> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();

        if (query != null) {
            String name = (String) query.get("name");
            String configKey = (String) query.get("configKey");
            String type = (String) query.get("type");
            Integer status = query.get("status") != null ?
                    Integer.parseInt(query.get("status").toString()) : null;

            if (name != null && !name.isBlank()) {
                wrapper.like(SysConfig::getDescription, name);
            }
            if (configKey != null && !configKey.isBlank()) {
                wrapper.eq(SysConfig::getConfigKey, configKey);
            }
            if (type != null && !type.isBlank()) {
                wrapper.eq(SysConfig::getConfigGroup, type);
            }
            if (status != null) {
                wrapper.eq(SysConfig::getStatus, status);
            }
        }

        wrapper.orderByDesc(SysConfig::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public String getByKey(String key) {
        String cacheKey = CONFIG_CACHE_PREFIX + key;
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached.toString();
        }

        SysConfig config = this.getOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key)
                .eq(SysConfig::getStatus, 1)
                .eq(SysConfig::getDeleted, 0));

        if (config != null) {
            redisTemplate.opsForValue().set(cacheKey, config.getConfigValue(), CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            return config.getConfigValue();
        }
        return null;
    }

    @Override
    public void updateValue(String key, String value) {
        SysConfig config = this.getOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, key)
                .eq(SysConfig::getDeleted, 0));

        if (config == null) {
            throw new ServiceException("配置项不存在");
        }

        config.setConfigValue(value);
        this.updateById(config);

        redisTemplate.delete(CONFIG_CACHE_PREFIX + key);
    }

    @Override
    public Map<String, String> getAllConfigs() {
        List<SysConfig> configs = this.list(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getStatus, 1)
                .eq(SysConfig::getDeleted, 0));

        return configs.stream()
                .collect(Collectors.toMap(SysConfig::getConfigKey, SysConfig::getConfigValue));
    }

    @Override
    public List<SysConfigExcelModel> exportConfigs() {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getDeleted, 0);
        wrapper.orderByDesc(SysConfig::getCreateTime);
        List<SysConfig> configs = this.list(wrapper);

        return configs.stream().map(config -> {
            SysConfigExcelModel model = new SysConfigExcelModel();
            model.setConfigKey(config.getConfigKey());
            model.setConfigValue(config.getConfigValue());
            model.setConfigType(config.getConfigType());
            model.setConfigGroup(config.getConfigGroup());
            model.setDescription(config.getDescription());
            model.setStatus(config.getStatus());
            return model;
        }).collect(Collectors.toList());
    }

    @Override
    public ExcelResultVO importConfigs(InputStream inputStream) {
        List<String> errors = new ArrayList<>();
        int successRows = 0;
        int totalRows = 0;

        try {
            List<SysConfigExcelModel> models = EasyExcel.read(inputStream)
                    .head(SysConfigExcelModel.class)
                    .sheet()
                    .doReadSync();

            totalRows = models.size();

            for (int i = 0; i < models.size(); i++) {
                SysConfigExcelModel model = models.get(i);
                try {
                    SysConfig existConfig = this.getOne(new LambdaQueryWrapper<SysConfig>()
                            .eq(SysConfig::getConfigKey, model.getConfigKey())
                            .eq(SysConfig::getDeleted, 0));

                    if (existConfig != null) {
                        existConfig.setConfigValue(model.getConfigValue());
                        existConfig.setConfigType(model.getConfigType());
                        existConfig.setConfigGroup(model.getConfigGroup());
                        existConfig.setDescription(model.getDescription());
                        existConfig.setStatus(model.getStatus());
                        this.updateById(existConfig);
                    } else {
                        SysConfig config = new SysConfig();
                        config.setConfigKey(model.getConfigKey());
                        config.setConfigValue(model.getConfigValue());
                        config.setConfigType(model.getConfigType());
                        config.setConfigGroup(model.getConfigGroup());
                        config.setDescription(model.getDescription());
                        config.setStatus(model.getStatus() != null ? model.getStatus() : 1);
                        this.save(config);
                    }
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
