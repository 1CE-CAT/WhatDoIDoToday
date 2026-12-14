# What do I do today (NauJava)

Веб-приложение для управления задачами (**To-Do List**): создание и редактирование задач, смена статусов, установка сроков выполнения, фоновые оповещения о дедлайнах и асинхронное формирование отчётов.

---

## Технологический стек

* **Язык и платформа:** Java 21, Spring Boot 4.1.1
* **База данных и доступ к данным:** PostgreSQL, Spring Data JPA, Hibernate, JPA Criteria API
* **Безопасность:** Spring Security (Form Login для веб-интерфейса, HTTP Basic Auth для REST API, BCrypt)
* **Веб-интерфейс и API:** Thymeleaf, Spring Web MVC, Spring Data REST, Springdoc OpenAPI (Swagger UI), Spring Boot Actuator
* **Тестирование:** JUnit 5, Mockito, Spring MockMvc, Selenium WebDriver
* **Контейнеризация:** Docker, Docker Compose

---

## Основной функционал

* **Пользователи и роли:** регистрация (`/registration`), вход и выход из системы (`/login`, `/logout`), разграничение прав доступа для ролей `USER` и `ADMIN`, просмотр списка пользователей и управление их блокировкой администратором (`/admin/users`).
* **Управление задачами:** создание, редактирование и удаление задач, изменение статусов (`NEW`, `IN_PROGRESS`, `DONE`), фильтрация по статусу и сортировка по сроку выполнения (дедлайну).
* **Оповещения о дедлайнах:** фоновый планировщик (`DeadlineNotificationScheduler`) периодически проверяет задачи с включёнными напоминаниями и формирует уведомления при приближении или просрочке дедлайна.
* **Асинхронные отчёты:** запуск фонового формирования HTML-отчёта со статистикой пользователей и списком задач (`/api/reports`).

---

## Архитектура и структура проекта

```text
NauJava/
├── Dockerfile              # Multi-stage сборка Docker-образа приложения
├── docker-compose.yml      # Оркестрация контейнеров приложения и PostgreSQL
├── pom.xml                 # Конфигурация сборки и зависимостей Maven
└── src/
    ├── main/
    │   ├── java/ru/maks/NauJava/
    │   │   ├── config/     # Конфигурация Spring Security и инициализация администратора (DataInitializer)
    │   │   ├── dao/        # Репозитории Spring Data JPA и кастомные запросы на JPA Criteria API
    │   │   ├── entity/     # JPA-сущности (User, Task, Category, Tag, Comment, Notification, Report) и enum-статусы
    │   │   ├── service/    # Бизнес-логика, транзакции, планировщик уведомлений и генерация отчётов
    │   │   └── web/        # MVC-контроллеры (Thymeleaf), REST-контроллеры и глобальный обработчик исключений
    │   └── resources/
    │       ├── templates/  # HTML-шаблоны Thymeleaf (login, registration, task, admin)
    │       └── application.properties
    └── test/
        └── java/ru/maks/NauJava/  # Модульные, интеграционные, веб- и Selenium-тесты
```

---

## Запуск приложения

### 1. Через Docker Compose (рекомендуемый способ)

В корне проекта расположены `Dockerfile` и `docker-compose.yml`, которые автоматически поднимают базу данных PostgreSQL и собирают приложение:

```bash
docker compose up --build
```

После запуска веб-интерфейс доступен по адресу: `http://localhost:8080`

Для остановки контейнеров:

```bash
docker compose down
```

### 2. Локально через Maven

1. Убедитесь, что установлен **JDK 21**, запущен **PostgreSQL** и создана база данных `todo_db` (параметры подключения настраиваются в `src/main/resources/application.properties`).
2. Запустите тестовый набор:
   ```bash
   ./mvnw test
   ```
   *(в Windows: `.\mvnw.cmd test`)*
3. Запустите приложение:
   ```bash
   ./mvnw spring-boot:run
   ```
   *(в Windows: `.\mvnw.cmd spring-boot:run`)*

---

## Учётная запись по умолчанию

При первом старте приложения (`DataInitializer`) автоматически создаётся учётная запись администратора, если она отсутствует в базе данных:

* **Логин:** `admin`
* **Пароль:** `admin123`

---

## Основные маршруты

| Маршрут | Доступ | Описание |
| :--- | :--- | :--- |
| `/login` | Все | Страница входа в систему |
| `/registration` | Все | Регистрация нового пользователя |
| `/view/task` | Авторизованные | Основной веб-интерфейс управления задачами и оповещениями |
| `/admin/users` | `ADMIN` | Панель администратора (просмотр и блокировка пользователей) |
| `/api/task` | Авторизованные (Basic Auth) | REST API для получения, создания, обновления и удаления задач |
| `/api/reports` | Авторизованные (Basic Auth) | REST API для запуска и получения асинхронных HTML-отчётов |
| `/swagger-ui/index.html` | `ADMIN` | Интерактивная документация OpenAPI / Swagger UI |
| `/actuator` | Авторизованные | Эндпоинты мониторинга Spring Boot Actuator |

---

## Документация кода (Javadoc)

Сгенерировать HTML-документацию по исходному коду проекта можно с помощью Maven:

```bash
./mvnw javadoc:javadoc
```

*(в Windows: `.\mvnw.cmd javadoc:javadoc`)*

Сгенерированная документация располагается в директории `target/site/apidocs/index.html` (или в папке `apidocs/index.html` в комплекте материалов для сдачи).