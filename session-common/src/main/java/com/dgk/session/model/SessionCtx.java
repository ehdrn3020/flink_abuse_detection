package com.dgk.session.model;

/**
 * Flink keyed state에 저장되는 값이다.
 * StateBackend가 RocksDB이면 이 객체가 직렬화되어 RocksDB에 저장된다.
 */
public class SessionCtx {
    public String sessionId;
    public String representPlatform;
    public long startTs;
    public long lastEventTs;
    public long expireAt;
    public long seq;
    public String userId;

    public SessionCtx() {
    }

    @Override
    public String toString() {
        return "SessionCtx{" +
                "sessionId='" + sessionId + '\'' +
                ", representPlatform='" + representPlatform + '\'' +
                ", startTs=" + startTs +
                ", lastEventTs=" + lastEventTs +
                ", expireAt=" + expireAt +
                ", seq=" + seq +
                ", userId='" + userId + '\'' +
                '}';
    }
}