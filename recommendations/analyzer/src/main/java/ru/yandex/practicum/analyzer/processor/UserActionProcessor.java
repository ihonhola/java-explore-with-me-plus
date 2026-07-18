package ru.yandex.practicum.analyzer.processor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.stats.avro.UserActionAvro;
import ru.yandex.practicum.analyzer.config.KafkaProperties;
import ru.yandex.practicum.analyzer.model.UserAction;
import ru.yandex.practicum.analyzer.repository.UserActionRepository;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserActionProcessor implements Runnable {
    private final KafkaProperties kafkaProperties;
    private final UserActionRepository repository;

    @Override
    public void run() {
        Properties props = new Properties();
        var consumerConfig = kafkaProperties.getUserActionsConsumer();
        props.put("bootstrap.servers", consumerConfig.getBootstrapServers());
        props.put("group.id", consumerConfig.getGroupId());
        props.put("key.deserializer", consumerConfig.getKeyDeserializer());
        props.put("value.deserializer", consumerConfig.getValueDeserializer());
        props.put("enable.auto.commit", "false");

        try (KafkaConsumer<String, UserActionAvro> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(Collections.singletonList("stats.user-actions.v1"));
            while (!Thread.currentThread().isInterrupted()) {
                ConsumerRecords<String, UserActionAvro> records = consumer.poll(Duration.ofMillis(1000));
                for (ConsumerRecord<String, UserActionAvro> record : records) {
                    UserActionAvro avro = record.value();
                    long userId = avro.getUserId();
                    long eventId = avro.getEventId();
                    double weight = mapWeight(avro.getActionType());
                    long timestamp = avro.getTimestamp().toEpochMilli();

                    UserAction existing = repository.findByUserIdAndEventId(userId, eventId);
                    if (existing == null || existing.getMaxWeight() < weight) {
                        UserAction ua = existing == null ? new UserAction() : existing;
                        ua.setUserId(userId);
                        ua.setEventId(eventId);
                        ua.setMaxWeight(weight);
                        ua.setTimestamp(timestamp);
                        repository.save(ua);
                        log.info("Saved UserAction: userId={}, eventId={}, maxWeight={}",
                                ua.getUserId(), ua.getEventId(), ua.getMaxWeight());
                    }
                }
                consumer.commitSync();
            }
        } catch (Exception e) {
            log.error("UserActionProcessor error", e);
        }
    }

    private double mapWeight(ru.practicum.ewm.stats.avro.ActionTypeAvro type) {
        return switch (type) {
            case VIEW -> 0.4;
            case REGISTER -> 0.6;
            case LIKE -> 1.0;
        };
    }
}