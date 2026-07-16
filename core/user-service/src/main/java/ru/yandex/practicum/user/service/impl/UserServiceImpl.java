package ru.yandex.practicum.user.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.interaction.exception.AlreadyExistsException;
import ru.yandex.practicum.interaction.dto.NewUserRequest;
import ru.yandex.practicum.interaction.dto.UserDto;
import ru.yandex.practicum.interaction.exception.NotFoundException;
import ru.yandex.practicum.user.mapper.UserMapper;
import ru.yandex.practicum.user.model.User;
import ru.yandex.practicum.user.repository.UserRepository;
import ru.yandex.practicum.interaction.service.UserService;

import java.util.List;

@Service
@Slf4j
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Transactional
    public UserDto saveUser(NewUserRequest request) {
        log.info("Создание нового пользователя: {}", request);
        userEmailCheck(request);
        User user = UserMapper.toEntity(request);
        user = userRepository.save(user);
        log.info("Создан пользователь с id={}", user.getId());
        return UserMapper.toDto(user);
    }

    public List<UserDto> getUsers(List<Long> ids, Long from, Long size) {
        if (ids != null) {
            log.info("Получение списка пользователей с ids: {}", ids);
            List<UserDto> users = userRepository.getUsers(ids).stream()
                    .map(UserMapper::toDto)
                    .toList();
            log.info("Список по ids: {}", users);
            return users;

        } else {
            log.info("Получение списка из первых {} пользователей с позиции {}: ", size, from);
            List<UserDto> users = userRepository.getUsers(from, size).stream()
                    .map(UserMapper::toDto)
                    .toList();
            log.info("Список подряд: {}", users);
            return users;
        }
    }

    @Transactional
    public void deleteUser(Integer id) {
        log.info("Удаление пользователя с ID: {}", id);

        userRepository.deleteById(id);
    }

    private void userEmailCheck(NewUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AlreadyExistsException("Пользователь с адресом '" + request.getEmail() + "' уже существует");
        }
    }

    @Override
    public UserDto getUserById(Long userId) {
        log.info("Получение пользователя по id={}", userId);
        User user = userRepository.findById(userId.intValue())
                .orElseThrow(() -> new NotFoundException("Пользователь с id=" + userId + " не найден"));
        return UserMapper.toDto(user);
    }
}
