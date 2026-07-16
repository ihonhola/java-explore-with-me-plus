package ru.yandex.practicum.request.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.yandex.practicum.interaction.dto.ParticipationRequestDto;
import ru.yandex.practicum.interaction.model.RequestStatus;
import ru.yandex.practicum.request.mapper.RequestMapper;
import ru.yandex.practicum.request.repository.RequestRepository;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/internal/requests")
@RequiredArgsConstructor
public class InternalRequestController {

    private final RequestRepository requestRepository;

    @GetMapping("/count")
    public Long countByEventIdAndStatus(@RequestParam Long eventId, @RequestParam String status) {
        return requestRepository.countByEventIdAndStatus(eventId,
                RequestStatus.valueOf(status.toUpperCase()));
    }

    @GetMapping("/events/{eventId}")
    public List<ParticipationRequestDto> getRequestsByEventId(@PathVariable Long eventId) {
        return requestRepository.findAllByEventId(eventId).stream()
                .map(RequestMapper::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/exists")
    public Boolean existsByEventIdAndRequesterIdAndStatus(@RequestParam Long eventId,
                                                          @RequestParam Long requesterId,
                                                          @RequestParam String status) {
        return requestRepository.existsByEventIdAndRequesterIdAndStatus(eventId, requesterId,
                RequestStatus.valueOf(status.toUpperCase()));
    }


}