# Практика №3 — Task Tracker (REST)

RESTful веб-сервис на базе приложения из практики №2 (**Spring Boot**, **Spring Web MVC / REST**, **Jackson JSON/XML**, **Spring Data JPA**, **PostgreSQL**) с поддержкой **JSON и XML** в одних и тех же операциях и клиентским **XSL-преобразованием** XML-ответов.

## Выбор технологии: JAX-RS или Spring REST

Для реализации REST API я сравнил JAX-RS (стандарт Jakarta EE) и Spring REST и выбрал **Spring REST**, потому что он показался мне удобнее и интуитивнее:

1. Требует меньше настроек, чем стек Jakarta EE с GlassFish: приложение собирается в автономный JAR, не нужна ручная установка драйвера pgJDBC, настройка JDBC-пула, ресурса `jdbc/TaskTracker` и деплой WAR.
2. Код с `@RestController`, `@PathVariable` и `JpaRepository` короче и понятнее, чем сервлеты.
3. Удобная работа с JSON и XML в одном и том же методе контроллера (переключение по заголовкам `Accept` и `Content-Type` через Jackson).
4. В практике №4 подключить брокер сообщений ActiveMQ Artemis к Spring проще и предсказуемее, чем настраивать JMS-ресурсы в GlassFish.

Главный плюс JAX-RS — это открытый стандарт Jakarta EE, удобный там, где уже используется сервер приложений, но для выполнения практических заданий удобнее оказался Spring REST.

## REST API

Все методы поддерживают `application/json` и `application/xml` без дублирования эндпоинтов: формат входящего тела задаётся заголовком `Content-Type`, желаемый формат ответа — заголовком `Accept`. В начало XML-ответов автоматически добавляется `<?xml-stylesheet type="text/xsl" href="/xsl/task-tracker.xsl"?>` ([XmlStylesheetFilter.java](src/main/java/org/example/tasktracker/api/XmlStylesheetFilter.java), [task-tracker.xsl](src/main/resources/static/xsl/task-tracker.xsl)).

| Метод | URL | Назначение | Коды ответа |
|---|---|---|---|
| `GET` | `/api/projects` | Список всех проектов | `200` |
| `GET` | `/api/projects/{id}` | Один проект по ID | `200`, `400`, `404` |
| `POST` | `/api/projects` | Создать проект | `201` (`Location`), `400` |
| `PUT` | `/api/projects/{id}` | Обновить проект | `200`, `400`, `404` |
| `DELETE` | `/api/projects/{id}` | Удалить проект (кроме «Входящих») | `204`, `400`, `403`, `404` |
| `GET` | `/api/projects/{projectId}/tasks` | Список задач проекта | `200`, `400`, `404` |
| `GET` | `/api/tasks/{id}` | Одна задача по ID | `200`, `400`, `404` |
| `POST` | `/api/projects/{projectId}/tasks` | Создать задачу в проекте | `201` (`Location`), `400`, `404` |
| `PUT` | `/api/tasks/{id}` | Обновить задачу (включая `completed`) | `200`, `400`, `404` |
| `DELETE` | `/api/tasks/{id}` | Удалить задачу | `204`, `400`, `404` |

## Клонирование репозитория

Если репозиторий ещё не скачан локально:

```sh
git clone https://github.com/dmitrii-a-piskunov/ESA-labs.git
```

## Быстрый запуск через Docker Compose

### Что установить

- **Git** — чтобы клонировать репозиторий.
- **Docker Desktop** (Windows/macOS) или **Docker Engine с плагином Docker Compose** (Linux). На Windows использовать режим Linux-контейнеров.

Для первой сборки нужен интернет. Отдельно устанавливать JDK, Maven и PostgreSQL не нужно.

### Как запустить

1. Запустить Docker. Из каталога, в который склонирован репозиторий (где находится папка `ESA-labs`), перейти в каталог приложения:

   ```sh
   cd ESA-labs/apps/rest
   ```
2. Создать файл `.env` с двумя случайными паролями. Выбрать команду для своей оболочки. Если файл уже есть, команда его не изменит.

   **PowerShell:**

   ```powershell
   if (-not (Test-Path .env)) {
       @(
           "POSTGRES_PASSWORD=$([guid]::NewGuid().ToString('N'))"
           "TASK_TRACKER_APP_PASSWORD=$([guid]::NewGuid().ToString('N'))"
       ) | Set-Content -Path .env -Encoding Ascii
   }
   ```

   **Bash / Zsh:**

   ```sh
   if [ ! -e .env ]; then
       (
           umask 077
           printf 'POSTGRES_PASSWORD=%s\nTASK_TRACKER_APP_PASSWORD=%s\n' \
               "$(od -An -N 24 -tx1 /dev/urandom | tr -d '[:space:]')" \
               "$(od -An -N 24 -tx1 /dev/urandom | tr -d '[:space:]')" > .env
       )
   fi
   ```

   Файл `.env` исключён из Git.

3. Убедиться, что локальные порты свободны:
   - `8083` — приложение;
   - `5434` — PostgreSQL.

4. Собрать и запустить контейнеры:

   ```sh
   docker compose up -d --build
   docker compose logs -f app
   ```

