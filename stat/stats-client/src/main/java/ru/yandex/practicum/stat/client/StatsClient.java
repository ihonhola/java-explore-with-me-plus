package ru.yandex.practicum.stat.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.stat.dto.EndpointHitDto;
import ru.yandex.practicum.stat.dto.ViewStatsDto;
import ru.yandex.practicum.interaction.client.StatsFeignClient;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class StatsClient {

    private final StatsFeignClient statsFeignClient;

    public EndpointHitDto hit(EndpointHitDto hit) {
        log.debug("Sending hit via Feign: {}", hit);
        return statsFeignClient.hit(hit);
    }

    public List<ViewStatsDto> getStats(LocalDateTime start, LocalDateTime end,
                                       List<String> uris, Boolean unique) {
        log.debug("Getting stats via Feign: start={}, end={}, uris={}, unique={}", start, end, uris, unique);
        return statsFeignClient.getStats(start, end, uris, unique);
    }
}