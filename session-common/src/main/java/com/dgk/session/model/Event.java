package com.dgk.session.model;

import java.util.Map;

/**
 * 원본 이벤트 데이터 (Kafka에서 파싱된 후 사용)
 */
public class Event {

    public String logName;
    public long eventTs; // epoch second
    public String accessSystem;
    public String accessIp;
    public String userId;
    public Map<String, String> info;
    public String uuid;

    public Event() {}

    @Override
    public String toString() {
        return "Event{" +
                "logName='" + logName + '\'' +
                ", eventTs=" + eventTs +
                ", accessSystem='" + accessSystem + '\'' +
                ", accessIp='" + accessIp + '\'' +
                ", userId='" + userId + '\'' +
                ", info=" + info +
                ", uuid='" + uuid + '\'' +
                '}';
    }
}
