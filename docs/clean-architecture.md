# Clean Architecture в лабораторной №4

Зависимости направлены к бизнес-логике, а не к Spring, Kafka или PostgreSQL.
Так устроены все микросервисы: `user-service`, `event-service`, `order-service`,
`file-service` и `notification-service`.

## Слои

- `domain` — обычные Java-модели без Spring и базы данных. Здесь живут учётная запись,
  уведомление пользователя, событие, место, резерв, файл и уведомление из Kafka.
- `application` — сценарии и порты `in`/`out`. Сценарий знает правила доступа,
  идемпотентность и порядок шагов. Он не открывает `EntityManager`, `DatabaseClient`,
  Feign-клиент или Kafka producer.
- `adapter/in` — REST-контроллеры и Kafka consumer.
- `adapter/out` — PostgreSQL (JPA или R2DBC), S3, Feign и Kafka producer.
- `config` — сборка Spring: безопасность, OpenAPI, клиенты, транзакции.

Сценарии зависят только от интерфейсов портов. Конкретная технология подключается
адаптером. Файлы хранятся через Amazon S3 API в LocalStack; реализацию можно
переключить на облачный Amazon S3 без изменения бизнес-правил.

Общие DTO сообщений лежат в `shared-contracts`. Ни один сервис не импортирует
Entity, Repository или внутренние классы другого сервиса.

## Поток событий

1. `order-service` публикует `ORDER_CREATED`, `ORDER_CONFIRMED` или
   `ORDER_CANCELLED` в `order-events`.
2. `file-service` публикует `FILE_UPLOADED` в `file-events`.
3. `notification-service` читает оба топика, идемпотентно сохраняет уведомление
   по `source_event_id` и публикует `NOTIFICATION_CREATED` в
   `notification-events`.

У всех топиков три партиции и фактор репликации 3. В кластере три Kafka-брокера,
`min.insync.replicas=2`, producers используют `acks=all` и идемпотентность.
Отмена заказа компенсирует резервы мест: это сага на событиях, без распределённой
транзакции.
