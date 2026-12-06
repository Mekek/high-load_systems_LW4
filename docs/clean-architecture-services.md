# Четыре круга чистой архитектуры по сервисам

Документ раскладывает каждый микросервис по четырём кругам из «Чистой архитектуры» Роберта Мартина. Зависимости смотрят внутрь: сценарий не импортирует JSON-модель, строку таблицы и клиент Kafka. Адаптер не содержит правила «кому можно отменить заказ» или «когда увеличивать версию токена».

Круги:

1. **Сущности** — правила, которые не зависят от экрана, базы и фреймворка.
2. **Варианты использования** — порядок шагов конкретного сервиса и порты, через которые он говорит с внешним миром.
3. **Адаптеры интерфейсов** — перевод между внешним форматом и моделью сценария. Сюда входят HTTP, Kafka, JPA/R2DBC, S3 и Feign.
4. **Фреймворки и драйверы** — сборка Spring, безопасность, OpenAPI, пул соединений. Самих PostgreSQL и брокеров Kafka в репозитории нет: это процессы рядом с процессом.

Общие для всех сервисов типы, которые не являются фреймворком, лежат в `shared-contracts`: `ForbiddenException` (отказ по правилу сценария) и `PageResult` (страница без Spring Data). Контракты между сервисами (`UserDto`, `EventBriefDto`, `DomainEvent`, `Topics`) тоже там: один сервис не импортирует классы другого.

Ниже у каждой группы перечислены файлы и что они делают. Код приведён из одного файла группы, как образец границы.

---

## user-service

Учётные записи, пароли, JWT и локальные уведомления пользователя. Каталог уведомлений из Kafka живёт в отдельном `notification-service`.

### Сущности

| Файл | Что делает |
|---|---|
| `user/domain/UserAccount.java` | Учётная запись: профиль, роль, хеш пароля, флаги `enabled`/`locked`, версия токена. Умеет сменить профиль, статус и пароль и увеличить `tokenVersion`. `active()` — запись можно использовать, только если она включена и не заблокирована. |
| `user/domain/UserNotification.java` | Уведомление, которое пользователь читает в своём сервисе: заголовок, текст, признак прочтения. `withContent` собирает новую копию, не меняя исходную. |

Пример правила, которое не знает про HTTP и таблицу `users`:

```java
public UserAccount incrementTokenVersion() {
    return new UserAccount(id, userName, email, passwordHash, role, enabled, locked, tokenVersion + 1);
}

public boolean active() {
    return enabled && !locked;
}
```

Файл: `user-service/src/main/java/ifmo/poster/user/domain/UserAccount.java`.

### Варианты использования

| Файл | Что делает |
|---|---|
| `application/UserService.java` | Создание, список, правка профиля и статуса, смена пароля, удаление, очистка демо-данных. Не-админ не меняет себе роль. Версия токена растёт при смене имени, роли, реального статуса и пароля. Уникальность имени и email проверяется внутри транзакции. |
| `application/NotificationService.java` | Локальные уведомления пользователя: создать, прочитать список, изменить, удалить. Чужое уведомление не видно. Не-админ может сменить только признак прочтения. |
| `application/AuthService.java` | Вход, обновление пары токенов и выход. Refresh-токен одноразовый: повторное использование отклоняется. Проверяются версия токена, блокировка и отключение записи. |
| `application/JwtTokenService.java` | Собирает пару access/refresh. Это уже деталь подписи, но сценарий входа вызывает её как отдельный шаг и получает `IssuedTokens`, а не HTTP-ответ. |
| `application/NewAccount.java` | Вход создания пользователя: имя, почта, сырой пароль, роль. Не JSON-запись. |
| `application/IssuedTokens.java` | Результат входа: access, refresh, тип и время жизни. Контроллер сам собирает из этого `TokenResponse`. |
| `application/port/out/UserAccountRepository.java` | Порт хранилища учётных записей. Список возвращает `PageResult`, а не `Page` Spring Data. |
| `application/port/out/UserNotificationRepository.java` | Порт хранилища локальных уведомлений. |
| `application/port/out/PasswordHasher.java` | Порт хеширования пароля. Сценарий не знает, что это BCrypt. |
| `application/port/out/AccountAuthentication.java` | Порт проверки логина и пароля и загрузки записи по имени. |
| `application/port/out/RefreshTokenRevocations.java` | Порт журнала отозванных refresh-токенов. |
| `application/AuthenticationFailedException.java` | Ошибка входа и обновления токена. Её ловит веб-адаптер и отдаёт 401. |
| `application/UserMapper.java` | Перевод `UserAccount` в общий `UserDto` для других сервисов и нормализация email. HTTP-ответ `UserResponse` он не собирает. |

