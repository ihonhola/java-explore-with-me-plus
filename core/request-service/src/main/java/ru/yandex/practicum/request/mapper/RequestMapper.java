package ru.yandex.practicum.request.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.yandex.practicum.interaction.dto.ParticipationRequestDto;
import ru.yandex.practicum.request.model.ParticipationRequest;
import ru.yandex.practicum.interaction.model.RequestStatus;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class RequestMapper {

    /*public static ParticipationRequestDto toDto(ParticipationRequest request) {
        if (request == null) return null;

        return ParticipationRequestDto.builder()
                .id(request.getId())
                .created(request.getCreated())
                .event(request.getEvent().getId().intValue())
                .requester(request.getRequester().getId())
                .status(request.getStatus())
                .build();
    }*/
    public static ParticipationRequestDto toDto(ParticipationRequest request) {
        if (request == null) return null;

        return ParticipationRequestDto.builder()
                .id(request.getId())
                .created(request.getCreated())
                .event(request.getEventId().intValue())
                .requester(request.getRequesterId().intValue())
                .status(request.getStatus())
                .build();
    }

    /*public static ParticipationRequest toNewRequest(Event event, User requester) {
        return ParticipationRequest.builder()
                .created(LocalDateTime.now())
                .event(event)
                .requester(requester)
                .status(RequestStatus.PENDING)
                .build();
    }*/
    public static ParticipationRequest toNewRequest(Long eventId, Long requesterId) {
        return ParticipationRequest.builder()
                .created(LocalDateTime.now())
                .eventId(eventId)
                .requesterId(requesterId)
                .status(RequestStatus.PENDING)
                .build();
    }
}
