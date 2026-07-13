# java-explore-with-me

Проект "ExploreWithMe" — микросервисное приложение для поиска и оценки событий, созданное в рамках дипломной работы.

## Архитектура

Приложение разделено на независимые микросервисы, взаимодействующие через REST API и синхронные вызовы по HTTP с использованием OpenFeign и Eureka.

### Сервисы

| Сервис               | Описание                                                   | Конфигурация БД         |
|----------------------|------------------------------------------------------------|-------------------------|
| **user-service**     | Управление пользователями (создание, получение, удаление)  | `jdbc:h2:mem:userdb`    |
| **event-service**    | Управление событиями, категориями и подборками             | `jdbc:h2:mem:eventdb`   |
| **request-service**  | Управление заявками на участие в событиях                  | `jdbc:h2:mem:requestdb` |
| **rating-service**   | Оценки событий (лайки/дизлайки, рейтинги)                  | `jdbc:h2:mem:ratingdb`  |
| **stats-server**     | Сервис статистики просмотров                               | `jdbc:h2:mem:stat`      |
| **gateway-server**   | API-шлюз, единая точка входа для клиентов                  | –                       |
| **config-server**    | Централизованное хранилище конфигураций                    | –                       |
| **discovery-server** | Eureka Service Discovery для динамического поиска сервисов | –                       |

Все пользовательские запросы поступают на **gateway-server** (порт 8080), который маршрутизирует их к нужному микросервису согласно путям, указанным в конфигурации `gateway-server/application.yaml` (Config Server). Сами сервисы запускаются на случайных портах (`server.port=0`) и регистрируются в Eureka.

### Взаимодействие между сервисами

Сервисы **не обращаются напрямую к базам данных друг друга**. Любое обращение к данным другого сервиса выполняется через Feign-клиенты, расположенные в модуле `interaction-api`. Клиенты находят целевой сервис по имени через Eureka (`lb://service-name`).

### Отказоустойчивость

В критических Feign-клиентах настроены Resilience4j CircuitBreaker и Retry (см. конфигурации сервисов). При недоступности сервиса-поставщика клиент быстро возвращает fallback-значение (например, `false`, `0`, пустой список), что предотвращает каскадные отказы.

## Внутренний API (Interaction API)

Все Feign-клиенты находятся в модуле `core/interaction-api` (пакет `ru.yandex.practicum.interaction.client`).

### UserFeignClient
- `GET /admin/users/{userId}` – получить пользователя по ID (используется в event-service для получения инициатора)
- `POST /admin/users` – создать пользователя
- `GET /admin/users?ids=...` – получить список пользователей
- `DELETE /admin/users/{userId}` – удалить пользователя

### EventFeignClient
- `GET /internal/events/{eventId}` – получить полную информацию о событии (используется в request-service и rating-service)

### RequestFeignClient
- `GET /internal/requests/count?eventId=...&status=...` – количество заявок с определённым статусом (используется в event-service)
- `GET /internal/requests/events/{eventId}` – список заявок на событие
- `GET /internal/requests/exists?eventId=...&requesterId=...&status=...` – проверка существования заявки (используется в rating-service для проверки посещения)

### StatsFeignClient
- `POST /hit` – сохранить информацию о просмотре
- `GET /stats?start=...&end=...&uris=...&unique=...` – получить статистику просмотров (используется в event-service)

Эти эндпоинты **не должны вызываться снаружи**; они доступны только внутри контура микросервисов благодаря маршрутизации через Gateway (пути `/internal/**` направляются в соответствующие сервисы).

## Внешний API

Спецификация публичного API, доступного через Gateway, соответствует Swagger-документации из группового проекта.  
1.	 https://raw.githubusercontent.com/yandex-praktikum/java-explore-with-me/main/ewm-stats-service-spec.json
2.	https://raw.githubusercontent.com/yandex-praktikum/java-explore-with-me/main/ewm-main-service-spec.json

## Дополнительная функциональность

