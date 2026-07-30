package com.dgk.session.util;

import com.dgk.session.model.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.HashMap;
import java.util.Map;

public class EventParser {

    private static final Logger LOG = LoggerFactory.getLogger(EventParser.class);

    public static Event parse(String line) {
        if (line == null || line.isEmpty()) return null;

        try {
            // 공통로그 분류, \u0004 - EOT 제어문자
            String[] parts = line.split("\u0004");

            // 최소한의 필드가 없으면 skip
            if (parts.length < 8) {
                return null;
            }

            // 기본 필드 매핑
            Event e = new Event();
            e.logName = parts[2];                           // 3번째: log_name
            e.eventTs = Long.parseLong(parts[3]);    // 4번째: timestamp (epoch second)
            e.accessSystem = parts[5];                      // 6번째: access_system (PC / mobile / app 등)
            e.accessIp = parts[6];                          // 7번째: access_ip
            e.userId = parts[7];                            // 8번째: user_id

            // info parsing
            if (parts.length >= 9) {
                String info = parts[8];
                Map<String, String> kvMap = parseInfo(info);

                // uuid가 존재하면 세팅
                if (kvMap.containsKey("uuid")) {
                    e.uuid = kvMap.get("uuid");
                }

                // info 필드 저장
                e.info = kvMap;
            }

            return e;

        } catch (Exception ex) {
            LOG.warn("Invalid record skipped. error={}", ex.getMessage());
            return null;
        }
    }

    private static Map<String, String> parseInfo(String info) {
        Map<String, String> map = new HashMap<>();
        if (info == null) return map;

        // key=value 쌍 구분
        String[] fields = info.split("\u0006&\u0006");
        for (String f : fields) {
            String[] kv = f.split("\u0006=\u0006", 2);
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }
        return map;
    }
}
