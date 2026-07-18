package ru.yandex.practicum.aggregator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.stats.avro.UserActionAvro;
import ru.yandex.practicum.aggregator.config.KafkaProperties;
import ru.yandex.practicum.aggregator.service.SimilarityService;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

@Slf4j
@Component
@RequiredArgsConstructor
public class AggregationStarter {

    private final SimilarityService similarityService;
    private final KafkaProperties kafkaProperties;

    public void start() {
        Properties props = new Properties();
        KafkaProperties.Consumer c = kafkaProperties.getConsumer();
        props.put("bootstrap.servers", c.getBootstrapServers());
        props.put("group.id", c.getGroupId());
        props.put("key.deserializer", c.getKeyDeserializer());
        props.put("value.deserializer", c.getValueDeserializer());
        props.put("enable.auto.commit", "false");

        try (Consumer<String, UserActionAvro> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(Collections.singletonList("stats.user-actions.v1"));
            while (!Thread.currentThread().isInterrupted()) {
                ConsumerRecords<String, UserActionAvro> records = consumer.poll(Duration.ofMillis(1000));
                for (ConsumerRecord<String, UserActionAvro> record : records) {
                    try {
                        similarityService.process(record.value());
                    } catch (Exception e) {
                        log.error("Error processing action", e);
                    }
                }
                consumer.commitSync();
            }
        } catch (Exception e) {
            log.error("Aggregation loop error", e);
        }
    }
}