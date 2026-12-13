# Архитектура корпоративных систем

> Учебный репозиторий по курсу «Архитектура корпоративных систем» (Enterprise Systems Architecture), практики 1-4.

## Практика №1 — Jakarta EE

**Task Tracker** — приложение для управления проектами и задачами на Jakarta EE и PostgreSQL.

**Запуск:** [через Docker Compose](apps/jakarta-ee/README.md#быстрый-запуск-через-docker-compose) или [вручную без IDE](apps/jakarta-ee/README.md#ручной-запуск).

## Структура репозитория

```text
ESA-labs/
├── README.md
├── AGENTS.md              # Правила работы с ИИ и Git
├── .gitignore
└── apps/
    └── jakarta-ee/        # Практика №1 — Task Tracker
        ├── README.md      # Инструкция запуска
        ├── pom.xml        # Сборка Maven
        ├── db/            # Схема, демонстрационные данные и права
        └── src/           # Код приложения и веб-интерфейс
```

Каталоги следующих практик появятся по мере выполнения.
