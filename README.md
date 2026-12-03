# Лабораторная работа №4

Проект скопирован из `lab3` и расширен без изменения исходной папки.

## Что добавлено

- Kafka-кластер из трёх брокеров в режиме KRaft;
- топики `order-events`, `file-events`, `notification-events`: по 3 партиции,
  фактор репликации 3;
- асинхронные события заказов и файлов;
- отдельный `notification-service`, который создаёт уведомления из Kafka;
- отдельный `file-service` для загрузки и скачивания файлов;
- S3-хранилище LocalStack для содержимого файлов;
- Clean Architecture для новых сервисов: `domain`, `application`, порты и адаптеры;
- PostgreSQL-базы `notification_db` и `file_db`, схемы создаёт Liquibase;
- общие OpenAPI/Swagger и маршруты через Gateway;
- проверка JWT и прав владельца в обоих новых сервисах.

Подробное разделение по слоям и поток событий описаны в
[`docs/clean-architecture.md`](docs/clean-architecture.md).

## Сервисы

| Сервис | Назначение | Внутренний порт |
| --- | --- | --- |
| `api-gateway` | единая внешняя точка входа и Swagger | 8080 |
| `user-service` | пользователи, BCrypt, вход и JWT | 8081 |
| `event-service` | события, места и резервирование | 8082 |
| `order-service` | заказы, билеты, Kafka producer | 8083 |
| `notification-service` | Kafka consumer и уведомления | 8084 |
| `file-service` | файлы, метаданные и Kafka producer | 8085 |
| `localstack` | локальное Amazon S3 API для содержимого файлов | 4566 |
| `config-server` | общая конфигурация | 8888 |
| `eureka-server` | регистрация сервисов | 8761 |

Порты прикладных сервисов не публикуются наружу. Все запросы идут через Gateway.

## Запуск

Нужны JDK 21 и запущенный Docker Desktop.

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Dockerfile'ы используют общий BuildKit-кэш Gradle. При первой сборке зависимости
скачиваются один раз, а следующие сервисы и повторные сборки берут их из кэша.
Не запускайте сборку с `--no-cache`, если нет отдельной причины очищать кэш.

После первого запуска доступны:

- API и Swagger: `http://localhost:8080/swagger-ui.html`;
- Eureka: `http://localhost:8761`;
- LocalStack S3: `http://localhost:4566`;
- health Gateway: `http://localhost:8080/actuator/health`.

Если остался старый volume PostgreSQL, новые базы не создадутся скриптом
инициализации. Для чистого учебного запуска удалите volumes и запустите проект
снова:

```powershell
docker compose down -v
docker compose up --build
```

Команда удаляет только Docker volumes этого Compose-проекта.

## Проверка Kafka

```powershell
docker compose exec kafka-1 kafka-topics `
  --bootstrap-server kafka-1:9092 --describe
```

В выводе у каждого топика должен быть `ReplicationFactor: 3`.

## Пример работы с файлами

Сначала получите JWT через `POST /api/auth/login`. Тестовый администратор из
миграции: `admin`, пароль `Poster123!`, роль `ADMIN`.

```powershell
$login = Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/auth/login `
  -ContentType application/json `
  -Body '{"userName":"admin","password":"Poster123!"}'
$headers = @{ Authorization = "Bearer $($login.accessToken)" }

$uploaded = Invoke-RestMethod -Method Post `
  -Uri http://localhost:8080/api/files `
  -Headers $headers `
  -Form @{ file = Get-Item .\poster.png }

Invoke-WebRequest -Method Get `
  -Uri "http://localhost:8080/api/files/$($uploaded.id)" `
  -Headers $headers `
  -OutFile downloaded-poster.png
```

После загрузки `file-service` отправляет событие в Kafka. Уведомление можно
получить через `GET /api/notifications`.

Содержимое сохраняется в bucket `poster-files` через официальный Amazon S3 API.
Метаданные файла хранятся отдельно в PostgreSQL (`file_db`). Для локального
запуска используется LocalStack, а endpoint и учётные данные задаются
переменными `S3_*`.

Проверить объекты в bucket можно командой:

```powershell
docker compose exec localstack awslocal s3 ls s3://poster-files
```

## Тесты

```powershell
.\gradlew.bat test jacocoTestReport jacocoTestCoverageVerification
```

Интеграционные тесты используют Testcontainers, поэтому Docker Engine должен
быть запущен. Ограничение размера страницы остаётся прежним: не более 50 записей.
