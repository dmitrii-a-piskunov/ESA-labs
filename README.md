# Архитектура корпоративных систем

> Учебный репозиторий по курсу «Архитектура корпоративных систем» (Enterprise Systems Architecture), практики 1-4.

## Практика №1 — Jakarta EE

**Task Tracker** — приложение для управления проектами и задачами на Jakarta EE и PostgreSQL.

**Запуск:** [через Docker Compose](apps/jakarta-ee/README.md#быстрый-запуск-через-docker-compose) или [вручную](apps/jakarta-ee/README.md#ручной-запуск).

## Практика №2 — Spring

**Task Tracker** — перенос приложения на стек Spring Boot, Spring Data JPA (Hibernate), Spring MVC (Thymeleaf) и PostgreSQL.

**Запуск:** [через Docker Compose](apps/spring/README.md#быстрый-запуск-через-docker-compose) или [вручную](apps/spring/README.md#ручной-запуск).

## Практика №3 — REST

**Task Tracker** — RESTful веб-сервис на Spring REST с поддержкой JSON и XML в одних и тех же операциях и клиентским XSL-преобразованием XML-ответов.

**Сравнение JAX-RS и Spring REST:** [выбор технологии](apps/rest/README.md#выбор-технологии-jax-rs-или-spring-rest).  
**Запуск:** [через Docker Compose](apps/rest/README.md#быстрый-запуск-через-docker-compose) или [вручную](apps/rest/README.md#ручной-запуск).

## Структура репозитория

```text
ESA-labs/
├── README.md
├── AGENTS.md              # Правила работы с ИИ и Git
├── .gitignore
└── apps/
    ├── jakarta-ee/        # Практика №1 — Task Tracker (Jakarta EE)
    │   ├── README.md      # Инструкция запуска
    │   ├── pom.xml        # Сборка Maven (WAR)
    │   ├── compose.yaml   # GlassFish + PostgreSQL (порт 8081)
    │   ├── db/            # Схема, демонстрационные данные и права
    │   └── src/           # Код приложения и веб-интерфейс
    │
    ├── spring/            # Практика №2 — Task Tracker (Spring)
    │   ├── README.md      # Инструкция запуска
    │   ├── pom.xml        # Сборка Maven (Spring Boot JAR)
    │   ├── compose.yaml   # Spring Boot + PostgreSQL (порт 8082)
    │   ├── db/            # Схема, демонстрационные данные и права
    │   └── src/           # Код приложения, шаблоны Thymeleaf и тесты
    │
    └── rest/              # Практика №3 — Task Tracker (Spring REST + XSLT)
        ├── README.md      # Сравнение технологий, REST API и инструкция запуска
        ├── pom.xml        # Сборка Maven (Spring Boot + Jackson XML)
        ├── compose.yaml   # Spring Boot + PostgreSQL (порт 8083)
        ├── db/            # Схема, демонстрационные данные и права
        └── src/           # REST API, XSL-шаблон, веб-интерфейс и тесты
```

Каталог следующей практики (JMS) появится по мере выполнения.

## Применение инструментов ИИ

В работе над проектом используются ИИ-ассистенты (Codex, Antigravity) в рамках правил, зафиксированных в [AGENTS.md](AGENTS.md) и составленных на основе рекомендаций Самарского университета им. Королёва.

- **Роль ИИ:** помощь с настройкой окружения и Docker Compose, ревью кода, проверка соответствия заданиям, подсказки по верстке и рутинным шаблонам, структурирование документации.
- **Самостоятельная работа:** постановка архитектуры и предметной области, проектирование модели данных и сценариев работы, выбор решений, проверка работы приложений и анализ кода.

## Товарные знаки

Названия и логотипы Jakarta EE (Eclipse Foundation) и Spring (Broadcom) используются в интерфейсе исключительно в учебных целях для визуального различения версий приложений и не означают официального одобрения или сертификации со стороны правообладателей.
