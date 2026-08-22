package org.main.policy;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class LogConfig {

    private static final Map<String, Integer> SESSION_MINUTES_BY_LOGNAME;

    static {
        Map<String, Integer> map = new HashMap<>();
        map.put("DEFAULT", 30);
        map.put("PAGE_VIEW", 30);
        map.put("MENU_VIEW", 30);
        map.put("THEME_VIEW", 30);
        map.put("LOGIN_ACTION", 30);
        map.put("SEARCH", 10);
        map.put("VIDEO_IN", 30);
        map.put("VIDEO_OUT", 30);
        map.put("VIDEO_LIST_VIEW", 10);

        SESSION_MINUTES_BY_LOGNAME = Collections.unmodifiableMap(map);
    }

    private LogConfig() {
    }

    /**
     * log_name에 설정된 세션 연장 시간을 분 단위로 조회한다.
     */
    public static Integer getSessionMinutes(String logName) {
        return SESSION_MINUTES_BY_LOGNAME.get(logName);
    }

}
