package ru.yandex.practicum.interaction.client;

import feign.FeignException;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import ru.yandex.practicum.interaction.dto.NewUserRequest;
import ru.yandex.practicum.interaction.dto.UserDto;
import ru.yandex.practicum.interaction.dto.UserShortDto;

import java.util.List;

@FeignClient(name = "user-service")
public interface UserFeignClient {

    @PostMapping("/admin/users")
    UserDto createUser(@RequestBody NewUserRequest request);

    @GetMapping("/admin/users")
    List<UserDto> getUsers(@RequestParam(name = "ids", required = false) List<Long> ids,
                           @RequestParam(name = "from", defaultValue = "0") Long from,
                           @RequestParam(name = "size", defaultValue = "10") Long size);

    @DeleteMapping("/admin/users/{userId}")
    void deleteUser(@PathVariable Long userId);

    /*default UserDto getUserById(Long userId) {
        List<UserDto> users = getUsers(List.of(userId), 0L, 1L);
        return users.isEmpty() ? null : users.get(0);
    }*/

    @GetMapping("/admin/users/{userId}")
    UserDto getUserById(@PathVariable Long userId);

    default boolean userExists(Long userId) {
        try {
            UserDto user = getUserById(userId);
            return user != null;
        } catch (FeignException.NotFound e) {
            return false;
        }
    }

    default UserShortDto getShortUserById(Long userId) {
        UserDto user = getUserById(userId);
        return user != null ? new UserShortDto(user.getId().longValue(), user.getName()) : null;
    }


}