package org.main.model;

import java.util.Map;

/**
 * Kafka 원본 로그를 파싱한 이벤트 데이터.
 */
public class RawLogEvent {
    /** 로그 종류 */
    public String log_name;
    /** 접속 IP */
    public String ip;
    /** 이벤트 발생 시각, epoch second */
    public Long ts;
    /** 모바일 비로그인 사용자를 식별하는 기기 ID */
    public String uuid;
    /** 접속 플랫폼 */
    public String access_system;
    /** 로그인 사용자 ID */
    public String user_id;
    /** 원본 로그 info 필드를 key-value로 파싱한 값 */
    public Map<String, String> info;

    /**
     * Flink POJO 직렬화를 위한 기본 생성자.
     */
    public RawLogEvent() {
    }

    /**
     * 디버깅과 샘플 로그 확인용 문자열을 생성한다.
     */
    @Override
    public String toString() {
        return "RawLogEvent{" +
                "log_name='" + log_name + '\'' +
                ", ip='" + ip + '\'' +
                ", ts=" + ts +
                ", uuid='" + uuid + '\'' +
                ", access_system='" + access_system + '\'' +
                ", user_id='" + user_id + '\'' +
                ", info=" + info +
                '}';
    }
}