Правило версии токена сидит в сценарии, а не в контроллере и не в JPA:

```java
if (!actor.isAdmin() && role != user.role()) {
    throw new ForbiddenException("Пользователь не может менять собственную роль");
}
UserAccount updated = user.withProfile(userName, UserMapper.normalizeEmail(email), role);
if (!user.userName().equals(updated.userName()) || user.role() != updated.role()) {
    updated = updated.incrementTokenVersion();
}
return userAccounts.save(updated);
```

Файл: `user-service/src/main/java/ifmo/poster/user/application/UserService.java`.

### Адаптеры интерфейсов

Вход с HTTP:

| Файл | Что делает |
|---|---|
| `adapter/in/web/UserController.java` | `/api/users`. Из `CreateUserRequest` делает `NewAccount`, из `UserAccount` — `UserResponse`. |
| `adapter/in/web/AuthController.java` | `/api/auth/login`, `/refresh`, `/logout`. Передаёт строки логина и токена, наружу отдаёт `TokenResponse`. |
| `adapter/in/web/NotificationController.java` | `/api/notifications` этого сервиса. Переводит `UserNotification` в `NotificationResponse`. |
| `adapter/in/web/InternalUserController.java` | `/internal/users/{id}` для других сервисов. Отдаёт общий `UserDto`. |
| `adapter/in/web/JwksController.java` | Публичный набор ключей, которым остальные сервисы проверяют JWT. |
| `adapter/in/web/UserExceptionHandler.java` | Переводит `ForbiddenException`, отказ Spring Security, ошибку входа, «не найдено» и конфликт в HTTP-статусы. |
| `adapter/in/web/CreateUserRequest.java`, `BulkCreateUsersRequest.java`, `UpdateUserRequest.java`, `UpdateUserStatusRequest.java`, `ChangePasswordRequest.java`, `UserResponse.java` | Тела HTTP для пользователей. Сценарий их не импортирует. |
| `adapter/in/web/LoginRequest.java`, `RefreshTokenRequest.java`, `TokenResponse.java` | Тела HTTP для аутентификации. |
| `adapter/in/web/CreateNotificationRequest.java`, `UpdateNotificationRequest.java`, `NotificationResponse.java` | Тела HTTP для локальных уведомлений. |

Выход к базе и к механизмам безопасности:

| Файл | Что делает |
|---|---|
| `adapter/out/persistence/JpaUserAccountAdapter.java` | Реализует порт учётных записей. Переводит `UserAccount` в JPA-`User` и обратно. Очистка демо-данных — SQL `TRUNCATE`/`DELETE` только здесь. |
| `adapter/out/persistence/JpaUserNotificationAdapter.java` | То же для локальных уведомлений. |
| `adapter/out/persistence/JpaRefreshTokenRevocations.java` | Запись и проверка отозванных refresh-токенов. Повторная вставка из-за уникального ключа означает «токен уже использован». |
| `adapter/out/security/BcryptPasswordHasher.java` | BCrypt за портом `PasswordHasher`. |
| `adapter/out/security/SpringAccountAuthentication.java` | Проверка пароля через `AuthenticationManager`. |
| `adapter/out/persistence/User.java`, `Notification.java`, `RevokedRefreshToken.java` | Строки таблиц. Их видит только JPA-адаптер. |
| `adapter/out/persistence/UserRepository.java`, `NotificationRepository.java`, `RevokedRefreshTokenRepository.java` | Spring Data-репозитории. Это шлюз к таблицам, не сценарий. |
| `adapter/out/security/PosterUserDetails.java`, `PosterUserDetailsService.java`, `LocalUserStatusLookup.java` | Мост к Spring Security: из `UserAccount` собирается пользователь фильтра и проверка, что токен ещё не отозван сменой версии. |

Граница HTTP на создании пользователя:

```java
public Mono<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
    return userService.create(new NewAccount(
            request.userName(), request.email(), request.password(), request.role()
    )).map(UserController::toResponse);
}
```

Файл: `user-service/src/main/java/ifmo/poster/user/adapter/in/web/UserController.java`.

### Фреймворки и драйверы

| Файл | Что делает |
|---|---|
| `UserServiceApplication.java` | Точка входа Spring Boot. Это «главный компонент»: он подключает адаптеры к сценариям сканированием пакетов. |
| `config/SecurityConfig.java` | Цепочка фильтра, какие адреса открыты, как читается JWT. |
| `config/TransactionConfig.java` | `TransactionTemplate` для сценариев, которые выполняют несколько записей атомарно. |
| `config/OpenApiConfig.java` | Описание API. На правила не влияет. |

