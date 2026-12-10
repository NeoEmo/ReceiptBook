# ReceiptBook

Backend для книг рецептов: пользователи создают книги, добавляют рецепты с шагами и ингредиентами, используют общие теги и категории.

## Стек

- Java 25, Gradle 9.9.3
- Spring Boot 4.2.0 (Web MVC, Data JPA, Validation, Security)
- JWT (RS256) + BCrypt
- H2 для локального запуска и тестов, PostgreSQL для веба
- Lombok, MapStruct, Jackson

## Быстрый старт

```bash
# Windows
.\gradlew.bat generateJwtKeys
.\gradlew.bat bootRun

# Linux/macOS
./gradlew generateJwtKeys
./gradlew bootRun
```

`generateJwtKeys` создаёт пару RSA-ключей в `.secrets/`. Каталог добавлен в `.gitignore` и в репозиторий не попадает. `bootRun` и `test` вызывают эту задачу автоматически.

По умолчанию активен профиль `local`:

- API: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:<user.home>/.receiptbook/db/receiptbook;AUTO_SERVER=TRUE`

## Профили

| Профиль | База | Назначение |
|---|---|---|
| `local` (по умолчанию) | H2 file | локальная версия с сохранением данных |
| `test` | H2 in-memory | интеграционные тесты |
| `web` | PostgreSQL | серверный запуск |

Для `web` задаются переменные окружения:

```text
JDBC_DATABASE_URL
JDBC_DATABASE_USERNAME
JDBC_DATABASE_PASSWORD
JWT_PRIVATE_KEY_PATH   # например, /app/.secrets/jwt_private_key
JWT_PUBLIC_KEY_PATH    # например, /app/.secrets/jwt_public_key
```

Запуск: `.\gradlew.bat bootRun --args="--spring.profiles.active=web"`.

## Аутентификация

1. Регистрация:

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Иван","email":"ivan@example.com","password":"password123"}'
```

2. Логин:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"ivan@example.com","password":"password123"}'
```

Ответ содержит `token`. Дальше передаём его в заголовке:

```text
Authorization: Bearer <token>
```

## Эндпоинты

| Метод | Путь | Доступ |
|---|---|---|
| POST | `/api/users` | все |
| POST | `/api/auth/login` | все |
| GET | `/api/users/me` | авторизованный |
| PATCH | `/api/users/me` | авторизованный |
| GET | `/api/categories` | все |
| GET | `/api/tags?q=&limit=` | все |
| POST | `/api/tags` | авторизованный |
| GET | `/api/ingredients?q=&limit=` | все |
| POST | `/api/ingredients` | авторизованный |
| GET | `/api/books?page=&size=&sort=&q=&authorId=&tagId=` | все с учётом видимости |
| GET | `/api/books/{id}` | все с учётом видимости |
| POST | `/api/books` | авторизованный |
| PATCH | `/api/books/{id}` | владелец или админ |
| DELETE | `/api/books/{id}` | владелец или админ |
| GET | `/api/recipes?page=&size=&sort=&q=&bookId=&categoryId=&tagId=&difficulty=&cuisine=&authorId=` | все с учётом видимости |
| GET | `/api/recipes/{id}` | все с учётом видимости |
| POST | `/api/recipes` | авторизованный + доступ к книге |
| PATCH | `/api/recipes/{id}` | владелец книги или админ |
| DELETE | `/api/recipes/{id}` | владелец книги или админ |

Списки возвращаются в `PageDTO`: `items`, `page`, `size`, `total`, `totalPages`.

## Видимость и права

- `PRIVATE` — книга видна только автору и администратору.
- `PUBLIC` — книга доступна всем для чтения.
- Изменять и удалять книгу/рецепт может автор книги или администратор.
- Чужая приватная книга отвечает `404`, чтобы не раскрывать её существование.
- Запись в публичную чужую книгу отвечает `403`.

## Тесты

```bash
# Интеграционный тест API на H2 (без Docker)
.\gradlew.bat test --tests "hexletstd.mypet.receiptbook.api.ApiIntegrationTest"

# Все тесты (тест контекста использует Testcontainers и требует Docker)
.\gradlew.bat test
```

## Roadmap

- со-авторы с правами RWD;
- предложения изменений (pull request-подобный workflow);
- форки книг;
- Flyway-миграции;
- refresh-токены и отзыв сессий;
- админ-панель;
- OpenAPI/Swagger;
- отзывы, рейтинги, иконки и комментарии.
