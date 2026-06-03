package com.everything.system.service;

import java.util.List;
import java.util.Map;

/**
 * 首页/仪表盘服务接口
 */
public interface DashboardService {

    /**
     * 获取首页统计数据
     */
    Map<String, Object> getStats();

    /**
     * 获取用户增长趋势
     * @param days 天数（7或30）
     */
    List<Map<String, Object>> getUserTrend(int days);

    /**
     * 获取部门统计分布
     */
    List<Map<String, Object>> getDeptStats();

    /**
     * 获取最近活动日志（登录日志）
     * @param limit 返回条数
     */
    List<Map<String, Object>> getRecentActivities(int limit);
}