```java
@SpringBootApplication
public class UserServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(UserServiceApplication.class, args);
    }
}
```

Файл: `user-service/src/main/java/ifmo/poster/user/UserServiceApplication.java`.

---

## event-service

Каталог событий, теги, типы билетов, места, регистрации, лист ожидания и резерв мест. База — PostgreSQL через R2DBC.

### Сущности

| Файл | Что делает |
|---|---|
| `domain/Event.java` | Событие: название, описание, место, дата, статус (`PENDING` по умолчанию), причина блокировки. Без аннотаций валидации JSON и без `@Table`. |
| `domain/Tag.java` | Имя тега. |
| `domain/EventTag.java` | Связь события и тега. |
| `domain/TicketType.java` | Тип билета и цена. |
| `domain/Seat.java` | Место: ряд, номер, сектор, координаты, к какому резерву и билету привязано. |
| `domain/EventRegistration.java` | Регистрация пользователя на событие и её статус. |
| `domain/TicketWaitlist.java` | Запись в лист ожидания. |
| `domain/TicketReservation.java` | Резерв мест: публичный идентификатор, количество, цена, статус `ACTIVE`. |
| `domain/TicketReservationHold.java` | Одно удержание внутри резерва. |

```java
@Getter
@Setter
public class Event {
    private Long id;
    private String eventName;
    private String description;
    private String location;
    private LocalDateTime dateTime;
    private EventStatus status = EventStatus.PENDING;
    private String blockReason;
}
```

Файл: `event-service/src/main/java/ifmo/poster/event/domain/Event.java`.

### Варианты использования

Порт «внутрь» — контракт, который вызывает контроллер. Рядом класс, который этот контракт выполняет. Порт «наружу» — хранилище, которое реализует R2DBC-адаптер.

| Файл | Что делает |
|---|---|
| `application/port/in/EventUseCase.java` | Контракт каталога: создать, список курсором, изменить, модерация, удалить. |
| `application/EventService.java` | Правила видимости (не-модератор видит только `ACTIVE`), смена тегов, места по умолчанию на каждый тип билета, модерация только в `ACTIVE` или `BLOCKED`. |
| `application/NewEvent.java` | Команда создания: сущность события и имена тегов. |
| `application/EventDetails.java` | Результат чтения: событие и его теги. Не HTTP-ответ. |
| `application/port/in/RegistrationUseCase.java`, `RegistrationService.java` | Регистрация только на `ACTIVE`, без второй записи того же пользователя. Чужую регистрацию меняет только админ или владелец. |
| `application/port/in/WaitlistUseCase.java`, `WaitlistService.java` | Лист ожидания. Не-админ может перевести свою заявку только в `CANCELLED`. |
| `application/port/in/TagUseCase.java`, `TagService.java` | Теги и поиск-или-создание по имени. Второе нужно каталогу при сохранении события. |
| `application/port/in/TicketTypeUseCase.java`, `TicketTypeService.java` | Типы билетов, уникальность имени без учёта регистра. |
| `application/port/in/SeatUseCase.java`, `SeatService.java` | Страница мест. Сначала проверяет, что событие этому зрителю видно. |
| `application/port/in/ReservationUseCase.java`, `ReservationService.java` | Резерв только для `ACTIVE`, в пределах минимального и максимального количества. Отмена освобождает места. Нехватка мест — конфликт. |
| `application/port/out/EventRecords.java` | Хранение событий. |
| `application/port/out/EventTagRecords.java` | Связи событие–тег. |
| `application/port/out/TagRecords.java` | Теги. |
| `application/port/out/TicketTypeRecords.java` | Типы билетов. |
| `application/port/out/SeatRecords.java` | Места, в том числе свободные «для обновления» при резерве. |
| `application/port/out/RegistrationRecords.java` | Регистрации. |
| `application/port/out/WaitlistRecords.java` | Лист ожидания. |
| `application/port/out/ReservationRecords.java` | Резервы. |
| `application/port/out/ReservationHoldRecords.java` | Удержания резерва. |
| `application/port/out/CatalogMaintenance.java` | Полная очистка каталога. SQL остаётся в адаптере. |

Контракт, который видит контроллер. В нём нет `CreateEventRequest` и `EventResponse`:

```java
public interface EventUseCase {
    Mono<EventDetails> create(NewEvent command);
    Mono<EventDetails> getById(Long id, AuthenticatedUser actor);
    Mono<Event> getBriefById(Long id);
    Mono<EventDetails> update(Long id, Event draft, List<String> tagNames);
    Mono<EventDetails> moderate(Long id, EventStatus status, String blockReason);
    Mono<Void> delete(Long id);
}
```