**Feature: rating_events** (лайки/дизлайки, рейтинг мероприятий)

*Краткое описание:*

Получить рейтинги мероприятия **{eventId}**

*Команда:* 

```POSTMAN
GET /public/events/{eventId}/eventRating
```

**Возвращает данные в формате:**

```JSON
[
    {
    "eventId" : eventId,
    "like_count" : like_count,
    "dislike_count" : dislike_cont
    }
]
```

При выполнении команды необходимо учесть следующие условия:

1. Мероприятие **{eventId}** существуют. Иначе выбрасывается ошибка **NOT_FOUND**. (например *NotFoundException*)

##  5. Получить списка рейтинга пользователя

*Краткое описание:* 

Получить список оценок пользователя **{userId}**.

*Команда:* 

```POSTMAN
GET /public/events/{userId}/userRating?rating={rating}&from={from}&size={size}
```

**from={from}** необязателен и имеет значение по умолчанию *0*. Определяет сколько объектов надо пропустить перед выводом.

**size={size}** необязателен и имеет значение по умолчанию *10*. Определяет сколько объектов необходимо получить.

В зависимости от **rating={rating}** возможны следующие варианты:
    
1. **rating** = *like*

Получает список оценок *"like"* пользователя **{userId}**. Отсортированные в порядке убывания по времени

**Возвращает данные в формате:**

```JSON
[
    {
    "id" : id,
    "eventId" : eventId,
    "userId" : userId,
    "rating" : like,
    "timestamp" : timestamp
    },
    {
    "id" : id,
    "eventId" : eventId,
    "userId" : userId,
    "rating" : like,
    "timestamp" : timestamp
    },
    ...
]
```

2. **rating** = *dislike*

Получает список оценок *"dislike"* пользователя **{userId}**. Отсортированные в порядке убывания по времени

**Возвращает данные в формате:**

```JSON
[
    {
    "id" : id,
    "eventId" : eventId,
    "userId" : userId,
    "rating" : dislike,
    "timestamp" : timestamp
    },
    {
    "id" : id,
    "eventId" : eventId,
    "userId" : userId,
    "rating" : dislike,
    "timestamp" : timestamp
    },
    ...
]
```

3. **rating** не указан

Получает список всех оценок пользователя **{userId}**. Отсортированные в порядке убывания по времени

**Возвращает данные в формате:**

```JSON
[
    {
    "id" : id,
    "eventId" : eventId,
    "userId" : userId,
    "rating" : dislike,
    "timestamp" : timestamp
    },
    {
    "id" : id,
    "eventId" : eventId,
    "userId" : userId,
    "rating" : like,
    "timestamp" : timestamp
    },
    ...
]
```

При выполнении команды необходимо учесть следующие условия:

1. Пользователь **{userId}** существуют. Иначе выбрасывается ошибка **NOT_FOUND**. (например *NotFoundException*)

2. Необязательность параметров **{rating}**, **{from}**, **{size}**


Получить список мероприятий которым пользователи поставили наибольшую среднюю оценку **(сумма(*like) - сумма(dislike))**.

*Команда:* 
```POSTMAN
GET /public/events/rating?from={from}&size={size}&order={order} 
```

**from={from}** необязателен и имеет значение по умолчанию *0*. Определяет сколько объектов надо пропустить перед выводом.

**size={size}** необязателен и имеет значение по умолчанию *10*. Определяет сколько объектов необходимо получить.

**order={order}** используется для задания направления сортировки. По умолчанию используется *DESC*, сортировка по убыванию средней оценки. Так-же возможен вариант *ASC* - сортировка по возрастанию средней оценки.

**Возвращает данные в формате:**

```JSON
[
    {
    "eventId" : eventId,
    "rating_count" : rating_count
    },
    {
    "eventId" : eventId,
    "rating_count" : rating_count
    },
    ...
]
```

При выполнении команды необходимо учесть следующие условия:

1. Необязательность параметров **{from}**, **{size}**, **{order}** 

