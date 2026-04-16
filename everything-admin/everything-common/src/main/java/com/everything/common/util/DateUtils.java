package com.everything.common.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 日期工具类
 */
public class DateUtils extends DateUtil {

    public static final String YYYY_MM_DD = "yyyy-MM-dd";
    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    public static final String YYYYMMDD = "yyyyMMdd";
    public static final String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";

    public static String format(Date date, String pattern) {
        if (date == null) {
            return null;
        }
        return DateUtil.format(date, pattern);
    }

    public static String formatDate(Date date) {
        return format(date, YYYY_MM_DD);
    }

    public static String formatDateTime(Date date) {
        return format(date, YYYY_MM_DD_HH_MM_SS);
    }

    public static String getCurrentDate() {
        return format(new Date(), YYYY_MM_DD);
    }

    public static String getCurrentDateTime() {
        return format(new Date(), YYYY_MM_DD_HH_MM_SS);
    }

    public static Date parse(String dateStr, String pattern) {
        if (StrUtil.isBlank(dateStr)) {
            return null;
        }
        return DateUtil.parse(dateStr, pattern);
    }

    public static Date parseDate(String dateStr) {
        return parse(dateStr, YYYY_MM_DD);
    }

    public static Date parseDateTime(String dateStr) {
        return parse(dateStr, YYYY_MM_DD_HH_MM_SS);
    }
}
