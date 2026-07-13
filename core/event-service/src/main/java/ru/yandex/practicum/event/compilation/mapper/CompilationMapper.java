package ru.yandex.practicum.event.compilation.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import ru.yandex.practicum.interaction.dto.CompilationDto;
import ru.yandex.practicum.interaction.dto.NewCompilationDto;
import ru.yandex.practicum.interaction.dto.UpdateCompilationRequest;
import ru.yandex.practicum.event.model.Compilation;
import ru.yandex.practicum.interaction.dto.EventShortDto;
import ru.yandex.practicum.event.model.Event;

import java.util.Collections;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CompilationMapper {

    public static CompilationDto toDto(Compilation compilation, List<EventShortDto> eventShortDtos) {
        return CompilationDto.builder()
                .id(compilation.getId())
                .title(compilation.getTitle())
                .pinned(compilation.getPinned())
                .events(eventShortDtos != null ? eventShortDtos : Collections.emptyList())
                .build();
    }

    public static Compilation toEntity(NewCompilationDto newCompilationDto, List<Event> events) {
        return Compilation.builder()
                .title(newCompilationDto.getTitle())
                .pinned(newCompilationDto.getPinned() != null ? newCompilationDto.getPinned() : false)
                .events(events)
                .build();
    }

    public static void updateEntity(Compilation compilation, UpdateCompilationRequest request, List<Event> events) {
        if (request.getTitle() != null) {
            compilation.setTitle(request.getTitle());
        }
        if (request.getPinned() != null) {
            compilation.setPinned(request.getPinned());
        }
        if (events != null) {
            compilation.setEvents(events);
        }
    }
}