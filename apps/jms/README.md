# Практика №4 — Task Tracker (JMS)

Развитие приложения из практики №3 (**Spring Boot**, **Spring JMS / ActiveMQ Artemis**, **Spring Mail**, **Spring Data JPA**, **PostgreSQL**) с асинхронным журналированием изменений в БД и системой email-оповещений на базе **Java Message Service (JMS)**.

## Архитектура JMS

- **Тип назначения — тема (`Topic`) `task-tracker.changes`** ([JmsConfig.java](src/main/java/org/example/tasktracker/jms/JmsConfig.java)): выбран режим `pub/sub` (`Topic`), а не очередь (`Queue`), чтобы каждое событие изменения сущности независимо доставлялось всем подписчикам. Бизнес-логика ([ProjectService.java](src/main/java/org/example/tasktracker/service/ProjectService.java), [TaskService.java](src/main/java/org/example/tasktracker/service/TaskService.java)) публикует событие и не знает, какие обработчики его слушают; новую реакцию можно добавить отдельным слушателем без изменения бизнес-логики.
- **Формат сообщения:** JMS `TextMessage` с JSON-представлением [EntityChangeEvent.java](src/main/java/org/example/tasktracker/jms/EntityChangeEvent.java) (`changeType`, `entityType`, `entityId`, `entityName`, `details`, `occurredAt`) и JMS-свойствами `changeType`, `entityType`. Отправка в брокер выполняется через [ChangeEventPublisher.java](src/main/java/org/example/tasktracker/jms/ChangeEventPublisher.java) после коммита транзакции БД (`@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)`).
- **MDP №1 — журналирование ([AuditLogListener.java](src/main/java/org/example/tasktracker/jms/AuditLogListener.java)):** проверяет тип (`TextMessage`) и структуру сообщения через [EntityChangeMessageCodec.java](src/main/java/org/example/tasktracker/jms/EntityChangeMessageCodec.java) и сохраняет запись в таблицу `audit_log` ([db/init.sql](db/init.sql)).
- **MDP №2 — email-оповещения ([EmailNotificationListener.java](src/main/java/org/example/tasktracker/jms/EmailNotificationListener.java)):** проверяет тип и структуру сообщения и отправляет письмо через `JavaMailSender` на адреса из `app.notifications.recipients` при выполнении выбранного условия:
  - удаление любой сущности (`DELETE` для `Project` или `Task`), **либо**
  - создание/обновление задачи (`Task`), в названии которой встречается слово «срочно» или «важно» (без учёта регистра).

## Клонирование репозитория

Если репозиторий ещё не скачан локально:

```sh
git clone https://github.com/dmitrii-a-piskunov/ESA-labs.git
```

## Быстрый запуск через Docker Compose

### Что установить

- **Git** — чтобы клонировать репозиторий.
- **Docker Desktop** (Windows/macOS) или **Docker Engine с плагином Docker Compose** (Linux). На Windows использовать режим Linux-контейнеров.

Для первой сборки нужен интернет. Отдельно устанавливать JDK, Maven, PostgreSQL, брокер Artemis и SMTP-сервер не нужно.

### Как запустить

1. Запустить Docker. Из каталога, в который склонирован репозиторий (где находится папка `ESA-labs`), перейти в каталог приложения:

   ```sh
   cd ESA-labs/apps/jms
   ```
2. Создать файл `.env` со случайными паролями (PostgreSQL, прикладная роль, ActiveMQ Artemis). Выбрать команду для своей оболочки. Если файл уже есть, команда его не изменит.

   **PowerShell:**

   ```powershell
   if (-not (Test-Path .env)) {
       @(
           "POSTGRES_PASSWORD=$([guid]::NewGuid().ToString('N'))"
           "TASK_TRACKER_APP_PASSWORD=$([guid]::NewGuid().ToString('N'))"
           "ARTEMIS_PASSWORD=$([guid]::NewGuid().ToString('N'))"
       ) | Set-Content -Path .env -Encoding Ascii
   }
   ```

   **Bash / Zsh:**

   ```sh
   if [ ! -e .env ]; then
       (
           umask 077
           printf 'POSTGRES_PASSWORD=%s\nTASK_TRACKER_APP_PASSWORD=%s\nARTEMIS_PASSWORD=%s\n' \
               "$(od -An -N 24 -tx1 /dev/urandom | tr -d '[:space:]')" \
               "$(od -An -N 24 -tx1 /dev/urandom | tr -d '[:space:]')" \
               "$(od -An -N 24 -tx1 /dev/urandom | tr -d '[:space:]')" > .env
       )
   fi
   ```

   При желании можно переопределить список получателей писем переменной `APP_NOTIFICATIONS_RECIPIENTS` (по умолчанию `admin@example.com,manager@example.com`). Файл `.env` исключён из Git.

3. Убедиться, что локальные порты свободны:
   - `8084` — приложение;
   - `5435` — PostgreSQL;
   - `61616` и `8161` — ActiveMQ Artemis (JMS и веб-консоль);
   - `1025` и `8025` — Mailpit (SMTP и веб-почта для просмотра отправленных писем).

   Собрать и запустить контейнеры:

   ```sh
   docker compose up -d --build
   docker compose logs -f app
   ```

