# Clean Architecture в лабораторной №4

Зависимости направлены к бизнес-логике, а не к Spring, Kafka или PostgreSQL.

## Новые сервисы

`file-service` и `notification-service` разделены на четыре части:

- `domain` — обычные Java-модели без Spring и базы данных;
- `application` — сценарии работы и порты `in`/`out`;
- `adapter/in` — REST-контроллеры и Kafka consumer;
- `adapter/out` — PostgreSQL, S3 и Kafka producer.

Сценарии знают только интерфейсы портов. Конкретные технологии подключаются
через адаптеры. Файлы хранятся через Amazon S3 API в LocalStack; реализацию можно
переключить на облачный Amazon S3 без изменения бизнес-правил.

## Сервисы из прошлых работ

Старые сервисы сохраняют проверенное разделение `controller` → `service` →
`repository`. Новое взаимодействие заказа с Kafka также сделано через выходной
порт `OrderEventPublisher`; реализация находится в `adapter/out/kafka`.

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
