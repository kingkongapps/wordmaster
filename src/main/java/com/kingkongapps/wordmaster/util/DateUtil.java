package com.kingkongapps.wordmaster.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtil {

    // ✅ 포맷된 문자열 반환용 메서드 추가
    public static String getFirstUpdateFormatted(LocalDateTime firstUpdate) {
        return firstUpdate != null
                ? firstUpdate.format(DateTimeFormatter.ofPattern("MM/dd HH:mm"))
                : null;
    }

    public static String getLastUpdateFormatted(LocalDateTime lastUpdate) {
        return lastUpdate != null
                ? lastUpdate.format(DateTimeFormatter.ofPattern("MM/dd HH:mm"))
                : null;
    }

}
