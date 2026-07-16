package ru.yandex.practicum.interaction.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import ru.yandex.practicum.interaction.dto.ParticipationRequestDto;
import java.util.List;

@FeignClient(name = "request-service", fallbackFactory = RequestFeignClientFallback.class)
public interface RequestFeignClient {

    @GetMapping("/internal/requests/count")
    Long countByEventIdAndStatus(@RequestParam("eventId") Long eventId,
                                 @RequestParam("status") String status);

    @GetMapping("/internal/requests/events/{eventId}")
    List<ParticipationRequestDto> getRequestsByEventId(@PathVariable Long eventId);

    @GetMapping("/internal/requests/exists")
    Boolean existsByEventIdAndRequesterIdAndStatus(@RequestParam("eventId") Long eventId,
                                                   @RequestParam("requesterId") Long requesterId,
                                                   @RequestParam("status") String status);
}