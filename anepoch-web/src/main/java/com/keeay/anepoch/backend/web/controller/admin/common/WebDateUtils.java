package com.keeay.anepoch.backend.web.controller.admin.common;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * web 层时间格式化工具，统一输出 yyyy-MM-dd HH:mm:ss
 *
 * @author pany
 */
public final class WebDateUtils {

    private static final String DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private static final DateTimeFormatter LOCAL_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);

    private WebDateUtils() {
    }

    public static String format(Date date) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat(DATE_PATTERN).format(date);
    }

    public static String format(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return localDateTime.format(LOCAL_DATE_TIME_FORMATTER);
    }
}
