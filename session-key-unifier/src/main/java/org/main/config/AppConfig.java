package org.main.config;

import org.apache.flink.api.java.utils.ParameterTool;

import java.io.InputStream;

public class AppConfig {
    private final String bootstrapServers;
    private final String inputTopic;
    private final String consumerGroup;
    private final String hdfsOutputPath;
    private final boolean local;

    private AppConfig(
            String bootstrapServers,
            String inputTopic,
            String consumerGroup,
            String hdfsOutputPath,
            boolean local
    ) {
        this.bootstrapServers = bootstrapServers;
        this.inputTopic = inputTopic;
        this.consumerGroup = consumerGroup;
        this.hdfsOutputPath = hdfsOutputPath;
        this.local = local;
    }

    public static AppConfig fromArgs(String[] args) throws Exception {
        ParameterTool argsParams = ParameterTool.fromArgs(args);
        String profile = argsParams.get("profile", "dev");
        String resourcePath = "config/" + profile + ".properties";

        InputStream inputStream = AppConfig.class
                .getClassLoader()
                .getResourceAsStream(resourcePath);

        if (inputStream == null) {
            throw new IllegalArgumentException("Config resource not found: " + resourcePath);
        }

        ParameterTool fileParams = ParameterTool.fromPropertiesFile(inputStream);
        ParameterTool params = fileParams.mergeWith(argsParams);

        return new AppConfig(
                params.getRequired("bootstrap.servers"),
                params.getRequired("input.topic"),
                params.getRequired("consumer.group"),
                params.getRequired("hdfs.output.path"),
                params.getBoolean("local", false)
        );
    }

    public String getBootstrapServers() {
        return bootstrapServers;
    }

    public String getInputTopic() {
        return inputTopic;
    }

    public String getConsumerGroup() {
        return consumerGroup;
    }

    public String getHdfsOutputPath() {
        return hdfsOutputPath;
    }

    public boolean isLocal() {
        return local;
    }
}