Файл: `event-service/src/main/java/ifmo/poster/event/application/port/in/EventUseCase.java`.

### Адаптеры интерфейсов

Вход HTTP. Здесь же лежат бывшие классы пакета `dto` и мапперы: они описывают JSON и больше никуда не импортируются.

| Файл | Что делает |
|---|---|
| `adapter/in/web/EventController.java` | `/api/events`. `@Valid` проверяет JSON. В сценарий уходит `NewEvent` или черновик `Event`. Наружу — `EventResponse`, чтобы проверка видимости в `@PostAuthorize` видела `status()`. |
| `adapter/in/web/InternalEventController.java` | `/internal/events`. Краткое событие и резерв для `order-service`. Наружу идут общие контракты `EventBriefDto` и `TicketReservationDto`. |
| `adapter/in/web/RegistrationController.java` | `/api/registrations`. |
| `adapter/in/web/WaitlistController.java` | `/api/ticket-waitlist`. |
| `adapter/in/web/TagController.java` | `/api/tags`. |
| `adapter/in/web/TicketTypeController.java` | `/api/ticket-types`. |
| `adapter/in/web/SeatController.java` | `/api/events/{eventId}/seats`. Считает место свободным и кладёт это в `SeatResponse`. |
| `adapter/in/web/EventExceptionHandler.java` | 403, 404, 409 и 400 для каталога. |
| `adapter/in/web/EventMapper.java` | `CreateEventRequest` ↔ событие, `EventDetails` → `EventResponse`, событие → `EventBriefDto`. |
| `adapter/in/web/RegistrationMapper.java`, `WaitlistMapper.java`, `TagMapper.java`, `TicketTypeMapper.java`, `SeatMapper.java` | Тот же перевод для остальных ресурсов. |
| `CreateEventRequest.java`, `UpdateEventRequest.java`, `ModerateEventRequest.java`, `BulkCreateEventsRequest.java`, `EventResponse.java` | JSON событий. Ограничения длины и обязательности полей стоят здесь, на входе. |
| `CreateRegistrationRequest.java`, `UpdateRegistrationRequest.java`, `RegistrationResponse.java` | JSON регистраций. |
| `CreateWaitlistRequest.java`, `UpdateWaitlistRequest.java`, `WaitlistResponse.java` | JSON листа ожидания. |
| `CreateTagRequest.java`, `UpdateTagRequest.java`, `TagResponse.java` | JSON тегов. |
| `CreateTicketTypeRequest.java`, `UpdateTicketTypeRequest.java`, `TicketTypeResponse.java` | JSON типов билетов. |
| `SeatResponse.java` | JSON места. Создания места снаружи нет: места появляются вместе с событием. |

Выход к R2DBC:

| Файл | Что делает |
|---|---|
| `adapter/out/persistence/R2dbcEventRecords.java` | Порт событий. Копирует доменную модель в строку таблицы и обратно. |
| `R2dbcEventTagRecords.java`, `R2dbcTagRecords.java`, `R2dbcTicketTypeRecords.java`, `R2dbcSeatRecords.java`, `R2dbcRegistrationRecords.java`, `R2dbcWaitlistRecords.java`, `R2dbcReservationRecords.java` | То же для остальных агрегатов. Резерв и удержание делят один класс, потому что у них разные аргументы `save`. |
| `R2dbcCatalogMaintenance.java` | `TRUNCATE` каталога. |
| `PersistenceCopies.java` | Копирование одноимённых полей между доменом и строкой таблицы. |
| `EventRepository.java` и остальные `*Repository.java` в этом пакете | Интерфейсы Spring Data R2DBC. Запросы страниц и «свободные места для обновления» написаны здесь. |
| `entity/Event.java` и остальные классы `entity/` | Строки таблиц: `@Table`, `@Id`, `@Column`. |
| `*StatusReadConverter.java`, `*StatusWriteConverter.java` | Перевод enum статуса в строку колонки и обратно. |

Адаптер не отдаёт сценарию строку таблицы. Он копирует её в доменный `Event`:

```java
public Mono<Event> save(Event event) {
    var row = PersistenceCopies.copy(event, entity.Event::new);
    return PersistenceCopies.map(events.save(row), Event::new);
}
```

Файл: `event-service/src/main/java/ifmo/poster/event/adapter/out/persistence/R2dbcEventRecords.java`.

Контроллер на той же границе, со стороны входа:

