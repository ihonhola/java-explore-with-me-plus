package ru.yandex.practicum.aggregator.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.stereotype.Component;
import ru.practicum.ewm.stats.avro.ActionTypeAvro;
import ru.practicum.ewm.stats.avro.EventSimilarityAvro;
import ru.practicum.ewm.stats.avro.UserActionAvro;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SimilarityService {

    // userId -> (eventId -> maxWeight)
    private final Map<Long, Map<Long, Double>> userWeights = new HashMap<>();
    // eventId -> сумма максимальных весов
    private final Map<Long, Double> eventSumWeights = new HashMap<>();
    // firstEventId (min) -> (secondEventId (max) -> сумма min весов)
    private final Map<Long, Map<Long, Double>> pairMinSums = new HashMap<>();

    private final Producer<String, SpecificRecordBase> kafkaProducer;

    public void process(UserActionAvro action) {
        log.info("Processing user action: userId={}, eventId={}, type={}",
                action.getUserId(), action.getEventId(), action.getActionType());
        long userId = action.getUserId();
        long eventId = action.getEventId();
        double weight = mapWeight(action.getActionType());

        Map<Long, Double> userEvents = userWeights.computeIfAbsent(userId, k -> new HashMap<>());
        double oldWeight = userEvents.getOrDefault(eventId, 0.0);
        double newWeight = Math.max(oldWeight, weight);
        if (newWeight == oldWeight) return;

        // Обновляем максимальный вес пользователя для события
        userEvents.put(eventId, newWeight);

        // Обновляем сумму весов события
        double oldEventSum = eventSumWeights.getOrDefault(eventId, 0.0);
        eventSumWeights.put(eventId, oldEventSum + (newWeight - oldWeight));

        // Пересчитываем сходство с другими событиями, с которыми взаимодействовал пользователь
        for (Map.Entry<Long, Double> entry : userEvents.entrySet()) {
            long otherEventId = entry.getKey();
            if (otherEventId == eventId) continue;
            double otherWeight = entry.getValue();
            updateSimilarity(eventId, otherEventId, oldWeight, newWeight, otherWeight, action.getTimestamp());
        }
    }

    private double mapWeight(ActionTypeAvro type) {
        return switch (type) {
            case VIEW -> 0.4;
            case REGISTER -> 0.6;
            case LIKE -> 1.0;
        };
    }

    private void updateSimilarity(long eventA, long eventB, double oldWeightA, double newWeightA,
                                  double weightB, Instant timestamp) {
        long first = Math.min(eventA, eventB);
        long second = Math.max(eventA, eventB);

        double sumA = eventSumWeights.get(first);
        double sumB = eventSumWeights.get(second);
        if (sumA == 0 || sumB == 0) return;

        double oldMin = Math.min(oldWeightA, weightB);
        double newMin = Math.min(newWeightA, weightB);
        double deltaMin = newMin - oldMin;

        Map<Long, Double> inner = pairMinSums.computeIfAbsent(first, k -> new HashMap<>());
        double currentMinSum = inner.getOrDefault(second, 0.0);
        double updatedMinSum = currentMinSum + deltaMin;
        inner.put(second, updatedMinSum);

        double similarity = updatedMinSum / (sumA * sumB);

        EventSimilarityAvro similarityAvro = EventSimilarityAvro.newBuilder()
                .setEventA(first)
                .setEventB(second)
                .setScore(similarity)
                .setTimestamp(timestamp)
                .build();

        ProducerRecord<String, SpecificRecordBase> record =
                new ProducerRecord<>("stats.events-similarity.v1", similarityAvro);

        log.info("Sending similarity: eventA={}, eventB={}, score={}", first, second, similarity);
        kafkaProducer.send(record, (metadata, ex) -> {
            if (ex != null) {
                log.error("Failed to send similarity event", ex);
            }
        });
    }
}