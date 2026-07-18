package ru.yandex.practicum.analyzer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import ru.yandex.practicum.analyzer.processor.EventSimilarityProcessor;
import ru.yandex.practicum.analyzer.processor.UserActionProcessor;

@SpringBootApplication
@EnableDiscoveryClient
@EnableJpaRepositories(basePackages = "ru.yandex.practicum.analyzer.repository")
@EntityScan(basePackages = "ru.yandex.practicum.analyzer.model")
public class AnalyzerApplication {

    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(AnalyzerApplication.class, args);

        // Запускаем обработчики Kafka
        UserActionProcessor userActionProcessor = context.getBean(UserActionProcessor.class);
        EventSimilarityProcessor similarityProcessor = context.getBean(EventSimilarityProcessor.class);

        Thread userActionThread = new Thread(userActionProcessor, "UserActionThread");
        userActionThread.start();

        Thread similarityThread = new Thread(similarityProcessor, "SimilarityThread");
        similarityThread.start();
    }
}