package org.main;

import org.apache.flink.api.common.eventtime.SerializableTimestampAssigner;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.typeinfo.Types;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.streaming.api.datastream.DataStream;
import org.apache.flink.streaming.api.datastream.KeyedStream;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;
import org.main.config.AppConfig;
import org.main.config.FlinkEnvironmentFactory;
import org.main.model.SessionizedLogEvent;
import org.main.model.RawLogEvent;
import org.main.parser.RawLogEventParser;
import org.main.session.AccessSystemFilter;
import org.main.session.SessionKeyProcess;
import org.main.session.SessionKeySelector;
import org.main.sink.HdfsSinkFactory;
import org.main.source.KafkaSourceFactory;

import java.time.Duration;
import java.util.Objects;

public class SessionKeyUnifier
{

    public static void main(String[] args) throws Exception {
        // 실행 profile에 맞는 설정 로드 (--profile=dev, --profile=prod)
        AppConfig config = AppConfig.fromArgs(args);

        // Flink 실행 환경과 Kafka Source 생성
        StreamExecutionEnvironment env = FlinkEnvironmentFactory.create(config);
        KafkaSource<String> source = KafkaSourceFactory.create(config);

        // 이벤트 시간 기준 Watermark 설정
        WatermarkStrategy<RawLogEvent> watermarkStrategy = WatermarkStrategy
                .<RawLogEvent>forBoundedOutOfOrderness(Duration.ofSeconds(5))
                .withTimestampAssigner((SerializableTimestampAssigner<RawLogEvent>)
                        (e, ts) -> e.ts == null ? ts : e.ts * 1000);

        // Kafka 원본 로그를 RawLogEvent로 파싱하고 세션 생성 가능한 이벤트만 필터링
        DataStream<RawLogEvent> events = env
                .fromSource(source, WatermarkStrategy.noWatermarks(), "kafka-source")
                .map(RawLogEventParser::parse)
                .disableChaining()
                .filter(Objects::nonNull)
                .filter(e -> AccessSystemFilter.allow(e.access_system))
                .filter(SessionKeySelector::hasSessionKey)
                .returns(Types.POJO(RawLogEvent.class))
                .assignTimestampsAndWatermarks(watermarkStrategy);

        // user_id, ip, uuid 기준으로 keyBy 후 세션 생성/연장 처리
        DataStream<SessionizedLogEvent> enriched = events
                .keyBy(SessionKeySelector::select)
                .process(new SessionKeyProcess())
                .name("session-key-process")
                .disableChaining();

        // access_system 기준으로 한 번 더 묶어 HDFS 출력 분산을 정리
        KeyedStream<SessionizedLogEvent, String> keyedByLogStream =
                enriched.keyBy(e -> e.access_system != null ? e.access_system : "etc");

        // 세션 정보가 추가된 이벤트를 HDFS에 저장
        keyedByLogStream
                .sinkTo(HdfsSinkFactory.create(config))
                .name("hdfs-sink");

        // Flink Job 실행
        env.execute("User Session Job");
    }
}
