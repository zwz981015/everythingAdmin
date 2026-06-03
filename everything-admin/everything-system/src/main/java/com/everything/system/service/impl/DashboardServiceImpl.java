package com.everything.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.everything.system.entity.Dept;
import com.everything.system.entity.LogLogin;
import com.everything.system.entity.Menu;
import com.everything.system.entity.Role;
import com.everything.system.entity.User;
import com.everything.system.mapper.DeptMapper;
import com.everything.system.mapper.LogLoginMapper;
import com.everything.system.mapper.MenuMapper;
import com.everything.system.mapper.RoleMapper;
import com.everything.system.mapper.UserMapper;
import com.everything.system.model.monitor.Server;
import com.everything.system.service.DashboardService;
import com.everything.system.service.MonitorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 首页/仪表盘服务实现
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserMapper userMapper;
    private final DeptMapper deptMapper;
    private final RoleMapper roleMapper;
    private final MenuMapper menuMapper;
    private final LogLoginMapper logLoginMapper;
    private final MonitorService monitorService;

    private static final String[] TREND_COLORS = {"#409eff", "#67c23a", "#e6a23c", "#909399"};

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();

        // 统计用户数量（未删除的）
        long userCount = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getDeleted, 0));
        stats.put("userCount", userCount);

        // 统计部门数量（未删除的）
        long deptCount = deptMapper.selectCount(new LambdaQueryWrapper<Dept>().eq(Dept::getDeleted, 0));
        stats.put("deptCount", deptCount);

        // 统计角色数量（未删除的）
        long roleCount = roleMapper.selectCount(new LambdaQueryWrapper<Role>().eq(Role::getDeleted, 0));
        stats.put("roleCount", roleCount);

        // 统计菜单数量（未删除的）
        long menuCount = menuMapper.selectCount(new LambdaQueryWrapper<Menu>().eq(Menu::getDeleted, 0));
        stats.put("menuCount", menuCount);

        // 今日登录次数
        long todayLoginCount = getTodayLoginCount();
        stats.put("todayLoginCount", todayLoginCount);

        // 今日访问次数
        stats.put("todayVisitCount", todayLoginCount);

        // 系统信息
        stats.put("version", "v1.0.0");
        stats.put("dbStatus", "正常");
        stats.put("redisStatus", "正常");

        // 系统资源监控
        try {
            Server server = monitorService.getServerInfo();
            stats.put("cpuUsage", server.getCpu().getUsedRate());
            stats.put("memoryUsage", server.getMem().getUsageRate());
            stats.put("memoryTotal", server.getMem().getTotal());
            stats.put("memoryUsed", server.getMem().getUsed());
            stats.put("osName", server.getSys().getOsName());
            stats.put("osArch", server.getSys().getOsArch());
        } catch (Exception e) {
            stats.put("cpuUsage", 0);
            stats.put("memoryUsage", 0);
            stats.put("memoryTotal", 0);
            stats.put("memoryUsed", 0);
            stats.put("osName", "Unknown");
            stats.put("osArch", "Unknown");
        }

        return stats;
    }

    @Override
    public List<Map<String, Object>> getUserTrend(int days) {
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        ZoneId zoneId = ZoneId.systemDefault();

        // 统计每天新增用户数
        long maxCount = 1;
        long[] dailyCounts = new long[days];

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Date startOfDay = Date.from(date.atStartOfDay(zoneId).toInstant());
            Date endOfDay = Date.from(date.atTime(LocalTime.MAX).atZone(zoneId).toInstant());

            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
                .ge(User::getCreateTime, startOfDay)
                .le(User::getCreateTime, endOfDay)
                .eq(User::getDeleted, 0);
            long count = userMapper.selectCount(wrapper);

            dailyCounts[days - 1 - i] = count;
            if (count > maxCount) maxCount = count;
        }

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(formatter);
            String label = days == 7 ? getWeekdayLabel(date.getDayOfWeek().getValue()) : dateStr;
            long count = dailyCounts[days - 1 - i];

            Map<String, Object> item = new HashMap<>();
            item.put("date", dateStr);
            item.put("label", label);
            item.put("count", count);
            item.put("value", maxCount > 0 ? (count * 100) / maxCount : 0);
            item.put("color", TREND_COLORS[(days - 1 - i) % TREND_COLORS.length]);
            trend.add(item);
        }

        return trend;
    }

    @Override
    public List<Map<String, Object>> getDeptStats() {
        List<Map<String, Object>> deptStats = new ArrayList<>();

        // 查询顶级部门（未删除的）
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dept::getDeleted, 0);
        List<Dept> depts = deptMapper.selectList(wrapper);

        if (depts.isEmpty()) {
            // 没有部门时返回默认数据
            Map<String, Object> defaultItem = new HashMap<>();
            defaultItem.put("name", "默认部门");
            defaultItem.put("count", 0);
            defaultItem.put("percent", 100);
            defaultItem.put("color", "#409eff");
            deptStats.add(defaultItem);
            return deptStats;
        }

        // 统计每个部门的用户数
        long totalUsers = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getDeleted, 0));
        if (totalUsers == 0) totalUsers = 1; // 避免除零

        for (int i = 0; i < depts.size(); i++) {
            Dept dept = depts.get(i);
            long userCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                    .eq(User::getDeleted, 0)
                    .eq(User::getDeptId, dept.getId())
            );

            int percent = (int) ((userCount * 100) / totalUsers);

            Map<String, Object> item = new HashMap<>();
            item.put("name", dept.getName());
            item.put("count", userCount);
            item.put("percent", percent);
            item.put("color", TREND_COLORS[i % TREND_COLORS.length]);
            deptStats.add(item);
        }

        return deptStats;
    }

    private long getTodayLoginCount() {
        LocalDate today = LocalDate.now();
        ZoneId zoneId = ZoneId.systemDefault();
        Date startOfDay = Date.from(today.atStartOfDay(zoneId).toInstant());
        Date endOfDay = Date.from(today.atTime(LocalTime.MAX).atZone(zoneId).toInstant());

        LambdaQueryWrapper<LogLogin> wrapper = new LambdaQueryWrapper<LogLogin>()
            .ge(LogLogin::getLoginTime, startOfDay)
            .le(LogLogin::getLoginTime, endOfDay)
            .eq(LogLogin::getStatus, 1);
        return logLoginMapper.selectCount(wrapper);
    }

    @Override
    public List<Map<String, Object>> getRecentActivities(int limit) {
        List<Map<String, Object>> activities = new ArrayList<>();

        // 防止传入过大的 limit，限制最大 100 条
        int safeLimit = Math.min(Math.max(1, limit), 100);
        LambdaQueryWrapper<LogLogin> wrapper = new LambdaQueryWrapper<LogLogin>()
            .orderByDesc(LogLogin::getLoginTime);
        Page<LogLogin> page = new Page<>(1, safeLimit);
        List<LogLogin> logins = logLoginMapper.selectPage(page, wrapper).getRecords();

        for (LogLogin login : logins) {
            Map<String, Object> item = new HashMap<>();
            item.put("type", "login");
            item.put("username", login.getUsername());
            item.put("ip", login.getIp());
            item.put("location", login.getLocation());
            item.put("status", login.getStatus());
            item.put("time", login.getLoginTime());
            item.put("description", login.getStatus() == 1 ? "登录成功" : "登录失败: " + login.getErrorMsg());
            activities.add(item);
        }

        return activities;
    }

    private String getWeekdayLabel(int dayOfWeek) {
        return switch (dayOfWeek) {
            case 1 -> "周一";
            case 2 -> "周二";
            case 3 -> "周三";
            case 4 -> "周四";
            case 5 -> "周五";
            case 6 -> "周六";
            case 7 -> "周日";
            default -> "";
        };
    }
}
