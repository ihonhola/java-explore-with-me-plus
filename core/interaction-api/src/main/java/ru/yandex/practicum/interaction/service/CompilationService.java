package ru.yandex.practicum.interaction.service;

import ru.yandex.practicum.interaction.dto.CompilationDto;
import ru.yandex.practicum.interaction.dto.NewCompilationDto;
import ru.yandex.practicum.interaction.dto.UpdateCompilationRequest;

import java.util.List;

public interface CompilationService {

    // Admin
    CompilationDto createCompilation(NewCompilationDto newCompilationDto);

    void deleteCompilation(Long compId);

    CompilationDto updateCompilation(Long compId, UpdateCompilationRequest request);

    // Public
    List<CompilationDto> getCompilations(Boolean pinned, int from, int size);

    CompilationDto getCompilationById(Long compId);
}