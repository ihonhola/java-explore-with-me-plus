package ru.yandex.practicum.interaction.service;

import ru.yandex.practicum.interaction.dto.EventRequestStatusUpdateRequest;
import ru.yandex.practicum.interaction.dto.EventRequestStatusUpdateResult;
import ru.yandex.practicum.interaction.dto.ParticipationRequestDto;

import java.util.List;

public interface RequestService {
    List<ParticipationRequestDto> getUserRequests(Long userId);

    ParticipationRequestDto createRequest(Long userId, Long eventId);

    ParticipationRequestDto cancelRequest(Long userId, Integer requestId);

    List<ParticipationRequestDto> getEventRequests(Long userId, Long eventId);

    EventRequestStatusUpdateResult updateEventRequestsStatus(Long userId, Long eventId, EventRequestStatusUpdateRequest updateRequest);
}