package ru.yandex.practicum.analyzer.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.analyzer.model.EventSimilarity;
import ru.yandex.practicum.analyzer.model.UserAction;
import ru.yandex.practicum.analyzer.repository.EventSimilarityRepository;
import ru.yandex.practicum.analyzer.repository.UserActionRepository;
import stats.service.dashboard.Recommendations.RecommendedEventProto;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final EventSimilarityRepository similarityRepository;
    private final UserActionRepository userActionRepository;

    // Получить рекомендации для пользователя на основе предсказания оценок
    public List<RecommendedEventProto> getRecommendationsForUser(long userId, int maxResults) {
        // 1. Получить последние взаимодействия пользователя (ограничение N=5)
        List<UserAction> recentActions = userActionRepository.findByUserIdOrderByTimestampDesc(userId)
                .stream()
                .limit(5)
                .toList();

        if (recentActions.isEmpty()) return Collections.emptyList();

        Set<Long> interactedEventIds = recentActions.stream()
                .map(UserAction::getEventId)
                .collect(Collectors.toSet());

        // 2. Найти похожие события, с которыми пользователь не взаимодействовал
        Map<Long, Double> candidateScores = new HashMap<>();

        for (UserAction ua : recentActions) {
            List<EventSimilarity> similarities = similarityRepository.findByEventId(ua.getEventId());
            for (EventSimilarity sim : similarities) {
                long otherEventId = (sim.getEventA().equals(ua.getEventId())) ? sim.getEventB() : sim.getEventA();
                if (!interactedEventIds.contains(otherEventId)) {
                    // Сумма взвешенных оценок и сумма коэффициентов
                    candidateScores.merge(otherEventId, sim.getScore() * ua.getMaxWeight(), Double::sum);
                }
            }
        }

        // 3. Сортируем по убыванию score и выбираем maxResults
        return candidateScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(maxResults)
                .map(e -> RecommendedEventProto.newBuilder()
                        .setEventId(e.getKey())
                        .setScore(e.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    // Получить события, похожие на заданное, исключая те, с которыми пользователь уже взаимодействовал
    public List<RecommendedEventProto> getSimilarEvents(long eventId, long userId, int maxResults) {
        List<EventSimilarity> similarities = similarityRepository.findByEventId(eventId);

        // Получаем ID событий, с которыми пользователь взаимодействовал
        Set<Long> interacted = userActionRepository.findByUserIdOrderByTimestampDesc(userId)
                .stream()
                .map(UserAction::getEventId)
                .collect(Collectors.toSet());

        return similarities.stream()
                .map(sim -> {
                    long otherId = sim.getEventA().equals(eventId) ? sim.getEventB() : sim.getEventA();
                    return new AbstractMap.SimpleEntry<>(otherId, sim.getScore());
                })
                .filter(e -> !interacted.contains(e.getKey()))
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(maxResults)
                .map(e -> RecommendedEventProto.newBuilder()
                        .setEventId(e.getKey())
                        .setScore(e.getValue())
                        .build())
                .collect(Collectors.toList());
    }

    // Получить сумму максимальных весов действий для списка событий
    public List<RecommendedEventProto> getInteractionsCount(List<Long> eventIds) {
        return eventIds.stream()
                .map(id -> {
                    double sum = userActionRepository.findByEventIdOrderByTimestampDesc(id)
                            .stream()
                            .mapToDouble(UserAction::getMaxWeight)
                            .sum();
                    return RecommendedEventProto.newBuilder()
                            .setEventId(id)
                            .setScore(sum)
                            .build();
                })
                .collect(Collectors.toList());
    }
}