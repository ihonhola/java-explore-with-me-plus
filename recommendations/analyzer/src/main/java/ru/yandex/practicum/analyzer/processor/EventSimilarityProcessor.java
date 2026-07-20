package ru.yandex.practicum.analyzer.processor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.stats.avro.EventSimilarityAvro;
import ru.yandex.practicum.analyzer.config.KafkaProperties;
import ru.yandex.practicum.analyzer.model.EventSimilarity;
import ru.yandex.practicum.analyzer.repository.EventSimilarityRepository;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventSimilarityProcessor implements Runnable {
    private final KafkaProperties kafkaProperties;
    private final EventSimilarityRepository repository;

    @Override
    public void run() {
        Properties props = new Properties();
        var consumerConfig = kafkaProperties.getEventSimilarityConsumer();
        props.put("bootstrap.servers", consumerConfig.getBootstrapServers());
        props.put("group.id", consumerConfig.getGroupId());
        props.put("key.deserializer", consumerConfig.getKeyDeserializer());
        props.put("value.deserializer", consumerConfig.getValueDeserializer());
        props.put("enable.auto.commit", "false");

        try (KafkaConsumer<String, EventSimilarityAvro> consumer = new KafkaConsumer<>(props)) {
            consumer.subscribe(Collections.singletonList("stats.events-similarity.v1"));
            while (!Thread.currentThread().isInterrupted()) {
                ConsumerRecords<String, EventSimilarityAvro> records = consumer.poll(Duration.ofMillis(1000));
                for (ConsumerRecord<String, EventSimilarityAvro> record : records) {
                    EventSimilarityAvro avro = record.value();
                    log.info("Received similarity: eventA={}, eventB={}, score={}",
                            avro.getEventA(), avro.getEventB(), avro.getScore());
                    long first = Math.min(avro.getEventA(), avro.getEventB());
                    long second = Math.max(avro.getEventA(), avro.getEventB());

                    EventSimilarity existing = repository.findByEventPair(first, second);
                    EventSimilarity entity = existing == null ? new EventSimilarity() : existing;
                    entity.setEventA(first);
                    entity.setEventB(second);
                    entity.setScore(avro.getScore());
                    entity.setTimestamp(avro.getTimestamp().toEpochMilli());
                    repository.save(entity);
                }
                consumer.commitSync();
            }
        } catch (Exception e) {
            log.error("EventSimilarityProcessor error", e);
        }
    }
}