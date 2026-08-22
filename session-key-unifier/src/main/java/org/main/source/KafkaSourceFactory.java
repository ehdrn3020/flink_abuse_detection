package org.main.source;

import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.kafka.clients.consumer.OffsetResetStrategy;
import org.main.config.AppConfig;

/**
 * 설정값을 기준으로 Flink KafkaSource를 생성한다.
 */
public class KafkaSourceFactory {

    private KafkaSourceFactory() {
    }

    /**
     * bootstrap server, topic, consumer group을 적용한 문자열 KafkaSource를 생성한다.
     */
    public static KafkaSource<String> create(AppConfig config) {
        return KafkaSource.<String>builder()
                .setBootstrapServers(config.getBootstrapServers())
                .setTopics(config.getInputTopic())
                .setGroupId(config.getConsumerGroup())
                .setStartingOffsets(OffsetsInitializer.committedOffsets(OffsetResetStrategy.LATEST))
                .setValueOnlyDeserializer(new SimpleStringSchema())
                .build();
    }
}