```java
public Mono<EventResponse> create(@Valid @RequestBody CreateEventRequest request) {
    return events.create(EventMapper.toNewEvent(request)).map(EventMapper::toResponse);
}
```

### Фреймворки и драйверы

| Файл | Что делает |
|---|---|
| `EventServiceApplication.java` | Точка входа. |
| `config/R2dbcConfig.java` | Регистрирует конвертеры статусов в диалекте PostgreSQL. |
| `config/TransactionConfig.java` | Реактивные транзакции, которыми сценарий оборачивает создание события вместе с тегами и местами. |
| `config/SecurityConfig.java` | JWT и доступ к `/api` и `/internal`. |
| `config/OpenApiConfig.java` | Описание API. |
| `config/EventConfig.java`, `EventProperties.java` | Сколько мест создавать на тип билета и допустимый размер резерва. Это настройки, не правило каталога. |

```java
@Configuration
public class R2dbcConfig {
    @Bean
    public R2dbcCustomConversions r2dbcCustomConversions() {
        List<Converter<?, ?>> converters = new ArrayList<>();
        converters.add(new EventStatusReadConverter());
        converters.add(new EventStatusWriteConverter());
        converters.add(new RegistrationStatusReadConverter());
        converters.add(new RegistrationStatusWriteConverter());
        converters.add(new WaitlistStatusReadConverter());
        converters.add(new WaitlistStatusWriteConverter());
        return R2dbcCustomConversions.of(PostgresDialect.INSTANCE, converters);
    }
}
```

Файл: `event-service/src/main/java/ifmo/poster/event/config/R2dbcConfig.java`.

---

## order-service

Оформление заказа: проверить пользователя и событие, зарезервировать места, сохранить заказ, опубликовать событие в Kafka. Отмена компенсирует резервы. Это сага, не распределённая транзакция.

### Сущности

| Файл | Что делает |
|---|---|
| `domain/CustomerOrder.java` | Заказ, который видит сценарий: идентификатор, владелец, статус, время, позиции. |
| `domain/OrderLine.java` | Позиция: событие, тип билета, количество, цена, идентификатор резерва, билеты. |
| `domain/SoldTicket.java` | Билет внутри позиции. |
| `domain/OrderDraft.java` | Ещё не сохранённый заказ: чей и какие позиции. |
| `domain/OrderItemDraft.java` | Одна позиция черновика: событие, тип, количество. |

```java
public record CustomerOrder(
        Long id,
        Long userId,
        OrderStatus status,
        LocalDateTime createdAt,
        List<OrderLine> items
) {
}
```

Файл: `order-service/src/main/java/ifmo/poster/order/domain/CustomerOrder.java`.

### Варианты использования

| Файл | Что делает |
|---|---|
| `application/OrderService.java` | Создать заказ можно только себе, админ — кому угодно. Учётная запись должна быть активна. Сначала резервы, потом запись заказа; если запись упала, резервы компенсируются. Подтверждает только админ. Отмена: админ не проверяет активность владельца, владелец проверяет. После успешной отмены уходит событие в Kafka. |
| `application/TicketService.java` | Чтение билета и списка. Чужой билет не отдаётся. |
| `application/port/out/OrderStore.java` | Порт локальной базы заказов: создать ожидающий, подтвердить, отменить, список, идентификаторы резервов для отмены. |
| `application/port/out/TicketQuery.java` | Порт чтения билетов. |
| `application/port/out/OwnedTicket.java` | Билет вместе с идентификатором владельца, чтобы сценарий мог проверить доступ, не залезая в JPA. |
| `application/port/out/UserDirectory.java` | Порт «узнать пользователя». Сценарий не знает, что это Feign. |
| `application/port/out/EventCatalog.java` | Порт «прочитать событие, зарезервировать, отменить резерв». |
| `application/port/out/OrderEventPublisher.java` | Порт «заказ создан» и «статус изменился». |

Отмена не вызывает Kafka и Feign по именам классов. Она вызывает порты:

```java
public Mono<CustomerOrder> cancel(CustomerOrder order, AuthenticatedUser actor) {
    if (!actor.isAdmin() && !actor.owns(order.userId())) {
        return Mono.error(new ForbiddenException("Нельзя отменить чужой заказ"));
    }
    Mono<List<String>> reservationIds = actor.isAdmin()
            ? blocking(() -> persistenceService.reservationIdsForCancellation(order.id()))
            : userClientService.getById(order.userId()).flatMap(user -> {
                if (!user.isActive()) {
                    return Mono.error(new ForbiddenException(
                            "Учётная запись пользователя отключена или заблокирована"));
                }
                return blocking(() -> persistenceService.reservationIdsForCancellation(order.id()));
            });
    return reservationIds
            .flatMapMany(Flux::fromIterable)
            .concatMap(reservationId -> eventClientService.cancelReservation(reservationId)
                    .onErrorResume(error -> Mono.empty()))
            .then(blocking(() -> persistenceService.markCancelled(order.id())))
            .doOnNext(orderEventPublisher::orderStatusChanged);
}
```

