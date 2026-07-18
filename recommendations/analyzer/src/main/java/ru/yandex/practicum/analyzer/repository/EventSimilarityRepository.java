package ru.yandex.practicum.analyzer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.yandex.practicum.analyzer.model.EventSimilarity;
import java.util.List;

public interface EventSimilarityRepository extends JpaRepository<EventSimilarity, Long> {
    // Поиск всех записей сходства, где одно из полей равно eventId
    @Query("SELECT s FROM EventSimilarity s WHERE s.eventA = :eventId OR s.eventB = :eventId")
    List<EventSimilarity> findByEventId(Long eventId);

    // Поиск конкретной пары (с учетом упорядоченности)
    @Query("SELECT s FROM EventSimilarity s WHERE s.eventA = :first AND s.eventB = :second")
    EventSimilarity findByEventPair(Long first, Long second);
}