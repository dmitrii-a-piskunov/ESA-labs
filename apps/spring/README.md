# Практика №2 — Task Tracker (Spring)

Веб-приложение для управления проектами и задачами на **Spring Boot**, **Spring Data JPA (Hibernate)**, **Spring MVC (Thymeleaf)** и **PostgreSQL**.

## Клонирование репозитория

Если репозиторий ещё не скачан локально:

```sh
git clone https://github.com/dmitrii-a-piskunov/ESA-labs.git
cd ESA-labs/apps/spring
```

## Быстрый запуск через Docker Compose

### Что установить

- **Git** — чтобы клонировать репозиторий.
- **Docker Desktop** (Windows/macOS) или **Docker Engine с плагином Docker Compose** (Linux). На Windows использовать режим Linux-контейнеров.

Для первой сборки нужен интернет. Отдельно устанавливать JDK, Maven и PostgreSQL не нужно.

### Как запустить

1. Запустить Docker и перейти в каталог `ESA-labs/apps/spring`.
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

3. Убедиться, что локальные порты `8082` (приложение) и `5433` (PostgreSQL) свободны. Собрать и запустить контейнеры:

   ```sh
   docker compose up -d --build
   docker compose logs -f app
   ```

4. Дождаться в логах строки `Started TaskTrackerApplication` и открыть [Все проекты](http://localhost:8082/projects) (корень [http://localhost:8082/](http://localhost:8082/) автоматически перенаправляет на `/projects`). Закрыть просмотр логов через `Ctrl+C` — контейнеры продолжат работать.

### Как остановить

Из `apps/spring` выполнить:

```sh
docker compose down
```

Данные сохранятся в томе PostgreSQL. При первом запуске с пустым томом схема ([db/init.sql](db/init.sql)), демонстрационные данные и прикладная роль ([db/docker-app-role.sql](db/docker-app-role.sql), [db/grant-app.sql](db/grant-app.sql)) создаются автоматически.

## Ручной запуск

Без Docker и без IDE (Windows, PowerShell). Приложение запускается на встроенном сервере Spring Boot (порт `8082`).

### 1. Подготовить окружение

- **JDK 25** — Eclipse Temurin; код собирается с `release=21`.
- **Maven 3.10.2**.
- **PostgreSQL 18.7** — с клиентом `psql` или DBeaver.

Проверить `java -version` и `mvn -version`. При необходимости настроить `JAVA_HOME`.

### 2. Подготовить БД

1. Подключиться к локальному PostgreSQL как администратор: `psql -h localhost -U postgres -d postgres`.
2. Создать пустую БД и прикладную роль в `psql`:

   ```sql
   CREATE DATABASE task_tracker_spring;
   CREATE ROLE task_tracker_app LOGIN;
   ```

3. Задать пароль командой `\password task_tracker_app`, выйти через `\q`. Существующую роль повторно не создавать. Пароль не хранить в репозитории.
4. Из `apps/spring` выполнить [init.sql](db/init.sql) **один раз, только в пустой БД**, затем [grant-app.sql](db/grant-app.sql):

   ```powershell
   $env:PGCLIENTENCODING = 'UTF8'
   psql -h localhost -U postgres -d task_tracker_spring -v ON_ERROR_STOP=1 -f db/init.sql
   # Продолжить только после успешной инициализации.
   psql -h localhost -U postgres -d task_tracker_spring -v ON_ERROR_STOP=1 -f db/grant-app.sql
   ```

   В DBeaver выполнить оба файла в том же порядке с подключением к `task_tracker_spring` от имени администратора.

### 3. Собрать и запустить приложение

В [application.properties](src/main/resources/application.properties) по умолчанию указан порт `5433` (порт контейнера PostgreSQL из `compose.yaml`). При подключении к **локальному** PostgreSQL на стандартном порту `5432` задайте переменные окружения и запустите приложение из `apps/spring`:

```powershell
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://127.0.0.1:5432/task_tracker_spring'
$env:TASK_TRACKER_APP_PASSWORD = '<пароль роли task_tracker_app>'
mvn clean package
java -jar target/task-tracker-spring-0.1.0-SNAPSHOT.jar
```

*(Либо вместо сборки JAR можно запустить напрямую через `mvn spring-boot:run`.)*

### Гибридный режим (БД в Docker + приложение и тесты локально)

Если PostgreSQL поднят через Docker Compose (`docker compose up -d db` на порту `5433`), то файл `.env` подхватывается автоматически, и достаточно выполнить из `apps/spring`:

```powershell
mvn spring-boot:run
```

Интеграционные тесты против запущенной БД PostgreSQL:

```powershell
mvn test "-Dverify.postgres=true"
```

*(Если используется локальный PostgreSQL на порту `5432`, предварительно задайте `$env:SPRING_DATASOURCE_URL` и `$env:TASK_TRACKER_APP_PASSWORD`, как в шаге 3.)*

## Что проверить

- Открыть [Все проекты](http://localhost:8082/projects) (или [корень](http://localhost:8082/), который перенаправляет на `/projects`): в чистой БД должно быть шесть проектов.
- Открыть [Учебу](http://localhost:8082/projects/4/tasks): три задачи, одна выполнена (проект «Работа» пустой). Для другого проекта перейти по карточке или через боковое меню.
- Создать тестовый проект и задачу, изменить их, переключить галочку и обновить страницу, затем удалить тестовые записи.
- Проверить обработку ошибок: попытка открыть [удаление «Входящих»](http://localhost:8082/projects/1/delete) должна вернуть `403`, несуществующий проект [id=999](http://localhost:8082/projects/999/edit) — `404`, нечисловой идентификатор [id=abc](http://localhost:8082/projects/abc/edit) — `400`.

Если чтение работает, а создание — нет, проверить права на последовательности в [grant-app.sql](db/grant-app.sql).