Файл: `order-service/src/main/java/ifmo/poster/order/application/OrderService.java`. В репозитории ошибка отмены резерва ещё пишется в журнал; здесь оставлен сам порядок шагов.

### Адаптеры интерфейсов

| Файл | Что делает |
|---|---|
| `adapter/in/web/OrderController.java` | `/api/orders`. `CreateOrderRequest` → `OrderDraft`, `CustomerOrder` → `OrderResponse`. Заголовок `X-Total-Count` берётся из `PageResult`. |
| `adapter/in/web/TicketController.java` | `/api/tickets`. `SoldTicket` → `TicketResponse`. |
| `adapter/in/web/OrderExceptionHandler.java` | 403, 404, 409, 400 и 503, если соседний сервис недоступен. |
| `adapter/in/web/CreateOrderRequest.java`, `CreateOrderItemRequest.java`, `BulkCreateOrdersRequest.java`, `UpdateOrderStatusRequest.java`, `OrderResponse.java`, `OrderItemResponse.java`, `TicketResponse.java` | JSON заказов и билетов. Сценарий эти типы не импортирует. |
| `adapter/out/persistence/OrderPersistenceService.java` | JPA-реализация `OrderStore`. Здесь транзакция записи заказа и перевод строки таблицы в `CustomerOrder`. |
| `adapter/out/persistence/JpaTicketQuery.java` | JPA-реализация чтения билетов. |
| `adapter/out/persistence/OrderMapper.java` | Строка `Order` / `OrderItem` / `Ticket` → доменные `CustomerOrder`, `OrderLine`, `SoldTicket`. |
| `adapter/out/persistence/Order.java`, `OrderItem.java`, `Ticket.java` | Строки таблиц заказов. |
| `adapter/out/persistence/OrderRepository.java`, `OrderItemRepository.java`, `TicketRepository.java` | Spring Data JPA. |
| `adapter/out/client/UserClientService.java` | `UserDirectory` поверх Feign, с предохранителем. |
| `adapter/out/client/EventClientService.java` | `EventCatalog` поверх Feign. |
| `adapter/out/client/UserClient.java`, `EventClient.java` | Объявления Feign-вызовов. |
| `adapter/out/client/RemoteClientErrorDecoder.java`, `ClientFallbackSupport.java`, `ApplicationExceptions.java` | Чужой HTTP-ответ превращается либо в бизнес-ошибку, либо в отказ зависимости. Бизнес-ошибка не открывает предохранитель. |
| `adapter/out/kafka/KafkaOrderEventPublisher.java` | Пишет `ORDER_CREATED` и `ORDER_<статус>` в топик `order-events`. Ключ — идентификатор пользователя. |
| `adapter/out/kafka/NoOpOrderEventPublisher.java` | Пустая публикация, когда в тестах Kafka выключена. |
| `adapter/out/client/ServiceUnavailableException.java` | Соседний сервис не ответил. Это ошибка адаптера, её показывает обработчик HTTP. |

Порт базы, который реализует JPA-адаптер. В интерфейсе нет `EntityManager`:

```java
public interface OrderStore {
    CustomerOrder createPendingOrder(OrderDraft request, List<TicketReservationDto> reservations);
    CustomerOrder getById(Long id);
    PageResult<CustomerOrder> findAll(Long userId, int page, int size);
    CustomerOrder confirm(Long id);
    CustomerOrder markCancelled(Long id);
    List<String> reservationIdsForCancellation(Long orderId);
}
```

Файл: `order-service/src/main/java/ifmo/poster/order/application/port/out/OrderStore.java`.

### Фреймворки и драйверы

| Файл | Что делает |
|---|---|
| `OrderServiceApplication.java` | Точка входа. |
| `config/SecurityConfig.java` | JWT. |
| `config/RemoteClientsConfig.java`, `WebClientConfig.java`, `ClientsProperties.java` | Адреса user-service и event-service, таймауты. |
| `config/ResilienceConfig.java` | Предохранитель и повтор. `ApplicationException` не считается поломкой зависимости. |
| `config/OpenApiConfig.java` | Описание API. |

