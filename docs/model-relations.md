# Архитектура и модель данных ReceiptBook

Документ описывает текущее состояние backend-кода в `src/main/java/hexletstd/mypet/receiptbook`.
Он отражает реализованные сущности, слои, безопасность и известные долги.

## Слои приложения

```text
HTTP
  │
  ▼
api/controller ──► service ──► repository ──► JPA / БД
  │                  │
  │                  ├── mapper (MapStruct)
  │                  ├── specification (фильтры)
  │                  └── security (BookAccess, CurrentUser)
  │
  ├── dto (запросы/ответы)
  └── handler (глобальные ошибки)
```

- Контроллеры не работают с сущностями напрямую: наружу отдаются только DTO.
- Сервисы принимают `User currentUser` для проверки видимости и прав.
- Репозитории — Spring Data JPA; для книг и рецептов используется `JpaSpecificationExecutor`.
- Мапперы: простые — интерфейсы, сложные (`BookMapper`, `RecipeMapper`) — абстрактные классы.
- `ReferenceMapper` превращает `id` в сущность через `EntityManager.find`.
- `JsonNullableMapper` помогает различать отсутствующее поле и `null` в PATCH.

## Модель данных

### Связи

```text
User 1 ─── 0..* Book        (author)
User 1 ─── 0..* Recipe      (author)
Book 1 ─── 0..* Recipe
Category 1 ─── 0..* Recipe
Book * ─── * Tag            через book_tags
Recipe * ─── * Tag          через recipe_tags
Recipe 1 ─── 0..* Step
Recipe 1 ─── 0..* RecipeIngredient * ─── 1 Ingredient
```

### Сущности

#### `User`

- `fullName`, `email` (уникальный), `passwordDigest`, `role`.
- `role`: `USER` / `ADMIN`.
- Реализует `UserDetails`: `getUsername()` = email, `getPassword()` = `passwordDigest`.
- `createdAt` / `updatedAt` заполняются JPA Auditing.
- Автор книг и рецептов; обратных коллекций нет.

#### `Book`

- `title` — обязателен.
- `description` — необязателен.
- `visibility`: `PRIVATE` / `PUBLIC`, по умолчанию `PRIVATE`.
- `author` — обязателен, назначается сервисом из текущего пользователя.
- `recipes` — пустой список, если рецептов нет.
- `tags` — many-to-many через `book_tags`.
- `@Version` — оптимистичная блокировка.
- `iconUrl` зарезервирован на будущее и пока не используется в DTO.

#### `Recipe`

- `title`, `time`, `bookId` — обязательны.
- `description`, `sources`, `portions`, `calories` — необязательны.
- `description` и `steps` необязательны: пользователь может вести шаги в описании.
- `portions` и `calories` — `Integer`, чтобы различать `0` и «не указано».
- `difficulty`, `cuisine` — по умолчанию `UNKNOWN`.
- `category` — nullable; `null` означает «Не указано».
- `tags` и `recipeIngredients` — пустые списки, если их нет.
- `author` — обязателен, назначается сервисом.
- `book` — обязателен (`optional = false`, `nullable = false`).
- `steps` и `recipeIngredients` — каскадное сохранение и `orphanRemoval`.
- `@Version` — оптимистичная блокировка.
- `rating` и `iconUrl` зарезервированы на будущее.

#### `Category`

- Справочник категорий блюд.
- Остаётся сущностью: в roadmap есть админ-CRUD категорий.
- В прототипе доступна только для чтения через `GET /api/categories`.
- `Recipe.category` nullable; `null` отображается как «Не указано».

#### `Tag`, `Ingredient`

- Общие справочники.
- `Tag.title` и `Ingredient.name` уникальны.
- Публичное чтение и создание авторизованными пользователями.

#### `Step`, `RecipeIngredient`

- Не имеют самостоятельных эндпоинтов.
- Вложены в рецепт.
- `Step.stepNumber` назначается сервисом по порядку списка.
- `RecipeIngredient` хранит `amount` и `unit`.

