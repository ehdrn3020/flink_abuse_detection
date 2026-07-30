package com.dgk.session.core;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * accessSystem 값을 세션 처리 관점에서 분류한다.
 */
public class AccessSystemClassifier {

    private static final Set<String> ALLOW =
        new HashSet<>(Arrays.asList(
            "app", "ios1", "adr1", "webk", "webm", "html5", "web", "etc"
        ));

    private static final Set<String> PC =
        new HashSet<>(Arrays.asList(
            "html5", "webk", "web"
        ));

    private static final Set<String> Mobile =
        new HashSet<>(Arrays.asList(
            "app", "ios1", "adr1", "webm"
        ));

    /**
     * 세션 처리 대상 accessSystem인지 확인한다.
     */
    public static boolean isAllow(String connSysNm) {
        if (connSysNm == null) return false;
        return ALLOW.contains(connSysNm.toLowerCase());
    }

    /**
     * PC 계열 accessSystem인지 확인한다.
     */
    public static boolean isPc(String connSysNm) {
        if (connSysNm == null) return false;
        return PC.contains(connSysNm.toLowerCase());
    }

    /**
     * Mobile 계열 accessSystem인지 확인한다.
     */
    public static boolean isMobile(String connSysNm) {
        if (connSysNm == null) return false;
        return Mobile.contains(connSysNm.toLowerCase());
    }

}
