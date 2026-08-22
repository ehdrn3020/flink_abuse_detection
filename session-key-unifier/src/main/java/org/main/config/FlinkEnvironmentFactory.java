package org.main.config;

import org.apache.flink.api.common.RuntimeExecutionMode;
import org.apache.flink.configuration.Configuration;
import org.apache.flink.configuration.RestOptions;
import org.apache.flink.runtime.state.hashmap.HashMapStateBackend;
import org.apache.flink.streaming.api.CheckpointingMode;
import org.apache.flink.streaming.api.environment.CheckpointConfig;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

public class FlinkEnvironmentFactory {

    private FlinkEnvironmentFactory() {
    }

    public static StreamExecutionEnvironment create(AppConfig config) {
        if (config.isLocal()) {
            return createLocalEnvironment();
        }
        return createOperateEnvironment();
    }

    private static StreamExecutionEnvironment createOperateEnvironment() {
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();

        env.enableCheckpointing(5 * 60_000L);
        env.getCheckpointConfig().setMinPauseBetweenCheckpoints(2 * 60_000L);
        env.getCheckpointConfig().setCheckpointTimeout(15 * 60_000L);
        env.getCheckpointConfig().setMaxConcurrentCheckpoints(1);
        env.getCheckpointConfig().setExternalizedCheckpointCleanup(
                CheckpointConfig.ExternalizedCheckpointCleanup.RETAIN_ON_CANCELLATION);
        return env;
    }

    private static StreamExecutionEnvironment createLocalEnvironment() {
        Configuration configuration = new Configuration();
        configuration.setInteger(RestOptions.PORT, 8081);
        configuration.setString(RestOptions.BIND_ADDRESS, "0.0.0.0");

        StreamExecutionEnvironment env =
                StreamExecutionEnvironment.createLocalEnvironmentWithWebUI(configuration);

        env.setRuntimeMode(RuntimeExecutionMode.STREAMING);
        env.enableCheckpointing(60_000L);
        env.setStateBackend(new HashMapStateBackend());
        env.getCheckpointConfig().setTolerableCheckpointFailureNumber(1);
        env.getCheckpointConfig().setCheckpointingMode(CheckpointingMode.EXACTLY_ONCE);
        env.getCheckpointConfig().setExternalizedCheckpointCleanup(
                CheckpointConfig.ExternalizedCheckpointCleanup.RETAIN_ON_CANCELLATION);
        return env;
    }
}
