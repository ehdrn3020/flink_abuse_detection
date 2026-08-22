package org.main.session;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class AccessSystemFilter {

    private static final Set<String> ALLOW =
            new HashSet<>(Arrays.asList(
                    "ios", "android", "web", "web_mobile", "etc"
            ));

    private static final Set<String> PC =
            new HashSet<>(Arrays.asList(
                    "web", "web_mobile"
            ));

    private static final Set<String> MOBILE =
            new HashSet<>(Arrays.asList(
                    "ios", "android"
            ));

    private AccessSystemFilter() {
    }

    /**
     * access_system 값이 PC 계열 플랫폼인지 확인한다.
     */
    public static boolean isPc(String connSysNm) {
        if (connSysNm == null) return false;
        return PC.contains(connSysNm.toLowerCase());
    }

    /**
     * access_system 값이 모바일 계열 플랫폼인지 확인한다.
     */
    public static boolean isMobile(String connSysNm) {
        if (connSysNm == null) return false;
        return MOBILE.contains(connSysNm.toLowerCase());
    }

    /**
     * access_system 값이 세션 처리 대상 플랫폼인지 확인한다.
     */
    public static boolean allow(String connSysNm) {
        if (connSysNm == null) return false;
        return ALLOW.contains(connSysNm.toLowerCase());
    }
}
