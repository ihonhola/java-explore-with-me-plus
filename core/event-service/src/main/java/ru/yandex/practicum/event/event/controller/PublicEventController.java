package ru.yandex.practicum.event.event.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.interaction.client.RequestFeignClient;
import ru.yandex.practicum.interaction.dto.EventFullDto;
import ru.yandex.practicum.interaction.dto.EventShortDto;
import ru.yandex.practicum.interaction.exception.ConditionsNotMetException;
import ru.yandex.practicum.interaction.service.EventService;
import ru.yandex.practicum.stat.client.AnalyzerGrpcClient;
import ru.yandex.practicum.stat.client.CollectorGrpcClient;
import stats.service.collector.UserAction;
import stats.service.dashboard.Recommendations;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/events")
@RequiredArgsConstructor
@Validated
@Slf4j
public class PublicEventController {

    private final EventService eventService;
    private final CollectorGrpcClient collectorGrpcClient;
    private final AnalyzerGrpcClient analyzerGrpcClient;
    private final RequestFeignClient requestFeignClient;

    @GetMapping
    public List<EventShortDto> getEvents(@RequestParam(required = false) String text,
                                         @RequestParam(required = false) List<Long> categories,
                                         @RequestParam(required = false) Boolean paid,
                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime rangeStart,
                                         @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime rangeEnd,
                                         @RequestParam(defaultValue = "false") Boolean onlyAvailable,
                                         @RequestParam(required = false) String sort,
                                         @RequestParam(defaultValue = "0") int from,
                                         @RequestParam(defaultValue = "10") int size,
                                         HttpServletRequest request) {
        log.info("GET /events - публичный поиск событий");
        return eventService.getPublicEvents(text, categories, paid, rangeStart,
                rangeEnd, onlyAvailable, sort, from, size, request);
    }

    @GetMapping("/{id}")
    public EventFullDto getEventById(@PathVariable @Positive Long id,
                                     @RequestHeader(value = "X-EWM-USER-ID", required = false) long userId,
                                     HttpServletRequest request) {
        log.info("GET /events/{} - получение события", id);

        // Отправка действия VIEW в Collector
        collectorGrpcClient.sendUserAction(userId, id, UserAction.ActionTypeProto.ACTION_VIEW, Instant.now());

        return eventService.getPublicEventById(id, request);
    }

    @GetMapping("/recommendations")
    public List<Recommendations.RecommendedEventProto> getRecommendations(@RequestHeader(value = "X-EWM-USER-ID",
            required = false) long userId) {
        return analyzerGrpcClient.getRecommendationsForUser(userId, 10);
    }

    @PutMapping("/{eventId}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void likeEvent(@RequestHeader(value = "X-EWM-USER-ID", required = false) long userId,
                          @PathVariable @Positive long eventId) {
        // Проверка, что пользователь посещал событие (имеет подтверждённую заявку)
        boolean attended = requestFeignClient.existsByEventIdAndRequesterIdAndStatus(
                eventId, userId, "CONFIRMED");
        if (!attended) {
            throw new ConditionsNotMetException("Пользователь не посещал данное событие");
        }
        // Отправка лайка в Collector
        collectorGrpcClient.sendUserAction(userId, eventId, UserAction.ActionTypeProto.ACTION_LIKE, Instant.now());
    }
}
