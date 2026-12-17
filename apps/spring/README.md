# Практика №2 — Task Tracker (Spring)

Веб-приложение для управления проектами и задачами на **Spring Boot**, **Spring Data JPA (Hibernate)**, **Spring MVC (Thymeleaf)** и **PostgreSQL**.

## Быстрый запуск через Docker Compose

### Что установить

- **Git** — чтобы клонировать репозиторий.
- **Docker Desktop** (Windows/macOS) или **Docker Engine с плагином Docker Compose** (Linux).

Для первой сборки нужен интернет. Отдельно устанавливать JDK, Maven и PostgreSQL не нужно.

### Как запустить

1. Запустить Docker и перейти в каталог приложения:

   ```sh
   cd ESA-labs/apps/spring
   ```

2. Создать локальный файл `ESA-labs/apps/spring/.env` с двумя случайными паролями (если файла ещё нет):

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

4. Дождаться в логах строки `Started TaskTrackerApplication` и открыть [Мои проекты](http://localhost:8082/). Закрыть просмотр логов можно через `Ctrl+C` — контейнеры продолжат работать.

### Как остановить

Из `apps/spring` выполнить:

```sh
docker compose down
```

Данные сохранятся в томе PostgreSQL. При первом запуске с пустым томом схема, демонстрационные данные ([db/init.sql](db/init.sql)) и прикладная роль ([db/docker-app-role.sql](db/docker-app-role.sql), [db/grant-app.sql](db/grant-app.sql)) создаются автоматически.

## Локальный запуск для разработки и тестов

Если нужно запускать Spring Boot локально без пересборки Docker-образа приложения (требуются JDK 21+ и Maven):

1. Поднять только контейнер с PostgreSQL:

   ```sh
   docker compose up -d db
   ```

2. Запустить приложение (подхватывает `.env` и подключается к `127.0.0.1:5433`):

   ```sh
   mvn spring-boot:run
   ```

3. При необходимости прогнать интеграционные тесты против запущенной БД PostgreSQL:

   ```sh
   mvn test "-Dverify.postgres=true"
   ```

## Что проверить

- Открыть [http://localhost:8082/](http://localhost:8082/) — редирект на `/projects`, в чистой БД пять проектов.
- Открыть проект «Учеба» — три задачи, одна выполнена; переключить чекбокс и обновить страницу.
- Создать, отредактировать и удалить тестовый проект и задачу; проверить, что проект «Входящие» защищён от удаления (`403`), а несуществующий ID отдаёт `404`.
