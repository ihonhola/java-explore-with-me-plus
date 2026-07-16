package ru.yandex.practicum.interaction.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import ru.yandex.practicum.interaction.dto.EventFullDto;

@FeignClient(name = "event-service")
public interface EventFeignClient {

    @GetMapping("/internal/events/{eventId}")
    EventFullDto getEventById(@PathVariable Long eventId);
}