4. Дождаться в логах строки `Started TaskTrackerApplication` и открыть [Все проекты](http://localhost:8084/projects). Закрыть просмотр логов через `Ctrl+C` — контейнеры продолжат работать.

### Как остановить

Из `apps/jms` выполнить:

```sh
docker compose down
```

Данные сохранятся в томе PostgreSQL. При первом запуске с пустым томом схема ([db/init.sql](db/init.sql)), демонстрационные данные и прикладная роль ([db/docker-app-role.sql](db/docker-app-role.sql), [db/grant-app.sql](db/grant-app.sql)) создаются автоматически.

## Ручной запуск

Без Docker и без IDE (Windows, PowerShell). Приложение запускается на встроенном сервере Spring Boot (порт `8084`).

### 1. Подготовить окружение

- **JDK 25** — Eclipse Temurin; код собирается с `release=21`.
- **Maven 3.10.2**.
- **PostgreSQL 18.7** — с клиентом `psql` или DBeaver.
- **Apache ActiveMQ Artemis** — локальный брокер (порт `61616`, учётная запись администратора/приложения).
- **SMTP-сервер** — локальный (например, Mailpit на порту `1025`) или внешний SMTP.

### 2. Подготовить БД

1. Подключиться к локальному PostgreSQL как администратор: `psql -h localhost -U postgres -d postgres`.
2. Создать пустую БД и прикладную роль в `psql`:

   ```sql
   CREATE DATABASE task_tracker_jms;
   CREATE ROLE task_tracker_app LOGIN;
   ```

3. Задать пароль командой `\password task_tracker_app`, выйти через `\q`.
4. Из `apps/jms` выполнить [init.sql](db/init.sql) **один раз, только в пустой БД**, затем [grant-app.sql](db/grant-app.sql):

   ```powershell
   $env:PGCLIENTENCODING = 'UTF8'
   psql -h localhost -U postgres -d task_tracker_jms -v ON_ERROR_STOP=1 -f db/init.sql
   # Продолжить только после успешной инициализации.
   psql -h localhost -U postgres -d task_tracker_jms -v ON_ERROR_STOP=1 -f db/grant-app.sql
   ```

### 3. Собрать и запустить приложение

Указать параметры локальных сервисов (PostgreSQL, Artemis, SMTP) через переменные окружения и запустить из `apps/jms`:

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://127.0.0.1:5432/task_tracker_jms'
$env:TASK_TRACKER_APP_PASSWORD = '<пароль роли task_tracker_app>'
$env:SPRING_ARTEMIS_BROKER_URL = 'tcp://127.0.0.1:61616'
$env:SPRING_ARTEMIS_USER = 'artemis'
$env:SPRING_ARTEMIS_PASSWORD = '<пароль брокера Artemis>'
$env:SPRING_MAIL_HOST = '127.0.0.1'
$env:SPRING_MAIL_PORT = '1025'
$env:APP_NOTIFICATIONS_RECIPIENTS = 'admin@example.com,manager@example.com'

mvn clean package
java -jar target/task-tracker-jms-0.1.0-SNAPSHOT.jar
```

*(Либо запустить напрямую через `mvn spring-boot:run`.)*

### Гибридный режим (инфраструктура в Docker + приложение и тесты локально)

Если PostgreSQL, ActiveMQ Artemis и Mailpit подняты через Docker Compose (`docker compose up -d db broker mail`), файл `.env` подхватывается автоматически:

```powershell
mvn spring-boot:run
mvn test "-Dverify.postgres=true"
```

## Что проверить

1. **Веб-интерфейс и журнал изменений:**
   - Открыть [Все проекты](http://localhost:8084/projects) (или [корень](http://localhost:8084/), который перенаправляет на `/projects`): в чистой БД шесть проектов (в «Учебе» — три задачи, проект «Работа» пустой).
   - Создать обычную задачу (например, «Проверить журнал») и переключить её чекбокс.
   - Открыть [Журнал изменений](http://localhost:8084/audit) — должны появиться записи `CREATE` и `UPDATE` для `Task` (данные читаются напрямую из таблицы `audit_log` PostgreSQL).
   - Открыть веб-почту [Mailpit](http://localhost:8025/) — писем для обычного создания/обновления быть **не** должно.
2. **Email-оповещения по условию:**
   - Создать задачу со словом **«срочно»** или **«важно»** в названии (например, «Срочно сдать работу») — в [Журнале изменений](http://localhost:8084/audit) появится `CREATE`, а в [Mailpit](http://localhost:8025/) придёт письмо на `admin@example.com` и `manager@example.com`.
   - Удалить тестовую задачу (или тестовый проект) — в [Журнале изменений](http://localhost:8084/audit) появится `DELETE`, а в [Mailpit](http://localhost:8025/) придёт письмо об удалении.
   - Те же события формируются и при изменениях через [REST API](http://localhost:8084/api/projects).
3. **Консоль брокера JMS (опционально):**
   - Открыть [ActiveMQ Artemis](http://localhost:8161/) (логин `artemis`, пароль `ARTEMIS_PASSWORD` из `.env`), раскрыть **Addresses → `task-tracker.changes` → Multicast → Queues**: видны две независимые подписки (`AuditLogListener` и `EmailNotificationListener`) и счётчики доставленных сообщений.
