package org.main.sink;

import org.apache.flink.api.common.serialization.SimpleStringEncoder;
import org.apache.flink.connector.file.sink.FileSink;
import org.apache.flink.core.fs.Path;
import org.apache.flink.core.io.SimpleVersionedSerializer;
import org.apache.flink.streaming.api.functions.sink.filesystem.BucketAssigner;
import org.apache.flink.streaming.api.functions.sink.filesystem.bucketassigners.SimpleVersionedStringSerializer;
import org.apache.flink.streaming.api.functions.sink.filesystem.rollingpolicies.OnCheckpointRollingPolicy;
import org.main.config.AppConfig;
import org.main.model.SessionizedLogEvent;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class HdfsSinkFactory {

    private HdfsSinkFactory() {
    }

    /**
     * 설정값을 기준으로 SessionizedLogEvent를 HDFS에 저장할 FileSink를 생성한다.
     */
    public static FileSink<SessionizedLogEvent> create(AppConfig config) {
        return FileSink
                .forRowFormat(
                        new Path(config.getHdfsOutputPath()),
                        new SimpleStringEncoder<SessionizedLogEvent>("UTF-8")
                )
                .withBucketAssigner(new EventTimeBucketAssigner())
                .withRollingPolicy(OnCheckpointRollingPolicy.build())
                .build();
    }

    private static class EventTimeBucketAssigner implements BucketAssigner<SessionizedLogEvent, String> {

        private static final DateTimeFormatter FORMATTER =
                DateTimeFormatter.ofPattern("'yyyy='yyyy/'mm='MM/'dd='dd/'hh='HH")
                        .withZone(ZoneId.of("Asia/Seoul"));

        /**
         * 이벤트 발생 시각을 기준으로 HDFS bucket 경로를 결정한다.
         */
        @Override
        public String getBucketId(SessionizedLogEvent element, Context context) {
            return FORMATTER.format(Instant.ofEpochSecond(element.ts));
        }

        /**
         * bucket id 문자열을 저장하고 복원할 serializer를 반환한다.
         */
        @Override
        public SimpleVersionedSerializer<String> getSerializer() {
            return SimpleVersionedStringSerializer.INSTANCE;
        }
    }
}
