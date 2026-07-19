package ru.yandex.practicum.interaction.service;

import jakarta.servlet.http.HttpServletRequest;
import ru.yandex.practicum.interaction.dto.EventFullDto;
import ru.yandex.practicum.interaction.dto.EventShortDto;
import ru.yandex.practicum.interaction.dto.NewEventDto;
import ru.yandex.practicum.interaction.dto.UpdateEventAdminRequest;
import ru.yandex.practicum.interaction.dto.UpdateEventUserRequest;
import ru.yandex.practicum.interaction.model.EventState;
import stats.service.dashboard.Recommendations;

import java.time.LocalDateTime;
import java.util.List;

public interface EventService {

    // Приватные
    EventFullDto createEvent(Long userId, NewEventDto dto);

    List<EventShortDto> getUserEvents(Long userId, int from, int size);

    EventFullDto getUserEventById(Long userId, Long eventId);

    EventFullDto updateUserEvent(Long userId, Long eventId, UpdateEventUserRequest dto);

    // Публичные
    List<EventShortDto> getPublicEvents(String text, List<Long> categories, Boolean paid,
                                        LocalDateTime rangeStart, LocalDateTime rangeEnd,
                                        Boolean onlyAvailable, String sort, int from, int size,
                                        HttpServletRequest request);

    EventFullDto getPublicEventById(Long eventId, HttpServletRequest request);

    // Админские
    List<EventFullDto> getAdminEvents(List<Long> users, List<EventState> states, List<Long> categories,
                                      LocalDateTime rangeStart, LocalDateTime rangeEnd, int from, int size);

    EventFullDto updateAdminEvent(Long eventId, UpdateEventAdminRequest dto);

    EventFullDto getEventById(Long eventId);

    List<Recommendations.RecommendedEventProto> getRecommendations(long userId);
}
