package org.main.model;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 원본 로그에 세션 정보가 추가된 출력 이벤트.
 */
public class SessionizedLogEvent {
    /** 세션 ID */
    public String session_id;
    /** 로그 종류 */
    public String log_name;
    /** 접속 플랫폼 */
    public String access_system;
    /** 접속 IP */
    public String ip;
    /** 로그인 사용자 ID */
    public String user_id;
    /** 세션을 대표하는 플랫폼 */
    public String represent_platform;
    /** 로그인 여부 */
    public String is_login;
    /** 세션 내 이벤트 순번 */
    public long seq_in_session;
    /** 이벤트 발생 시각, epoch second */
    public long ts;
    /** 세션 시작 시각, epoch second */
    public long session_start_ts;
    /** 세션 마지막 이벤트 시각, epoch second */
    public long session_last_ts;
    /** 세션 만료 예정 시각, epoch second */
    public long session_expire_at;
    /** 이벤트 발생 시각 문자열, Asia/Seoul 기준 */
    public String ts_str;
    /** 세션 시작 시각 문자열, Asia/Seoul 기준 */
    public String session_start_ts_str;
    /** 세션 마지막 이벤트 시각 문자열, Asia/Seoul 기준 */
    public String session_last_ts_str;
    /** 세션 만료 예정 시각 문자열, Asia/Seoul 기준 */
    public String session_expire_at_str;
    /** 출력용으로 직렬화한 info 값 */
    public String info;

    private static final String DELIMITER = "\u0004";
    private static final String MAP_PAIR = "\u0006&\u0006";
    private static final String MAP_KV = "\u0006=\u0006";

    /**
     * Flink POJO 직렬화를 위한 기본 생성자.
     */
    public SessionizedLogEvent() {
    }

    /**
     * 원본 로그 이벤트와 현재 세션 상태를 합쳐 HDFS에 저장할 출력 이벤트를 만든다.
     */
    public static SessionizedLogEvent of(RawLogEvent e, SessionState s) {
        SessionizedLogEvent out = new SessionizedLogEvent();
        out.log_name = e.log_name;
        out.access_system = e.access_system;
        out.ip = e.ip;
        out.user_id = e.user_id;
        out.represent_platform = s.represent_platform;
        out.ts = e.ts;

        Instant instant = Instant.ofEpochSecond(e.ts);
        ZonedDateTime zdt = instant.atZone(ZoneId.of("Asia/Seoul"));
        out.ts_str = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS").format(zdt);

        out.session_id = s.sessionId;
        out.session_start_ts = s.startTs;
        out.session_last_ts = s.lastEventTs;
        out.session_expire_at = s.expireAt;

        Instant startInstant = Instant.ofEpochSecond(s.startTs);
        ZonedDateTime startZdt = startInstant.atZone(ZoneId.of("Asia/Seoul"));
        out.session_start_ts_str = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").format(startZdt);

        Instant lastInstant = Instant.ofEpochSecond(s.lastEventTs);
        ZonedDateTime lastZdt = lastInstant.atZone(ZoneId.of("Asia/Seoul"));
        out.session_last_ts_str = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").format(lastZdt);

        Instant expireInstant = Instant.ofEpochSecond(s.expireAt);
        ZonedDateTime expireZdt = expireInstant.atZone(ZoneId.of("Asia/Seoul"));
        out.session_expire_at_str = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS").format(expireZdt);

        out.is_login = (s.userId != null && !s.userId.isEmpty()) ? "y" : "n";
        out.seq_in_session = s.seq;
        out.info = encodeMapForAfLogSerde(e.info);

        return out;
    }

    /**
     * info Map을 Hive/AfLogSerde가 읽는 제어문자 구분 문자열로 변환한다.
     */
    private static String encodeMapForAfLogSerde(java.util.Map<String, String> m) {
        if (m == null || m.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (java.util.Map.Entry<String, String> en : m.entrySet()) {
            String k = sanitizeScalar(en.getKey());
            String v = sanitizeScalar(en.getValue());
            if (!first) sb.append(MAP_PAIR);
            sb.append(k == null ? "" : k);
            sb.append(MAP_KV);
            sb.append(v == null ? "" : v);
            first = false;
        }
        return sb.toString();
    }

    /**
     * 출력 구분자와 충돌할 수 있는 ASCII 제어문자를 공백으로 치환한다.
     */
    private static String sanitizeScalar(String s) {
        if (s == null) return null;
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c <= 0x1F || c == 0x7F) {
                sb.append(' ');
                continue;
            }
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * 출력 필드의 null 값을 빈 문자열로 변환한다.
     */
    private static String nullToEmpty(Object obj) {
        return obj == null ? "" : obj.toString();
    }

    /**
     * HDFS에 저장할 최종 레코드 문자열을 생성한다.
     */
    @Override
    public String toString() {
        return String.join(DELIMITER,
                nullToEmpty(session_id),
                nullToEmpty(log_name),
                nullToEmpty(access_system),
                nullToEmpty(ip),
                nullToEmpty(user_id),
                nullToEmpty(represent_platform),
                nullToEmpty(is_login),
                String.valueOf(seq_in_session),
                String.valueOf(ts),
                String.valueOf(session_start_ts),
                String.valueOf(session_last_ts),
                String.valueOf(session_expire_at),
                nullToEmpty(ts_str),
                nullToEmpty(session_start_ts_str),
                nullToEmpty(session_last_ts_str),
                nullToEmpty(session_expire_at_str),
                nullToEmpty(info)
        );
    }
}
