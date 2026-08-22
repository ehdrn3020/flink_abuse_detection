package org.main.policy;

import org.main.model.RawLogEvent;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

public class LogFilter {

    private static final List<Predicate<String>> VISIT_WEB_BLOCK_RULES = Arrays.asList(
            "https://notice.example.com/"::equals,
            "https://video.example.com/"::equals,
            (String p) -> p.startsWith("https://video.example.com/watch/"),
            (String p) -> p.startsWith("https://www.example.com/search"),
            (String p) -> p.contains("search?keyword=")
    );

    private LogFilter() {
    }

    /**
     * log_name에 맞는 세부 필터 조건을 실행해 세션 처리 대상 이벤트인지 판단한다.
     */
    public static boolean checkLogFilteringCondition(RawLogEvent e) {
        if (e == null || e.log_name == null) return false;

        switch (e.log_name) {
            case "PAGE_VIEW":
                return checkWebuvCondition(e);
            case "VIDEO_IN":
            case "VIDEO_OUT":
                return checkVodCondition(e);
            case "VIDEO_LIST_VIEW":
                return checkVodListViewCondition(e);
            case "CLICK":
                return checkClickCondition(e);
            default:
                return true;
        }
    }
    

    /**
     * PAGE 로그에서 세션 계산에 포함하지 않을 page 패턴을 제외한다.
     */
    private static boolean checkWebuvCondition(RawLogEvent e) {
        if (e.info == null) return false;

        String page = e.info.get("pages");
        if (page == null || page.trim().isEmpty()) return false;

        return VISIT_WEB_BLOCK_RULES.stream().noneMatch(rule -> rule.test(page));
    }

    /**
     * etc access_system이지만 기존 app/pc 세션에 붙일 수 있는 특수 로그인지 확인한다.
     */
    public static boolean checkEtcAccessSystem(RawLogEvent e) {
        if (e == null) return false;
        boolean nameMatch =
                "VIDEO_UPLOAD".equalsIgnoreCase(e.log_name) ||
                "VIDEO_MODIFY".equalsIgnoreCase(e.log_name);
        boolean etc = "etc".equalsIgnoreCase(e.access_system);
        return nameMatch && etc;
    }

    /**
     * 비디오 로그가 실제 플레이어 기반 시청 이벤트인지 확인한다.
     */
    private static boolean checkVodCondition(RawLogEvent e) {
        if (e.info == null) return false;

        String isPlayer = e.info.get("is_play");
        String isListAuto = e.info.get("is_auto");

        return "true".equals(isPlayer) || isListAuto == null || isListAuto.isEmpty();
    }

    /**
     * 비디오 리스트 로그가 client에서 전송된 목록 노출 이벤트인지 확인한다.
     */
    private static boolean checkVodListViewCondition(RawLogEvent e) {
        if (e.info == null) return false;

        String listSendType = e.info.get("list_type");
        return "client".equals(listSendType);
    }

    /**
     * CLICK 로그 중 세션 계산에 사용할 주요 클릭 이벤트인지 확인한다.
     */
    private static boolean checkClickCondition(RawLogEvent e) {
        if (e.info == null) return false;

        String codeType = e.info.get("code_type");
        String buttonType = e.info.get("button_type");

        if ("share".equalsIgnoreCase(codeType)) {
            return true;
        }
        if ("notice".equalsIgnoreCase(codeType)) {
            return true;
        }

        return "thumb".equalsIgnoreCase(buttonType)
                || "recommend".equalsIgnoreCase(buttonType);
    }

}