```java
private void configureCircuitBreaker(CircuitBreakerConfig.Builder builder) {
    builder.ignoreExceptions(ApplicationException.class)
            .recordException(ApplicationExceptions::isFailure);
}
```

Файл: `order-service/src/main/java/ifmo/poster/order/config/ResilienceConfig.java`. Пороги числа ошибок задаёт конфигурация Resilience4j. Этот класс только отделяет отказ по правилу от поломки сети.

---

## file-service

Загрузка и скачивание файла. Метаданные — в PostgreSQL, байты — в S3 (в стенде это LocalStack). После сохранения публикуется `FILE_UPLOADED`.

### Сущности

| Файл | Что делает |
|---|---|
| `domain/StoredFile.java` | Карточка файла: идентификатор, владелец, исходное имя, тип содержимого, размер, время. |
| `domain/FileContent.java` | Карточка вместе с байтами. Нужна скачиванию. |

```java
public record StoredFile(
        UUID id,
        Long ownerId,
        String originalName,
        String contentType,
        long size,
        Instant createdAt
) {
}
```

Файл: `file-service/src/main/java/ifmo/poster/file/domain/StoredFile.java`.

### Варианты использования

| Файл | Что делает |
|---|---|
| `application/port/in/FileUseCase.java` | Два сценария: загрузить и скачать. |
| `application/FileApplicationService.java` | Проверяет размер, сохраняет байты, потом карточку. Чужой файл скачивает только админ. После успешной загрузки просит порт опубликовать событие. |
| `application/port/out/BinaryStorage.java` | Порт «положить и прочитать байты». Реализация может быть S3 или другая. |
| `application/port/out/FileMetadataRepository.java` | Порт карточки файла. |
| `application/port/out/FileEventPublisher.java` | Порт «файл загружен». |

```java
public interface FileUseCase {
    StoredFile upload(Long ownerId, String originalName, String contentType, byte[] bytes);
    FileContent download(UUID id, Long actorId, boolean admin);
}
```

Файл: `file-service/src/main/java/ifmo/poster/file/application/port/in/FileUseCase.java`.

### Адаптеры интерфейсов

| Файл | Что делает |
|---|---|
| `adapter/in/web/FileController.java` | `POST /api/files` читает multipart в байты и вызывает `FileUseCase`. `GET` отдаёт байты как файл. `FileResponse` собирается здесь. |
| `adapter/in/web/FileResponse.java` | JSON карточки, без байтов. |
| `adapter/in/web/FileExceptionHandler.java` | 404, 403 и 400, в том числе если тело больше лимита. |
| `adapter/out/storage/S3BinaryStorageAdapter.java` | `BinaryStorage` через Amazon S3 API. Бакет и endpoint приходят снаружи. |
| `adapter/out/persistence/JpaFileMetadataAdapter.java` | Карточка ↔ строка таблицы. |
| `adapter/out/persistence/FileMetadataEntity.java` | Строка таблицы файлов. |
| `adapter/out/persistence/SpringDataFileRepository.java` | Spring Data для этой таблицы. |
| `adapter/out/kafka/KafkaFileEventPublisher.java` | `FILE_UPLOADED` в топик `file-events`. Ключ — владелец. |

Контроллер не решает, можно ли скачать файл. Он только достаёт байты из multipart и просит сценарий:

```java
return DataBufferUtils.join(file.content(), BUFFER_LIMIT)
        .map(buffer -> {
            byte[] bytes = new byte[buffer.readableByteCount()];
            buffer.read(bytes);
            DataBufferUtils.release(buffer);
            return bytes;
        })
        .flatMap(bytes -> Mono.fromCallable(() -> FileResponse.from(
                useCase.upload(actor.id(), file.filename(), contentType, bytes))));
```

Файл: `file-service/src/main/java/ifmo/poster/file/adapter/in/web/FileController.java`.

### Фреймворки и драйверы

| Файл | Что делает |
|---|---|
| `FileServiceApplication.java` | Точка входа. |
| `config/S3StorageConfig.java` | Собирает клиент S3 из настроек. |
| `config/S3StorageProperties.java` | Бакет, регион, endpoint, ключи, path-style. Значения приходят из окружения. |
| `config/SecurityConfig.java` | JWT. |
| `config/OpenApiConfig.java` | Описание API. |

```java
@SpringBootApplication
public class FileServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(FileServiceApplication.class, args);
    }
}
```

Файл: `file-service/src/main/java/ifmo/poster/file/FileServiceApplication.java`.

Сам LocalStack и бакет — не Java-классы. Их поднимает `docker-compose`, бакет создаёт `docker/localstack/init-s3.sh`.

---