5. Дождаться в логах строки `Started TaskTrackerApplication` и открыть [REST API (XML/XSL)](http://localhost:8083/api/projects) или [веб-интерфейс](http://localhost:8083/projects). Закрыть просмотр логов через `Ctrl+C` — контейнеры продолжат работать.

### Как остановить

Из `apps/rest` выполнить:

```sh
docker compose down
```

Данные сохранятся в томе PostgreSQL. При первом запуске с пустым томом схема ([db/init.sql](db/init.sql)), демонстрационные данные и прикладная роль ([db/docker-app-role.sql](db/docker-app-role.sql), [db/grant-app.sql](db/grant-app.sql)) создаются автоматически.

## Ручной запуск

Без Docker и без IDE (Windows, PowerShell). Приложение запускается на встроенном сервере Spring Boot (порт `8083`).

### 1. Подготовить окружение

- **JDK 25** — Eclipse Temurin; код собирается с `release=21`.
- **Maven 3.10.2**.
- **PostgreSQL 18.7** — с клиентом `psql` или DBeaver.

Проверить `java -version` и `mvn -version`. При необходимости настроить `JAVA_HOME`.

### 2. Подготовить БД

1. Подключиться к локальному PostgreSQL как администратор: `psql -h localhost -U postgres -d postgres`.
2. Создать пустую БД и прикладную роль в `psql`:

   ```sql
   CREATE DATABASE task_tracker_rest;
   CREATE ROLE task_tracker_app LOGIN;
   ```

3. Задать пароль командой `\password task_tracker_app`, выйти через `\q`. Существующую роль повторно не создавать. Пароль не хранить в репозитории.
4. Из `apps/rest` выполнить [init.sql](db/init.sql) **один раз, только в пустой БД**, затем [grant-app.sql](db/grant-app.sql):

   ```powershell
   $env:PGCLIENTENCODING = 'UTF8'
   psql -h localhost -U postgres -d task_tracker_rest -v ON_ERROR_STOP=1 -f db/init.sql
   # Продолжить только после успешной инициализации.
   psql -h localhost -U postgres -d task_tracker_rest -v ON_ERROR_STOP=1 -f db/grant-app.sql
   ```

   В DBeaver выполнить оба файла в том же порядке с подключением к `task_tracker_rest` от имени администратора.

### 3. Собрать и запустить приложение

В [application.properties](src/main/resources/application.properties) по умолчанию указан порт `5434` (порт контейнера PostgreSQL из `compose.yaml`). При подключении к **локальному** PostgreSQL на стандартном порту `5432` задать переменные окружения и запустить приложение из `apps/rest`:

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://127.0.0.1:5432/task_tracker_rest'
$env:TASK_TRACKER_APP_PASSWORD = '<пароль роли task_tracker_app>'
mvn clean package
java -jar target/task-tracker-rest-0.1.0-SNAPSHOT.jar
```

*(Либо вместо сборки JAR можно запустить напрямую через `mvn spring-boot:run`.)*

### Гибридный режим (БД в Docker + приложение и тесты локально)

Если PostgreSQL поднят через Docker Compose (`docker compose up -d db` на порту `5434`), файл `.env` подхватывается автоматически:

```powershell
mvn spring-boot:run
mvn test "-Dverify.postgres=true"
```

## Что проверить

### 1. XSL-преобразование в браузере

> **Примечание по браузерам:** начиная с Google Chrome 158 встроенная поддержка клиентского XSLT удалена из браузера. Для просмотра XSL-страниц открыть ссылки ниже в **Firefox** или установить расширение **XSLT Polyfill** в Chrome.

- [Список проектов](http://localhost:8083/api/projects) — отображаются все проекты с переходами к карточке проекта и списку его задач.
- [Проект «Учеба»](http://localhost:8083/api/projects/4), [Задачи проекта «Учеба»](http://localhost:8083/api/projects/4/tasks), [Задача #7](http://localhost:8083/api/tasks/7) — навигация между сущностями и списками.
- [Несуществующий проект](http://localhost:8083/api/projects/999) — страница ошибки `404` через XSL-шаблон `<error>`.

### 2. JSON и XML через `curl` (PowerShell: `curl.exe`)

```powershell
# На Windows в PowerShell переключить вывод консоли на UTF-8:
chcp 65001 > $null
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

# Чтение в XML (с <?xml-stylesheet ...?>) и в JSON
curl.exe -i -H "Accept: application/xml" http://localhost:8083/api/projects
curl.exe -i -H "Accept: application/json" http://localhost:8083/api/projects

# Создание проекта в JSON (201 Created + Location)
curl.exe -i -X POST -H "Content-Type: application/json" -H "Accept: application/json" -d '{\"name\":\"REST JSON\",\"description\":\"Created via JSON\"}' http://localhost:8083/api/projects

# Создание проекта в XML (201 Created + XML с XSL-заголовком)
curl.exe -i -X POST -H "Content-Type: application/xml" -H "Accept: application/xml" -d "<project><name>REST XML</name><description>Created via XML</description></project>" http://localhost:8083/api/projects

# Создание, обновление и удаление задачи (подставить ID созданной задачи вместо 14)
curl.exe -i -X POST -H "Content-Type: application/json" -H "Accept: application/json" -d '{\"name\":\"New REST Task\",\"description\":\"Task description\"}' http://localhost:8083/api/projects/4/tasks
curl.exe -i -X PUT -H "Content-Type: application/xml" -H "Accept: application/json" -d "<task><name>Updated Task</name><description>Done</description><completed>true</completed></task>" http://localhost:8083/api/tasks/14
curl.exe -i -X DELETE http://localhost:8083/api/tasks/14

# Защита проекта «Входящие» (403 Forbidden)
curl.exe -i -X DELETE -H "Accept: application/json" http://localhost:8083/api/projects/1
```
