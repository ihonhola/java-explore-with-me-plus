package ru.yandex.practicum.interaction.service;

import ru.yandex.practicum.interaction.dto.NewUserRequest;
import ru.yandex.practicum.interaction.dto.UserDto;

import java.util.List;

public interface UserService {

    UserDto saveUser(NewUserRequest request);

    List<UserDto> getUsers(List<Long> ids, Long from, Long size);

    void deleteUser(Integer id);

    UserDto getUserById(Long userId);
}
