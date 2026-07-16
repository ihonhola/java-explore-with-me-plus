package ru.yandex.practicum.interaction.client;

import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.interaction.dto.ParticipationRequestDto;

import java.util.Collections;
import java.util.List;

@Component
public class RequestFeignClientFallback implements FallbackFactory<RequestFeignClient> {
    @Override
    public RequestFeignClient create(Throwable cause) {
        return new RequestFeignClient() {
            @Override
            public Long countByEventIdAndStatus(Long eventId, String status) {
                return 0L;
            }

            @Override
            public List<ParticipationRequestDto> getRequestsByEventId(Long eventId) {
                return Collections.emptyList();
            }

            @Override
            public Boolean existsByEventIdAndRequesterIdAndStatus(Long eventId, Long requesterId, String status) {
                return false;  // если сервис упал, считаем что участник не ходил
            }
        };
    }
}