# Практика №1 — Task Tracker (Jakarta EE)

Веб-приложение для управления проектами и задачами на **Jakarta EE 11** (JPA, EJB, Servlets, JSP) и **PostgreSQL**.

## Клонирование репозитория

Если репозиторий ещё не скачан локально:

```sh
git clone https://github.com/dmitrii-a-piskunov/ESA-labs.git
cd ESA-labs/apps/jakarta-ee
```

## Быстрый запуск через Docker Compose

### Что установить

- **Git** — чтобы клонировать репозиторий.
- **Docker Desktop** (Windows/macOS) или **Docker Engine с плагином Docker Compose** (Linux). На Windows использовать режим Linux-контейнеров.

Для первой сборки нужен интернет. Отдельно устанавливать JDK, Maven, GlassFish и PostgreSQL не нужно.

### Как запустить

1. Запустить Docker и перейти в каталог `ESA-labs/apps/jakarta-ee`.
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

3. Убедиться, что локальный порт `8081` свободен. Собрать и запустить контейнеры:

   ```sh
   docker compose up -d --build
   docker compose logs -f app
   ```

4. Дождаться в логах строки `Loading application task-tracker done` после финального запуска GlassFish и открыть [Все проекты](http://localhost:8081/task-tracker/projects) (корень [http://localhost:8081/task-tracker/](http://localhost:8081/task-tracker/) автоматически перенаправляет на `/projects`). Закрыть просмотр логов через `Ctrl+C` — контейнеры продолжат работать.

### Как остановить

Из `apps/jakarta-ee` выполнить:

```sh
docker compose down
```

Данные сохранятся в томе PostgreSQL. При первом запуске с пустым томом схема ([db/init.sql](db/init.sql)), демонстрационные данные и прикладная роль ([db/docker-app-role.sql](db/docker-app-role.sql), [db/grant-app.sql](db/grant-app.sql)) создаются автоматически.

## Ручной запуск

Без Docker и без IDE (Windows, PowerShell). При ручном запуске локальный GlassFish по умолчанию использует порт `8080` (в Docker Compose приложение проброшено на `8081`).

### 1. Подготовить окружение

- **JDK 25** — Eclipse Temurin; код собирается с `release=21`.
- **Maven 3.10.2**.
- **GlassFish 8.0.5** — полная платформа Jakarta EE 11.
- **PostgreSQL 18.7** — с клиентом `psql` или DBeaver.
- **pgJDBC 42.7.15** — файл `postgresql-42.7.15.jar`.

Проверить `java -version` и `mvn -version`. При необходимости настроить `JAVA_HOME`.

### 2. Подготовить БД

1. Подключиться к PostgreSQL как администратор: `psql -h localhost -U postgres -d postgres`.
2. Создать пустую БД и прикладную роль в `psql`:

   ```sql
   CREATE DATABASE task_tracker;
   CREATE ROLE task_tracker_app LOGIN;
   ```

3. Задать пароль командой `\password task_tracker_app`, выйти через `\q`. Существующую роль повторно не создавать. Пароль не хранить в репозитории.
4. Из `apps/jakarta-ee` выполнить [init.sql](db/init.sql) **один раз, только в пустой БД**, затем [grant-app.sql](db/grant-app.sql):

   ```powershell
   $env:PGCLIENTENCODING = 'UTF8'
   psql -h localhost -U postgres -d task_tracker -v ON_ERROR_STOP=1 -f db/init.sql
   # Продолжить только после успешной инициализации.
   psql -h localhost -U postgres -d task_tracker -v ON_ERROR_STOP=1 -f db/grant-app.sql
   ```

   В DBeaver выполнить оба файла в том же порядке с подключением к `task_tracker` от имени администратора.

### 3. Настроить GlassFish

1. Скопировать pgJDBC в `<GlassFish>/glassfish/domains/domain1/lib`. Заменить `domain1`, если используется другой домен.
2. Запустить GlassFish (подставить путь установки). Если сервер уже запущен, перезапустить после добавления драйвера.

   ```powershell
   & 'C:\Programs\glassfish8\bin\asadmin.bat' start-domain domain1
   ```

3. В [консоли администратора](http://localhost:4848) открыть **Resources → JDBC → JDBC Connection Pools** и создать пул:

   | Настройка | Значение |
   |---|---|
   | Pool Name | `TaskTrackerPool` |
   | Resource Type | `javax.sql.DataSource` |
   | Datasource Classname | `org.postgresql.ds.PGSimpleDataSource` |
   | `ServerName` | `localhost` |
   | `PortNumber` | `5432` |
   | `DatabaseName` | `task_tracker` |
   | `User` | `task_tracker_app` |
   | `Password` | Пароль прикладной роли |

   Добавить последние пять параметров как свойства пула. Сохранить пул и проверить **Ping**.
4. В **Resources → JDBC → JDBC Resources** создать `jdbc/TaskTracker`, выбрать пул `TaskTrackerPool` и назначить ресурс серверу (`server` для локального домена).

### 4. Собрать и развернуть

1. Из `apps/jakarta-ee` выполнить `mvn clean package`.
2. В [консоли GlassFish](http://localhost:4848) открыть **Applications → Deploy**, выбрать `target/task-tracker-0.1.0-SNAPSHOT.war`, задать **Context Root** `task-tracker`. Для обновления использовать **Redeploy**.

## Что проверить

- **Docker Compose (`8081`):** [Все проекты](http://localhost:8081/task-tracker/projects), [Учеба](http://localhost:8081/task-tracker/tasks?projectId=4).
- **Ручной запуск на локальном GlassFish (`8080`):** [Все проекты](http://localhost:8080/task-tracker/projects), [Учеба](http://localhost:8080/task-tracker/tasks?projectId=4).
- В чистой БД должно быть шесть проектов, в «Учебе» — три задачи (одна выполнена), в «Работе» — пустой список.
- Создать тестовый проект и задачу, изменить их, переключить галочку и обновить страницу, затем удалить тестовые записи. Проверить, что проект «Входящие» защищён от удаления (`403`), а несуществующий ID отдаёт `404`.

Если чтение работает, а создание — нет, проверить права на последовательности в [grant-app.sql](db/grant-app.sql). Лог локального сервера: `<GlassFish>/glassfish/domains/domain1/logs/server.log`.
