package org.main.session;

import org.main.model.RawLogEvent;

public class SessionKeySelector {

    private SessionKeySelector() {
    }

    /**
     * 세션 상태를 묶을 keyBy 키를 선택한다.
     */
    public static String select(RawLogEvent e) {
        if (e == null) return null;

        if (isNotBlank(e.user_id)) {
            return e.user_id.trim();
        }
        if (AccessSystemFilter.isPc(e.access_system)) {
            return isNotBlank(e.ip) ? e.ip.trim() : null;
        }
        if (AccessSystemFilter.isMobile(e.access_system)) {
            return isNotBlank(e.uuid) ? e.uuid.trim() : null;
        }
        return null;
    }

    /**
     * 이벤트가 세션 key를 만들 수 있는지 확인한다.
     */
    public static boolean hasSessionKey(RawLogEvent e) {
        return select(e) != null;
    }

    /**
     * 문자열이 null이 아니고 공백만으로 구성되지 않았는지 확인한다.
     */
    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
