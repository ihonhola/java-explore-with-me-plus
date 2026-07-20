package ru.yandex.practicum.analyzer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.yandex.practicum.analyzer.model.UserAction;
import java.util.List;

public interface UserActionRepository extends JpaRepository<UserAction, Long> {
    List<UserAction> findByUserIdOrderByTimestampDesc(Long userId);

    UserAction findByUserIdAndEventId(Long userId, Long eventId);

    @Query("SELECT ua FROM UserAction ua WHERE ua.eventId = :eventId ORDER BY ua.timestamp DESC")
    List<UserAction> findByEventIdOrderByTimestampDesc(@Param("eventId") Long eventId);
}