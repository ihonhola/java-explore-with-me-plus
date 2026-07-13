package ru.yandex.practicum.interaction.service;

import ru.yandex.practicum.interaction.dto.EventRatingListDto;
import ru.yandex.practicum.interaction.dto.EventRatingRequestDto;
import ru.yandex.practicum.interaction.dto.EventRatingResponseDto;
import ru.yandex.practicum.interaction.dto.EventRatingStatsDto;
import ru.yandex.practicum.interaction.dto.EventRatingTopDto;

import java.util.List;

public interface RatingService {

    EventRatingResponseDto addLike(Long userId, Long eventId, EventRatingRequestDto dto);

    EventRatingResponseDto addDislike(Long userId, Long eventId, EventRatingRequestDto dto);

    void deleteRating(Long userId, Long eventId);

    EventRatingStatsDto getEventRatingStats(Long eventId);

    EventRatingListDto getUserRatings(Long userId, String rating, int from, int size);

    List<EventRatingTopDto> getTopRatedEvents(int from, int size, String order);
}