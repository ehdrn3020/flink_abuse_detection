package com.dgk.session.core;

import com.dgk.session.model.Event;

public class SessionKeySelector {

    private SessionKeySelector() {}

    /**
     * 세션 상태를 묶을 key를 선택한다.
     */
    public static String select(Event e) {
        if (e == null) {
            return null;
        }

        // 로그인 사용자는 플랫폼과 무관하게 userId를 가장 우선한다.
        if (isNotBlank(e.userId)) {
            return e.userId.trim();
        }

        // PC 비로그인 사용자는 uuid가 없을 수 있으므로 accessIp를 대체 식별키로 사용한다.
        if (AccessSystemClassifier.isPc(e.accessSystem)) {
            return isNotBlank(e.accessIp) ? e.accessIp.trim() : null;
        }

        // Mobile 비로그인 사용자는 기기 식별자인 uuid를 대체 식별키로 사용한다.
        if (AccessSystemClassifier.isMobile(e.accessSystem)) {
            return isNotBlank(e.uuid) ? e.uuid.trim() : null;
        }

        return null;
    }

    /**
     * Flink filter 단계에서 세션 key 생성 가능 여부를 확인할 때 사용한다.
     */
    public static boolean hasSessionKey(Event e) {
        return select(e) != null;
    }

    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
