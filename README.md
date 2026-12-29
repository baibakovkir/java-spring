# In-Memory CRUD для постов

Учебное веб-приложение на Java Servlet API. Посты хранятся в памяти приложения.

## Требования

- Java 17 или новее
- Maven 3.8 или новее

## Сборка

Из корня проекта выполните:

```bash
mvn clean package
```

Команда создаст WAR-файл `target/java-spring-1.0-SNAPSHOT.war` и скачает WebApp Runner в `target/dependency/webapp-runner.jar`.

## Запуск

```bash
java -jar target/dependency/webapp-runner.jar target/java-spring-1.0-SNAPSHOT.war
```

После запуска приложение доступно по адресу `http://localhost:8080`.

## API

```text
GET    /api/posts       получить все посты
GET    /api/posts/{id}  получить пост по ID
POST   /api/posts       создать пост или обновить пост с указанным ID
PUT    /api/posts       обновить пост
DELETE /api/posts/{id}  удалить пост
```

Пример создания поста:

```bash
curl -X POST http://localhost:8080/api/posts \
  -H 'Content-Type: application/json' \
  -d '{"id":0,"content":"Первый пост"}'
```

Для обновления передайте существующий ID:

```bash
curl -X PUT http://localhost:8080/api/posts \
  -H 'Content-Type: application/json' \
  -d '{"id":1,"content":"Обновлённый текст"}'
```
