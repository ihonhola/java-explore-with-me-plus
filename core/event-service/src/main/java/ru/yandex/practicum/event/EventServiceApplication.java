package ru.yandex.practicum.event;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;
import ru.yandex.practicum.stat.client.AnalyzerGrpcClient;
import ru.yandex.practicum.stat.client.CollectorGrpcClient;
import ru.yandex.practicum.stat.client.StatsClient;

@SpringBootApplication(scanBasePackages = {"ru.yandex.practicum.event", "ru.yandex.practicum.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "ru.yandex.practicum.interaction.client")
@Import({StatsClient.class, AnalyzerGrpcClient.class, CollectorGrpcClient.class})
public class EventServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EventServiceApplication.class, args);
    }
}
