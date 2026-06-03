package com.everything.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.common.exception.ServiceException;
import com.everything.system.entity.SysConfig;
import com.everything.system.model.excel.SysConfigExcelModel;
import com.everything.system.service.impl.SysConfigServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SysConfigService 系统配置服务测试")
class SysConfigServiceTest {

    @Mock
    private BaseMapper<SysConfig> baseMapper;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    private SysConfigServiceImpl sysConfigService;

    @BeforeEach
    void setUp() {
        sysConfigService = new SysConfigServiceImpl(redisTemplate);
        ReflectionTestUtils.setField(sysConfigService, "baseMapper", baseMapper);
    }

    private SysConfig createTestConfig(Long id, String key, String value, String type, String group, int status) {
        SysConfig config = new SysConfig();
        config.setId(id);
        config.setConfigKey(key);
        config.setConfigValue(value);
        config.setConfigType(type);
        config.setConfigGroup(group);
        config.setDescription("测试配置");
        config.setStatus(status);
        config.setDeleted(0);
        config.setCreateTime(LocalDateTime.now());
        return config;
    }

    // ==================== pageList ====================

    @Nested
    @DisplayName("分页查询")
    class PageListTests {

        @Test
        @DisplayName("无查询条件时返回分页结果")
        void pageList_noQuery_shouldReturnPage() {
            Page<SysConfig> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(baseMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Page<SysConfig> result = sysConfigService.pageList(null, 1, 10);

            assertThat(result).isNotNull();
            verify(baseMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("按配置键名查询")
        void pageList_withConfigKeyFilter_shouldApplyEqQuery() {
            Page<SysConfig> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(baseMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Map<String, Object> query = new HashMap<>();
            query.put("configKey", "sys.login");
            sysConfigService.pageList(query, 1, 10);

            verify(baseMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("按描述和分组查询")
        void pageList_withNameAndTypeFilters_shouldApplyFilters() {
            Page<SysConfig> expectedPage = new Page<>(1, 10);
            expectedPage.setRecords(Collections.emptyList());
            when(baseMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
                    .thenReturn(expectedPage);

            Map<String, Object> query = new HashMap<>();
            query.put("name", "登录");
            query.put("type", "system");
            query.put("status", "1");
            sysConfigService.pageList(query, 1, 10);

            verify(baseMapper).selectPage(any(Page.class), any(LambdaQueryWrapper.class));
        }
    }

    // ==================== getByKey ====================

    @Nested
    @DisplayName("根据Key获取配置值")
    class GetByKeyTests {

        @Test
        @DisplayName("缓存命中时返回缓存值")
        void getByKey_cacheHit_shouldReturnCachedValue() {
            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get("system:config:sys.login.maxFail")).thenReturn("5");

            String result = sysConfigService.getByKey("sys.login.maxFail");

            assertThat(result).isEqualTo("5");
            verify(baseMapper, never()).selectOne(any(LambdaQueryWrapper.class));
        }

        @Test
        @DisplayName("缓存未命中时从数据库查询并缓存")
        void getByKey_cacheMiss_shouldQueryDbAndCache() {
            SysConfig config = createTestConfig(1L, "sys.login.maxFail", "5", "number", "system", 1);
            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get("system:config:sys.login.maxFail")).thenReturn(null);
            doReturn(config).when(baseMapper).selectOne(any(), anyBoolean());

            String result = sysConfigService.getByKey("sys.login.maxFail");

            assertThat(result).isEqualTo("5");
            verify(valueOperations).set("system:config:sys.login.maxFail", "5", 24, TimeUnit.HOURS);
        }

        @Test
        @DisplayName("配置不存在时返回null")
        void getByKey_configNotFound_shouldReturnNull() {
            when(redisTemplate.opsForValue()).thenReturn(valueOperations);
            when(valueOperations.get("system:config:nonexistent")).thenReturn(null);
            doReturn(null).when(baseMapper).selectOne(any(), anyBoolean());

            String result = sysConfigService.getByKey("nonexistent");

            assertThat(result).isNull();
        }
    }

    // ==================== updateValue ====================

    @Nested
    @DisplayName("更新配置值")
    class UpdateValueTests {

        @Test
        @DisplayName("正常更新配置值并清除缓存")
        void updateValue_existingConfig_shouldUpdateAndClearCache() {
            SysConfig config = createTestConfig(1L, "sys.login.maxFail", "5", "number", "system", 1);
            doReturn(config).when(baseMapper).selectOne(any(), anyBoolean());
            when(baseMapper.updateById(any(SysConfig.class))).thenReturn(1);

            sysConfigService.updateValue("sys.login.maxFail", "10");

            assertThat(config.getConfigValue()).isEqualTo("10");
            verify(baseMapper).updateById(config);
            verify(redisTemplate).delete("system:config:sys.login.maxFail");
        }

        @Test
        @DisplayName("配置不存在时抛出异常")
        void updateValue_nonExistingConfig_shouldThrowException() {
            doReturn(null).when(baseMapper).selectOne(any(), anyBoolean());

            assertThatThrownBy(() -> sysConfigService.updateValue("nonexistent", "value"))
                    .isInstanceOf(ServiceException.class)
                    .hasMessage("配置项不存在");
        }
    }

    // ==================== getAllConfigs ====================

    @Nested
    @DisplayName("获取所有配置")
    class GetAllConfigsTests {

        @Test
        @DisplayName("返回所有启用的配置")
        void getAllConfigs_withConfigs_shouldReturnMap() {
            SysConfig config1 = createTestConfig(1L, "sys.login.maxFail", "5", "number", "system", 1);
            SysConfig config2 = createTestConfig(2L, "sys.captcha.enabled", "true", "boolean", "system", 1);
            when(baseMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(Arrays.asList(config1, config2));

            Map<String, String> result = sysConfigService.getAllConfigs();

            assertThat(result).hasSize(2);
            assertThat(result.get("sys.login.maxFail")).isEqualTo("5");
            assertThat(result.get("sys.captcha.enabled")).isEqualTo("true");
        }

        @Test
        @DisplayName("无配置时返回空Map")
        void getAllConfigs_noConfigs_shouldReturnEmptyMap() {
            when(baseMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(Collections.emptyList());

            Map<String, String> result = sysConfigService.getAllConfigs();

            assertThat(result).isEmpty();
        }
    }

    // ==================== exportConfigs ====================

    @Nested
    @DisplayName("导出配置")
    class ExportConfigsTests {

        @Test
        @DisplayName("导出所有未删除的配置")
        void exportConfigs_withConfigs_shouldReturnModels() {
            SysConfig config1 = createTestConfig(1L, "sys.login.maxFail", "5", "number", "system", 1);
            SysConfig config2 = createTestConfig(2L, "sys.captcha.enabled", "true", "boolean", "system", 1);
            when(baseMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(Arrays.asList(config1, config2));

            List<SysConfigExcelModel> result = sysConfigService.exportConfigs();

            assertThat(result).hasSize(2);
            assertThat(result.get(0).getConfigKey()).isEqualTo("sys.login.maxFail");
            assertThat(result.get(0).getConfigValue()).isEqualTo("5");
            assertThat(result.get(1).getConfigKey()).isEqualTo("sys.captcha.enabled");
        }

        @Test
        @DisplayName("无配置时返回空列表")
        void exportConfigs_noConfigs_shouldReturnEmptyList() {
            when(baseMapper.selectList(any(LambdaQueryWrapper.class)))
                    .thenReturn(Collections.emptyList());

            List<SysConfigExcelModel> result = sysConfigService.exportConfigs();

            assertThat(result).isEmpty();
        }
    }
}
