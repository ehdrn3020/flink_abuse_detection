package org.main.model;

/**
 * Flink keyed state에 저장되는 세션 상태.
 */
public class SessionState {
    /** 세션 시작 시점에 생성되는 세션 ID */
    public String sessionId;
    /** 세션을 대표하는 플랫폼 */
    public String represent_platform;
    /** 세션 시작 시각, epoch second */
    public long startTs;
    /** 세션에 포함된 마지막 이벤트 시각, epoch second */
    public long lastEventTs;
    /** 세션 만료 예정 시각, epoch second */
    public long expireAt;
    /** 세션 내 이벤트 순번 */
    public long seq;
    /** 로그인 세션이면 사용자 ID, 비로그인 세션이면 null */
    public String userId;

    /**
     * Flink POJO 직렬화를 위한 기본 생성자.
     */
    public SessionState() {
    }

    /**
     * state 값을 디버깅하거나 로그로 확인하기 위한 문자열을 생성한다.
     */
    @Override
    public String toString() {
        return "SessionState{" +
                "sessionId='" + sessionId + '\'' +
                ", represent_platform='" + represent_platform + '\'' +
                ", startTs=" + startTs +
                ", lastEventTs=" + lastEventTs +
                ", expireAt=" + expireAt +
                ", userId=" + userId +
                ", seq=" + seq +
                '}';
    }
}
