# Демонстрация файлов, Kafka и проверки владельца

Swagger UI:

```text
http://localhost:8090/swagger-ui.html
```

## Что мы покажем

1. Войдём как `defense_user`.
2. Загрузим файл через `file-service`.
3. Проверим, что через Kafka появилось уведомление.
4. Скачаем файл от имени владельца.
5. Войдём как другой пользователь.
6. Попробуем скачать чужой файл и получим `403 Forbidden`.

> При переключении сервиса в Swagger может потребоваться снова нажать
> `Authorize` и вставить тот же JWT. Повторно выполнять login для этого не нужно.

---

## 1. Вход владельца файла

В верхнем списке Swagger выберите `user-service`.

Откройте:

```text
POST /api/auth/login
```

Нажмите `Try it out` и вставьте:

```json
{
  "userName": "defense_user",
  "password": "Defense123!"
}
```

Нажмите `Execute`.

Ожидаемый результат:

```text
200 OK
```

Скопируйте значение `accessToken`.

Нажмите `Authorize` в верхней части Swagger и вставьте токен. Если Swagger сам
добавляет префикс `Bearer`, вставляйте только значение токена.

---

## 2. Загрузка файла

В верхнем списке Swagger выберите `file-service`.

Если методы показываются без авторизации, нажмите `Authorize` и вставьте токен
`defense_user`.

Откройте:

```text
POST /api/files
```

Дальше:

1. Нажмите `Try it out`.
2. Нажмите `Choose File`.
3. Выберите небольшой файл, например:

   ```text
   C:\ITMO\HS\lab4\microservice-poster\README.md
   ```

4. Нажмите `Execute`.

Ожидаемый результат:

```text
201 Created
```

Пример ответа:

```json
{
  "id": "b24725bc-c3d1-49b3-a8eb-44e8e7fdd3fd",
  "ownerId": 31,
  "originalName": "README.md",
  "contentType": "text/markdown",
  "size": 4937,
  "createdAt": "2026-12-03T10:00:00Z"
}
```

Скопируйте значение поля `id`. Далее оно обозначается как `<FILE_ID>`.

```text
FILE_ID: __________________________________________
```

> В поле `ownerId` должно быть значение `31` — это идентификатор
> `defense_user`.

---

## 2.1. Проверка S3-хранилища

В отдельном окне PowerShell выполните:

```powershell
docker compose exec localstack awslocal s3 ls s3://poster-files
```

В списке должен быть объект, имя которого совпадает с `<FILE_ID>`. Содержимое
файла хранится в S3 bucket `poster-files`, а исходное имя, владелец, размер и
тип файла — в PostgreSQL.

---

## 3. Проверка Kafka через уведомление

После загрузки `file-service` публикует событие:

```text
FILE_UPLOADED
```

в Kafka-топик:

```text
file-events
```

`notification-service` читает событие и создаёт уведомление.

В верхнем списке Swagger выберите `notification-service`.

Нажмите `Authorize` и вставьте токен `defense_user`, если он не сохранился после
переключения сервиса.

Откройте:

```text
GET /api/notifications
```

Укажите:

```text
page = 0
size = 20
```

Нажмите `Execute`.

Ожидаемый результат:

```text
200 OK
```

В начале списка должно появиться уведомление:

```json
{
  "title": "Файл загружен",
  "message": "Загружен файл README.md",
  "read": false
}
```

Это подтверждает работу цепочки:

```text
file-service
    -> file-events
    -> Kafka
    -> notification-service
    -> notification_db
```

### Дополнительная проверка топика

В PowerShell можно выполнить:

```powershell
docker compose exec kafka-1 kafka-topics `
  --bootstrap-server kafka-1:9092 `
  --describe `
  --topic file-events
```

В выводе должны присутствовать:

```text
PartitionCount: 3
ReplicationFactor: 3
min.insync.replicas=2
```

---

## 4. Скачивание файла владельцем

Вернитесь в `file-service`.

Убедитесь, что в `Authorize` установлен токен `defense_user`.

Откройте:

```text
GET /api/files/{id}
```

Вставьте значение `<FILE_ID>`, которое получили после загрузки.

Нажмите `Execute`.

Ожидаемый результат:

```text
200 OK
```

Swagger предложит скачать файл. Содержимое должно совпадать с исходным файлом.

Что сказать преподавателю:

> `file-service` получает владельца из JWT. Владелец файла может скачать его,
> поэтому `defense_user` получает `200 OK`.

---

## 5. Вход под другим пользователем

Выберите `user-service`.

Снова выполните:

```text
POST /api/auth/login
```

Теперь используйте другого обычного пользователя:

```json
{
  "userName": "demo_user_01",
  "password": "Poster123!"
}
```

Нажмите `Execute` и скопируйте новый `accessToken`.

---

## 6. Попытка скачать чужой файл

Переключитесь на `file-service`.

1. Нажмите `Authorize`.
2. Если установлен старый токен, нажмите `Logout`.
3. Снова нажмите `Authorize`.
4. Вставьте токен `demo_user_01`.

Откройте:

```text
GET /api/files/{id}
```

Вставьте тот же `<FILE_ID>`, который был создан пользователем `defense_user`.

Нажмите `Execute`.

Ожидаемый результат:

```text
403 Forbidden
```

Пример тела ошибки:

```json
{
  "title": "Forbidden",
  "status": 403,
  "detail": "Нельзя скачать чужой файл"
}
```

Что сказать преподавателю:

> Пользователь не передаёт `ownerId` в запросе. `file-service` берёт текущего
> пользователя из подписанного JWT. Файл может скачать только его владелец или
> `SUPERVISOR`, поэтому `demo_user_01` получает `403 Forbidden`.

---

## Ожидаемые результаты

| Проверка | Ожидаемый результат |
| --- | --- |
| Login `defense_user` | `200 OK` |
| Загрузка файла | `201 Created` |
| Уведомление после загрузки | «Файл загружен» |
| Скачивание владельцем | `200 OK` |
| Login `demo_user_01` | `200 OK` |
| Скачивание чужого файла | `403 Forbidden` |

## Короткая последовательность

```text
Login defense_user
    -> POST /api/files
    -> GET /api/notifications
    -> GET /api/files/{id} = 200
    -> Login demo_user_01
    -> GET /api/files/{id} = 403
```
