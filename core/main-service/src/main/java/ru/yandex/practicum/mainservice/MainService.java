package ru.yandex.practicum.mainservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "ru.yandex.practicum")
@EnableJpaRepositories
@EntityScan(basePackages = "ru.yandex.practicum.interaction.model")
@EnableFeignClients(basePackages = {"ru.yandex.practicum.stat.client", "ru.yandex.practicum.interaction.client"})
@EnableDiscoveryClient
public class MainService {
    public static void main(String[] args) {
        SpringApplication.run(MainService.class, args);
    }
}