## DTO

Используется единая схема:

- `%Model%DTO` — ответ;
- `%Model%CreateDTO` — создание;
- `%Model%PatchDTO` — частичное обновление через `JsonNullable`;
- `%Model%ParamsDTO` — query-параметры списка;
- `UserAuthDTO` — логин;
- `TokenDTO` — JWT-ответ;
- `PageDTO<T>` — страница.

Основные DTO: `UserDTO`, `BookDTO`, `RecipeDTO`, `CategoryDTO`, `TagDTO`, `IngredientDTO`,
`StepDTO`, `RecipeIngredientDTO` и их Create/Patch-варианты.
`BookDTO`/`RecipeDTO` используют `@JsonInclude(NON_NULL)`: необязательные поля
с `null` не попадают в ответ, пустые коллекции остаются `[]`.

## Сервисы

- `UserService` — регистрация, профиль, обновление, проверка self/admin.
- `AdminBootstrapService` — создание администратора, если его ещё нет.
- `BookService` — CRUD, пагинация, фильтры, видимость, `recipeCount`.
- `RecipeService` — CRUD, вложенные шаги/ингредиенты, проверки категории/тегов/ингредиентов.
- `CategoryService` — только чтение.
- `TagService`, `IngredientService` — поиск и создание с проверкой дубликатов.

Все операции записи используют `@Transactional`; классы помечены `@Transactional(readOnly = true)`.

## Безопасность

- JWT RS256, access-токен на 1 час.
- Пароли — BCrypt.
- Роли в claim `roles`, префикс `ROLE_`.
- `SecurityConfig`: stateless, JWT resource server, публичные GET книг/рецептов/справочников,
  регистрация и логин, Swagger; остальное требует аутентификации.
- `CurrentUser` достаёт пользователя из `SecurityContext`.
- `AdminBootstrapService` + `LocalAdminInitializer` / `WebAdminInitializer`:
  - `local` — дефолтный `admin@admin.com` / `admin`;
  - `web` — обязательные `APP_ADMIN_EMAIL` / `APP_ADMIN_PASSWORD`, иначе старт падает;
  - `test` — bootstrap отключён.
- `OpenApiConfig` добавляет Bearer-схему для Swagger UI.
- `BookAccess`:
  - публичная книга читается всеми;
  - приватная чужая книга отвечает `404`;
  - запись/удаление — владелец или админ;
  - публичная чужая книга: чтение можно, запись — `403`.

## Ошибки

`GlobalExceptionsHandler` возвращает:

- `400` — валидация, некорректный JSON;
- `401` — неверный логин;
- `403` — нет прав;
- `404` — ресурс не найден/скрыт;
- `409` — дубликат или конфликт версий;
- `500` — непредвиденная ошибка.

## База данных и окружения

- `local` — H2 file в `${user.home}/.receiptbook/db/receiptbook`.
- `test` — H2 in-memory.
- `web` — PostgreSQL через переменные окружения.
- JWT-ключи — `.secrets/`, генерируются `generateJwtKeys`.
- Flyway пока не подключён; `web` использует `ddl-auto: update`.

## Тесты

- `ApiIntegrationTest` — H2, MockMvc: регистрация, логин, JWT, книги, рецепты, видимость, права,
  контракт обязательных/необязательных полей, PATCH-семантика, админ-независимые проверки.
- `ReceiptBookApplicationTests` — проверка контекста в профиле `test`.
- Testcontainers-конфигурация зарезервирована для будущих parity-тестов с PostgreSQL.

## Известные долги

- JWT `sub` пока email; планируется `user.id`.
- Нет `currentPassword` при смене email/пароля.
- Нет 400-обработчиков для `MethodArgumentTypeMismatchException`/`BindException`.
- Нет Flyway.
- N+1 при подсчёте рецептов и загрузке связей.
- Нет со-авторов, предложений изменений и форков.
