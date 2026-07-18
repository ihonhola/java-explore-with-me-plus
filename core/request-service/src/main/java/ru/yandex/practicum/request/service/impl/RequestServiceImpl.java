package ru.yandex.practicum.request.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.interaction.dto.UserDto;
import ru.yandex.practicum.interaction.dto.EventFullDto;
import ru.yandex.practicum.interaction.model.EventState;
import ru.yandex.practicum.interaction.exception.ConditionsNotMetException;
import ru.yandex.practicum.interaction.exception.ConflictException;
import ru.yandex.practicum.interaction.exception.NotFoundException;
import ru.yandex.practicum.interaction.dto.EventRequestStatusUpdateRequest;
import ru.yandex.practicum.interaction.dto.EventRequestStatusUpdateResult;
import ru.yandex.practicum.interaction.dto.ParticipationRequestDto;
import ru.yandex.practicum.interaction.client.EventFeignClient;
import ru.yandex.practicum.interaction.client.UserFeignClient;
import ru.yandex.practicum.request.mapper.RequestMapper;
import ru.yandex.practicum.request.model.ParticipationRequest;
import ru.yandex.practicum.interaction.model.RequestStatus;
import ru.yandex.practicum.interaction.service.RequestService;
import ru.yandex.practicum.request.repository.RequestRepository;
import ru.yandex.practicum.stat.client.CollectorGrpcClient;
import stats.service.collector.UserAction;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RequestServiceImpl implements RequestService {

    private final RequestRepository requestRepository;
    private final UserFeignClient userFeignClient;
    private final EventFeignClient eventFeignClient;
    private final CollectorGrpcClient collectorGrpcClient;

    @Override
    public List<ParticipationRequestDto> getUserRequests(Long userId) {
        log.info("Получение заявок пользователя с id: {}", userId);
        checkUserExists(userId);
        return requestRepository.findAllByRequesterId(userId).stream()
                .map(RequestMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ParticipationRequestDto createRequest(Long userId, Long eventId) {
        log.info("Создание заявки от пользователя {} на событие {}", userId, eventId);

        UserDto userDto = userFeignClient.getUserById(userId);
        if (userDto == null) {
            throw new NotFoundException("Пользователь с id=" + userId + " не найден");
        }

        // Проверка существования события через Feign
        EventFullDto eventDto = eventFeignClient.getEventById(eventId);
        if (eventDto == null) {
            throw new NotFoundException("Событие с id=" + eventId + " не найдено");
        }

        // Инициатор не может подать заявку на своё событие
        if (eventDto.getInitiator().getId().equals(userId)) {
            throw new ConflictException("Инициатор события не может добавить запрос на участие в своём событии");
        }

        // Событие должно быть опубликовано
        if (eventDto.getState() != EventState.PUBLISHED) {
            throw new ConflictException("Нельзя участвовать в неопубликованном событии");
        }

        // Проверка на существующую заявку
        requestRepository.findByEventIdAndRequesterId(eventId, userId)
                .ifPresent(r -> {
                    throw new ConflictException("Нельзя добавить повторный запрос на это событие");
                });

        // Проверка лимита участников
        if (eventDto.getParticipantLimit() > 0) {
            long confirmedCount = requestRepository.countByEventIdAndStatus(eventId, RequestStatus.CONFIRMED);
            if (confirmedCount >= eventDto.getParticipantLimit()) {
                throw new ConflictException("Достигнут лимит участников для события");
            }
        }

        // Создание заявки
        ParticipationRequest request = RequestMapper.toNewRequest(eventId, userId);


        // Если пре-модерация отключена, заявка сразу подтверждается
        if (!eventDto.getRequestModeration() || eventDto.getParticipantLimit() == 0) {
            request.setStatus(RequestStatus.CONFIRMED);
        }

        request = requestRepository.save(request);
        log.info("Заявка создана с id: {}", request.getId());

        collectorGrpcClient.sendUserAction(userId, eventId, UserAction.ActionTypeProto.ACTION_REGISTER, Instant.now());
        return RequestMapper.toDto(request);
    }

    @Override
    @Transactional
    public ParticipationRequestDto cancelRequest(Long userId, Integer requestId) {
        log.info("Отмена заявки {} пользователем {}", requestId, userId);

        ParticipationRequest request = requestRepository.findByIdAndRequesterId(requestId, userId)
                .orElseThrow(() -> new NotFoundException("Запрос с id=" + requestId +
                        " не найден или не принадлежит пользователю"));

        request.setStatus(RequestStatus.CANCELED);
        request = requestRepository.save(request);
        log.info("Заявка {} отменена", requestId);
        return RequestMapper.toDto(request);
    }

    private void checkUserExists(Long userId) {
        UserDto user = userFeignClient.getUserById(userId);
        if (user == null) {
            throw new NotFoundException("Пользователь с id=" + userId + " не найден");
        }
    }

    @Override
    public List<ParticipationRequestDto> getEventRequests(Long userId, Long eventId) {
        log.info("Получение заявок на событие {} для пользователя {}", eventId, userId);
        EventFullDto eventDto = eventFeignClient.getEventById(eventId);
        if (eventDto == null) {
            throw new NotFoundException("Событие с id=" + eventId + " не найдено");
        }
        if (!eventDto.getInitiator().getId().equals(userId)) {
            throw new ConditionsNotMetException("Пользователь не является инициатором события");
        }
        return requestRepository.findAllByEventId(eventId).stream()
                .map(RequestMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public EventRequestStatusUpdateResult updateEventRequestsStatus(Long userId, Long eventId,
                                                                    EventRequestStatusUpdateRequest updateRequest) {
        log.info("updateEventRequestsStatus: userId={}, eventId={}, requestIds={}",
                userId, eventId, updateRequest.getRequestIds());

        EventFullDto eventDto = eventFeignClient.getEventById(eventId);
        if (eventDto == null) {
            throw new NotFoundException("Событие с id=" + eventId + " не найдено");
        }
        log.info("Event initiator id = {}", eventDto.getInitiator().getId());
        if (!eventDto.getInitiator().getId().equals(userId)) {
            log.warn("Initiator mismatch: event initiator id = {}, userId = {}", eventDto.getInitiator().getId(), userId);
            throw new ConditionsNotMetException("Пользователь не является инициатором события");
        }

        List<Integer> requestIds = updateRequest.getRequestIds().stream()
                .map(Long::intValue)
                .collect(Collectors.toList());
        List<ParticipationRequest> requests = requestRepository.findAllByIdIn(requestIds);

        // Проверка принадлежности событию
        for (ParticipationRequest req : requests) {
            if (!req.getEventId().equals(eventId)) {
                throw new ConditionsNotMetException("Запрос с id=" + req.getId() + " не относится к событию " + eventId);
            }
        }

        RequestStatus newStatus = updateRequest.getStatus();
        List<ParticipationRequest> confirmed = new ArrayList<>();
        List<ParticipationRequest> rejected = new ArrayList<>();

        if (newStatus == RequestStatus.CONFIRMED) {
            long confirmedCount = requestRepository.countByEventIdAndStatus(eventId, RequestStatus.CONFIRMED);
            long limit = eventDto.getParticipantLimit();
            for (ParticipationRequest req : requests) {
                if (req.getStatus() != RequestStatus.PENDING) {
                    throw new ConditionsNotMetException("Нельзя подтвердить запрос, который не в статусе PENDING");
                }
                if (limit == 0 || confirmedCount < limit) {
                    req.setStatus(RequestStatus.CONFIRMED);
                    confirmed.add(req);
                    confirmedCount++;
                } else {
                    req.setStatus(RequestStatus.REJECTED);
                    rejected.add(req);
                    throw new ConflictException("Лимит участников достигнут");
                }
            }
        } else if (newStatus == RequestStatus.REJECTED) {
            for (ParticipationRequest req : requests) {
                if (req.getStatus() == RequestStatus.CONFIRMED) {
                    throw new ConflictException("Нельзя отменить принятую заявку");
                }
                if (req.getStatus() != RequestStatus.REJECTED) {
                    req.setStatus(RequestStatus.REJECTED);
                    rejected.add(req);
                } else {
                    rejected.add(req); // уже отклонён
                }
            }
        } else {
            throw new IllegalArgumentException("Недопустимый статус: " + newStatus);
        }

        requestRepository.saveAll(requests);
        log.info("Статусы заявок обновлены");

        return EventRequestStatusUpdateResult.builder()
                .confirmedRequests(confirmed.stream().map(RequestMapper::toDto).collect(Collectors.toList()))
                .rejectedRequests(rejected.stream().map(RequestMapper::toDto).collect(Collectors.toList()))
                .build();
    }
}
