# Практика №1 — Task Tracker

Ручной запуск без IDE (Windows, PowerShell).

## 1. Подготовить окружение

- **JDK 25** — Eclipse Temurin; код собирается с `release=21`.
- **Maven 3.10.2**.
- **GlassFish 8.0.5** — полная платформа Jakarta EE 11.
- **PostgreSQL 18.7** — с клиентом `psql` или DBeaver.
- **pgJDBC 42.7.15** — файл `postgresql-42.7.15.jar`.

Проверить `java -version` и `mvn -version`. При необходимости настроить `JAVA_HOME`.

## 2. Подготовить БД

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

## 3. Настроить GlassFish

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

## 4. Собрать и развернуть

1. Из `apps/jakarta-ee` выполнить `mvn clean package`.
2. В [консоли GlassFish](http://localhost:4848) открыть **Applications → Deploy**, выбрать `target/task-tracker-0.1.0-SNAPSHOT.war`, задать **Context Root** `task-tracker`. Для обновления использовать **Redeploy**.

## 5. Проверить

- Открыть [Мои проекты](http://localhost:8080/task-tracker/projects): в чистой БД должно быть пять проектов.
- Открыть [Учебу](http://localhost:8080/task-tracker/tasks?projectId=2): три задачи, одна выполнена. Для другого проекта подставить его ID или перейти по карточке.
- Создать тестовый проект и задачу, изменить их, переключить галочку и обновить страницу, затем удалить тестовые записи.

Если чтение работает, а создание — нет, проверить права на последовательности в [grant-app.sql](db/grant-app.sql). Лог сервера: `<GlassFish>/glassfish/domains/domain1/logs/server.log`.