## notification-service

Читает `order-events` и `file-events`, один раз сохраняет уведомление и публикует `NOTIFICATION_CREATED`. Повтор того же `eventId` игнорируется.

### Сущности

| Файл | Что делает |
|---|---|
| `domain/Notification.java` | Уведомление из шины: источник (`sourceEventId`), пользователь, заголовок, текст, прочтение. `markRead()` возвращает прочитанную копию. |

```java
public Notification markRead() {
    return new Notification(id, sourceEventId, userId, title, message, true, createdAt);
}
```

Файл: `notification-service/src/main/java/ifmo/poster/notification/domain/Notification.java`.

### Варианты использования

| Файл | Что делает |
|---|---|
| `application/port/in/NotificationUseCase.java` | Принять событие шины, прочитать одно и список, посчитать, отметить прочитанным. |
| `application/NotificationApplicationService.java` | `accept`: пустой пользователь или уже виденный `sourceEventId` пропускаются. Чужое уведомление не отдаётся. |
| `application/port/out/NotificationRepository.java` | Порт хранения. Метод «найти по идентификатору исходного события» нужен идемпотентности. |
| `application/port/out/NotificationEventPublisher.java` | Порт публикации `NOTIFICATION_CREATED`. |

```java
public interface NotificationUseCase {
    void accept(DomainEvent event);
    Notification get(Long id, Long actorId, boolean admin);
    List<Notification> findAll(Long actorId, boolean admin, Long userId, int page, int size);
    long count(Long actorId, boolean admin, Long userId);
    Notification markRead(Long id, Long actorId, boolean admin);
}
```

Файл: `notification-service/src/main/java/ifmo/poster/notification/application/port/in/NotificationUseCase.java`.

`DomainEvent` здесь — общий контракт сообщения, а не класс Spring Kafka и не JSON контроллера.

### Адаптеры интерфейсов

| Файл | Что делает |
|---|---|
| `adapter/in/kafka/NotificationEventListener.java` | Слушает `order-events` и `file-events` и передаёт `DomainEvent` в сценарий. Сам не решает, дубликат это или нет. |
| `adapter/in/web/NotificationController.java` | HTTP-список и отметка прочитанным. Собирает `NotificationResponse`. |
| `adapter/in/web/NotificationResponse.java` | JSON уведомления. |
| `adapter/in/web/NotificationExceptionHandler.java` | 403, 404, 400. |
| `adapter/out/persistence/JpaNotificationAdapter.java` | Доменное уведомление ↔ строка таблицы. Страницу Spring Data наружу не выпускает. |
| `adapter/out/persistence/NotificationEntity.java` | Строка таблицы `notification_db`. |
| `adapter/out/persistence/SpringDataNotificationRepository.java` | Spring Data. |
| `adapter/out/kafka/KafkaNotificationEventPublisher.java` | Пишет `NOTIFICATION_CREATED` в `notification-events`. |

Слушатель — скромный адаптер. Правило «уже сохраняли» живёт в сценарии:

```java
@KafkaListener(topics = {Topics.ORDER_EVENTS, Topics.FILE_EVENTS})
public void onEvent(DomainEvent event) {
    useCase.accept(event);
}
```

Файл: `notification-service/src/main/java/ifmo/poster/notification/adapter/in/kafka/NotificationEventListener.java`.

### Фреймворки и драйверы

| Файл | Что делает |
|---|---|
| `NotificationServiceApplication.java` | Точка входа. Включает слушатель Kafka. |
| `config/SecurityConfig.java` | JWT на HTTP-методах. Слушатель шины ходит не через этот фильтр. |
| `config/OpenApiConfig.java` | Описание API. Группа, смещение и `acks=all` задаются в `config-repo` и `docker-compose`, не в сценарии. |

```java
@SpringBootApplication
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
```

Файл: `notification-service/src/main/java/ifmo/poster/notification/NotificationServiceApplication.java`.

---

## Общий вид каталогов

У всех пяти сервисов исходники лежат в одних и тех же четырёх каталогах: `domain`, `application`, `adapter`, `config`. Рядом с ними только класс запуска `*Application`. Отдельных пакетов `dto`, `entity`, `repository`, `client`, `mapper` и `security` больше нет: JSON живёт во входном веб-адаптере, строки таблиц и Spring Data — в `adapter/out/persistence`, Feign — в `adapter/out/client`, мост к Spring Security — в `adapter/out/security`.

`JwtTokenService` остаётся в `application`, потому что сценарий входа вызывает его напрямую и получает `IssuedTokens`. Подпись токена при этом по-прежнему деталь Nimbus.
