package ru.yandex.practicum.analyzer.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter @Setter
@Component
@ConfigurationProperties(prefix = "analyzer.kafka")
public class KafkaProperties {
    private ConsumerConfig userActionsConsumer = new ConsumerConfig();
    private ConsumerConfig eventSimilarityConsumer = new ConsumerConfig();

    @Getter @Setter
    public static class ConsumerConfig {
        private String bootstrapServers;

        private String groupId;

        private String keyDeserializer;

        private String valueDeserializer;
    }
}