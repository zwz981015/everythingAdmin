package com.everything.system.service;

import com.everything.system.entity.Dept;
import com.everything.system.entity.Menu;
import com.everything.system.entity.Role;
import com.everything.system.entity.User;
import com.everything.system.mapper.DeptMapper;
import com.everything.system.mapper.LogLoginMapper;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.RoleMapper;
import com.everything.system.mapper.UserMapper;
import com.everything.system.model.monitor.Cpu;
import com.everything.system.model.monitor.Mem;
import com.everything.system.model.monitor.Server;
import com.everything.system.model.monitor.Sys;
import com.everything.system.service.MonitorService;
import com.everything.system.service.impl.DashboardServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * DashboardService 单元测试
 *
 * TDD 流程:
 * 1. RED - 先写测试，验证测试失败
 * 2. GREEN - 实现代码让测试通过
 * 3. REFACTOR - 重构优化
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DashboardService 仪表盘服务测试")
class DashboardServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private DeptMapper deptMapper;

    @Mock
    private RoleMapper roleMapper;

    @Mock
    private MenuMapper menuMapper;

    @Mock
    private LogLoginMapper logLoginMapper;

    @Mock
    private MonitorService monitorService;

    private DashboardServiceImpl dashboardService;

    @BeforeEach
    void setUp() {
        dashboardService = new DashboardServiceImpl(userMapper, deptMapper, roleMapper, menuMapper, logLoginMapper, monitorService);
    }

    @Test
    @DisplayName("getStats - 返回正确的统计数据")
    void getStats_returnsCorrectStats() {
        // Given
        when(userMapper.selectCount(any())).thenReturn(10L);
        when(deptMapper.selectCount(any())).thenReturn(5L);
        when(roleMapper.selectCount(any())).thenReturn(3L);
        when(menuMapper.selectCount(any())).thenReturn(20L);
        when(logLoginMapper.selectCount(any())).thenReturn(3L);

        // Mock monitor service
        Server server = new Server();
        Cpu cpu = new Cpu();
        cpu.setUsedRate(25.5);
        cpu.setCoreCount(8);
        server.setCpu(cpu);

        Mem mem = new Mem();
        mem.setTotal(16000000000L);
        mem.setUsed(8000000000L);
        mem.setUsageRate(50.0);
        server.setMem(mem);

        Sys sys = new Sys();
        sys.setOsName("Mac OS X");
        sys.setOsArch("aarch64");
        server.setSys(sys);

        when(monitorService.getServerInfo()).thenReturn(server);

        // When
        Map<String, Object> stats = dashboardService.getStats();

        // Then
        assertThat(stats).isNotNull();
        assertThat(stats.get("userCount")).isEqualTo(10L);
        assertThat(stats.get("deptCount")).isEqualTo(5L);
        assertThat(stats.get("roleCount")).isEqualTo(3L);
        assertThat(stats.get("menuCount")).isEqualTo(20L);
        assertThat(stats.get("todayLoginCount")).isEqualTo(3L);
        assertThat(stats.get("cpuUsage")).isEqualTo(25.5);
        assertThat(stats.get("memoryUsage")).isEqualTo(50.0);
        assertThat(stats.get("osName")).isEqualTo("Mac OS X");
    }

    @Test
    @DisplayName("getUserTrend - 返回近7天用户趋势数据")
    void getUserTrend_returnsWeeklyTrend() {
        // Given - mock userMapper to return counts for each day query
        when(userMapper.selectCount(any())).thenReturn(2L);

        // When
        List<Map<String, Object>> trend = dashboardService.getUserTrend(7);

        // Then
        assertThat(trend).isNotNull();
        assertThat(trend).hasSize(7);
        assertThat(trend.get(0)).containsKeys("date", "count", "label");
        assertThat(trend.get(0).get("count")).isEqualTo(2L);
    }

    @Test
    @DisplayName("getUserTrend - 返回近30天用户趋势数据")
    void getUserTrend_returnsMonthlyTrend() {
        // Given
        when(userMapper.selectCount(any())).thenReturn(1L);

        // When
        List<Map<String, Object>> trend = dashboardService.getUserTrend(30);

        // Then
        assertThat(trend).isNotNull();
        assertThat(trend).hasSize(30);
    }

    @Test
    @DisplayName("getRecentActivities - 返回最近活动日志")
    void getRecentActivities_returnsRecentLogs() {
        // Given
        when(logLoginMapper.selectList(any())).thenReturn(List.of());

        // When
        List<Map<String, Object>> activities = dashboardService.getRecentActivities(5);

        // Then
        assertThat(activities).isNotNull();
        assertThat(activities).isEmpty();
    }

    @Test
    @DisplayName("getDeptStats - 返回部门统计数据")
    void getDeptStats_returnsDeptStats() {
        // Given
        Dept dept1 = new Dept();
        dept1.setId(1L);
        dept1.setName("技术部");
        dept1.setParentId(0L);

        Dept dept2 = new Dept();
        dept2.setId(2L);
        dept2.setName("运营部");
        dept2.setParentId(0L);

        when(deptMapper.selectList(any())).thenReturn(List.of(dept1, dept2));
        when(userMapper.selectCount(any())).thenReturn(10L);

        // When
        List<Map<String, Object>> deptStats = dashboardService.getDeptStats();

        // Then
        assertThat(deptStats).isNotNull();
        assertThat(deptStats).hasSize(2);
        assertThat(deptStats.get(0)).containsKeys("name", "count", "percent", "color");
    }
}
