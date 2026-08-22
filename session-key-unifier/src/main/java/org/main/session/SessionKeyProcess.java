package org.main.session;

import org.apache.flink.api.common.state.MapState;
import org.apache.flink.api.common.state.MapStateDescriptor;
import org.apache.flink.api.common.state.StateTtlConfig;
import org.apache.flink.api.common.time.Time;
import org.apache.flink.api.common.typeinfo.Types;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.streaming.api.functions.KeyedProcessFunction;
import org.apache.flink.util.Collector;
import org.main.model.SessionizedLogEvent;
import org.main.model.RawLogEvent;
import org.main.model.SessionState;
import org.main.policy.LogConfig;
import org.main.policy.LogFilter;

public class SessionKeyProcess extends KeyedProcessFunction<String, RawLogEvent, SessionizedLogEvent> {

    private static final long ONE_MINUTE_SECONDS = 60L;
    private static final String P_APP = "app";
    private static final String P_PC = "pc";

    private transient MapState<String, SessionState> sessionsByPlatform;

    /**
     * 플랫폼별 세션 상태를 저장할 Flink MapState를 초기화한다.
     */
    @Override
    public void open(Configuration parameters) {
        MapStateDescriptor<String, SessionState> desc =
                new MapStateDescriptor<>("sessions-by-platform", Types.STRING, Types.POJO(SessionState.class));

        int defaultMinutes = LogConfig.getSessionMinutes("DEFAULT");
        StateTtlConfig ttl = StateTtlConfig.newBuilder(Time.minutes(defaultMinutes))
                .setUpdateType(StateTtlConfig.UpdateType.OnCreateAndWrite)
                .cleanupFullSnapshot()
                .build();
        desc.enableTimeToLive(ttl);

        sessionsByPlatform = getRuntimeContext().getMapState(desc);
    }

    /**
     * 이벤트별 세션을 생성하거나 기존 세션을 연장한 뒤 SessionizedLogEvent를 출력한다.
     */
    @Override
    public void processElement(RawLogEvent e, Context ctx, Collector<SessionizedLogEvent> out) throws Exception {
        if (e == null || e.ip == null || e.ts == null || e.log_name == null) return;

        Integer gapMinutes = LogConfig.getSessionMinutes(e.log_name);
        if (gapMinutes == null) return;
        if (!LogFilter.checkLogFilteringCondition(e)) return;

        long gapSeconds = gapMinutes * ONE_MINUTE_SECONDS;

        if (LogFilter.checkEtcAccessSystem(e)) {
            processEtcAccessSystem(e, ctx, out, gapSeconds);
            return;
        }

        String plat = platformOf(e);
        if (!P_APP.equals(plat) && !P_PC.equals(plat)) {
            return;
        }

        SessionState s = sessionsByPlatform.get(plat);
        if (s == null || e.ts > s.expireAt) {
            s = new SessionState();
            s.startTs = e.ts;
            s.seq = 1L;
            s.lastEventTs = e.ts;
            s.userId = isNotBlank(e.user_id) ? e.user_id : null;
            s.represent_platform = plat;
            s.sessionId = buildSessionId(ctx.getCurrentKey(), plat, s.startTs);
        } else {
            s.lastEventTs = e.ts;
            s.seq++;
        }

        s.expireAt = e.ts + gapSeconds;
        sessionsByPlatform.put(plat, s);

        ctx.timerService().registerEventTimeTimer(s.expireAt * 1000);
        out.collect(SessionizedLogEvent.of(e, s));
    }

    /**
     * 등록된 세션 만료 타이머가 실행되면 만료된 플랫폼 세션 상태를 제거한다.
     */
    @Override
    public void onTimer(long timestamp, OnTimerContext ctx, Collector<SessionizedLogEvent> out) throws Exception {
        SessionState app = sessionsByPlatform.get(P_APP);
        if (app != null && timestamp == app.expireAt * 1000) {
            sessionsByPlatform.remove(P_APP);
        }

        SessionState pc = sessionsByPlatform.get(P_PC);
        if (pc != null && timestamp == pc.expireAt * 1000) {
            sessionsByPlatform.remove(P_PC);
        }
    }

    /**
     * etc access_system 이벤트를 현재 활성화된 app/pc 세션 중 더 최근 세션에 이어붙인다.
     */
    private void processEtcAccessSystem(
            RawLogEvent e,
            Context ctx,
            Collector<SessionizedLogEvent> out,
            long gapSeconds
    ) throws Exception {
        SessionState app = sessionsByPlatform.get(P_APP);
        SessionState pc = sessionsByPlatform.get(P_PC);
        SessionState cand = null;
        String candPlat = null;

        if (app != null && e.ts <= app.expireAt) {
            cand = app;
            candPlat = P_APP;
        }
        if (pc != null && e.ts <= pc.expireAt) {
            if (cand == null || pc.lastEventTs > cand.lastEventTs) {
                cand = pc;
                candPlat = P_PC;
            }
        }

        if (cand == null) {
            return;
        }

        cand.lastEventTs = e.ts;
        cand.seq++;
        cand.expireAt = e.ts + gapSeconds;
        cand.represent_platform = candPlat;
        sessionsByPlatform.put(candPlat, cand);

        ctx.timerService().registerEventTimeTimer(cand.expireAt * 1000);
        out.collect(SessionizedLogEvent.of(e, cand));
    }

    /**
     * 세션 시작 시점에 고정되는 세션 ID를 생성한다.
     */
    private static String buildSessionId(String idKey, String representPlatform, long startTsSec) {
        return idKey + "_" + representPlatform + "_" + startTsSec;
    }

    /**
     * access_system 값을 세션 상태 저장용 대표 플랫폼으로 변환한다.
     */
    private static String platformOf(RawLogEvent e) {
        if (AccessSystemFilter.isPc(e.access_system)) return P_PC;
        if (AccessSystemFilter.isMobile(e.access_system)) return P_APP;
        return "etc";
    }

    /**
     * 문자열이 null이 아니고 공백만으로 구성되지 않았는지 확인한다.
     */
    private static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
