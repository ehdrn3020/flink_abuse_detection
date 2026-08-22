package org.main.parser;

import org.main.model.RawLogEvent;

import java.util.HashMap;
import java.util.Map;

public class RawLogEventParser {

    private RawLogEventParser() {
    }

    /**
     * Kafka에서 읽은 원본 로그 문자열을 RawLogEvent로 변환한다.
     */
    public static RawLogEvent parse(String line) {
        if (line == null || line.isEmpty()) return null;

        try {
            String[] parts = line.split("\u0004");

            if (parts.length < 8) {
                return null;
            }

            RawLogEvent e = new RawLogEvent();
            e.log_name = parts[2];
            e.ts = Long.parseLong(parts[3]);
            e.access_system = parts[5];
            e.ip = parts[6];
            e.user_id = parts[7];

            if (parts.length >= 9) {
                Map<String, String> kvMap = parseInfo(parts[8]);
                e.uuid = kvMap.get("uuid");
                e.info = kvMap;
            }

            return e;

        } catch (Exception ex) {
            System.err.println("Invalid record: " + line + " | error=" + ex.getMessage());
            return null;
        }
    }

    /**
     * 원본 로그의 info 필드를 key-value Map으로 변환한다.
     */
    private static Map<String, String> parseInfo(String info) {
        Map<String, String> map = new HashMap<>();
        if (info == null) return map;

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
