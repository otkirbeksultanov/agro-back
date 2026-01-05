<p align="center">
  <h1 align="center">Agro Market</h1>
  <p align="center">
    <strong>Цифровая платформа онлайн-маркетплейса для аграрного сектора Казахстана</strong>
  </p>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-blue?style=flat-square&logo=openjdk" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.5-brightgreen?style=flat-square&logo=springboot" alt="Spring Boot">
  <img src="https://img.shields.io/badge/PostgreSQL-16-blue?style=flat-square&logo=postgresql" alt="PostgreSQL">
  <img src="https://img.shields.io/badge/Keycloak-OAuth2-orange?style=flat-square&logo=keycloak" alt="Keycloak">
  <img src="https://img.shields.io/badge/MinIO-Storage-red?style=flat-square&logo=minio" alt="MinIO">
</p>

---

## О проекте

**Agro Market** — это современная backend-платформа для цифрового сельскохозяйственного маркетплейса, объединяющего фермеров и покупателей Казахстана. Проект построен на базе Spring Boot 3 и обеспечивает надёжное REST API для мобильных и веб-клиентов.

### Ключевые возможности

| Модуль              | Описание                                               |
| ------------------- | ------------------------------------------------------ |
| **Пользователи**    | Регистрация фермеров и покупателей, профили, настройки |
| **Каталог товаров** | Категории, поиск, фильтрация, рейтинги                 |
| **Корзина**         | Добавление товаров, управление количеством             |
| **Заказы**          | Оформление, отслеживание статуса, история              |
| **Избранное**       | Сохранение понравившихся товаров                       |
| **Кампании**        | Маркетинговые акции и скидки                           |
| **Аналитика**       | Статистика продаж, метрики                             |
| **Импорт**          | Массовая загрузка товаров из Excel                     |

---

## Технологический стек

### Core

| Технология      | Версия | Назначение            |
| --------------- | ------ | --------------------- |
| Java            | 21     | Язык программирования |
| Spring Boot     | 3.5.5  | Основной фреймворк    |
| Spring Security | 6.x    | Безопасность и OAuth2 |
| Spring Data JPA | 3.x    | Работа с базой данных |
| Hibernate       | 6.x    | ORM                   |

### Инфраструктура

| Технология | Назначение                                |
| ---------- | ----------------------------------------- |
| PostgreSQL | Реляционная база данных                   |
| Keycloak   | Аутентификация и авторизация (OAuth2/JWT) |
| MinIO      | Объектное хранилище файлов                |
| Docker     | Контейнеризация                           |

### Библиотеки

| Библиотека        | Назначение                 |
| ----------------- | -------------------------- |
| MapStruct         | Маппинг объектов DTO       |
| Lombok            | Генерация boilerplate-кода |
| JJWT              | Работа с JWT-токенами      |
| Apache POI        | Импорт/экспорт Excel       |
| SpringDoc OpenAPI | Документация API (Swagger) |
| WebSocket         | Realtime уведомления       |

---

## Архитектура проекта

```
src/main/java/com/internal/agro/
├── config/             # Конфигурация Spring, Security, MinIO
├── controller/         # REST-контроллеры (15 эндпоинтов)
├── dto/                # Data Transfer Objects
├── entity/             # JPA-сущности
│   ├── product/        # Товары, характеристики, медиа
│   ├── order/          # Заказы, позиции заказов
│   ├── cart/           # Корзина покупателя
│   ├── farmer/         # Фермеры, настройки, адреса
│   ├── customer/       # Покупатели, адреса доставки
│   ├── category/       # Категории товаров
│   ├── campaign/       # Маркетинговые кампании
│   └── ...
├── exception/          # Обработка исключений
├── factory/            # Фабрики объектов
├── listener/           # Event listeners
├── mapper/             # MapStruct mappers
├── repository/         # Spring Data репозитории
├── request/            # Request DTOs
├── response/           # Response DTOs
├── schedule/           # Планировщики задач
├── service/            # Бизнес-логика
└── util/               # Вспомогательные утилиты
```

---

## Быстрый старт

### Требования

- Java 21+
- Maven 3.8+
- PostgreSQL 14+
- Keycloak 24+ (для аутентификации)
- MinIO (для хранения файлов)

### 1. Клонирование репозитория

```bash
git clone https://github.com/otkirbeksultanov/agro-back.git
cd agro-back
```

### 2. Настройка базы данных

Создайте PostgreSQL базу данных:

```sql
CREATE DATABASE agro;
```

### 3. Конфигурация

Отредактируйте файл `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/agro
    username: postgres
    password: your_password
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8081/realms/farm-market

minio:
  url: http://localhost:9000
  access-key: minio
  secret-key: minio123
  bucket-name: files

keycloak:
  auth-server-url: http://localhost:8081
  realm: farm-market
  resource: backend
```

### 4. Запуск

```bash
mvn spring-boot:run
```

Приложение будет доступно: `http://localhost:8620`

---

## API Документация

После запуска приложения Swagger UI доступен по адресу:

```
http://localhost:8620/swagger-ui.html
```

### Основные эндпоинты

#### Товары

| Метод    | Эндпоинт             | Описание          |
| -------- | -------------------- | ----------------- |
| `GET`    | `/api/products`      | Список товаров    |
| `GET`    | `/api/products/{id}` | Детали товара     |
| `POST`   | `/api/products`      | Создание товара   |
| `PUT`    | `/api/products/{id}` | Обновление товара |
| `DELETE` | `/api/products/{id}` | Удаление товара   |

#### Заказы

| Метод  | Эндпоинт           | Описание        |
| ------ | ------------------ | --------------- |
| `GET`  | `/api/orders`      | Список заказов  |
| `POST` | `/api/orders`      | Создание заказа |
| `GET`  | `/api/orders/{id}` | Детали заказа   |

#### Корзина

| Метод    | Эндпоинт               | Описание         |
| -------- | ---------------------- | ---------------- |
| `GET`    | `/api/cart`            | Получить корзину |
| `POST`   | `/api/cart/items`      | Добавить товар   |
| `DELETE` | `/api/cart/items/{id}` | Удалить товар    |

#### Категории

| Метод | Эндпоинт                        | Описание         |
| ----- | ------------------------------- | ---------------- |
| `GET` | `/api/categories`               | Список категорий |
| `GET` | `/api/categories/{id}/products` | Товары категории |

---

## Docker

### Сборка образа

```bash
mvn clean package -DskipTests
docker build -t agro-market .
```

### Запуск контейнера

```bash
docker run -p 8620:8620 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/agro \
  -e SPRING_DATASOURCE_PASSWORD=password \
  agro-market
```

### Docker Compose

Для полноценного окружения с PostgreSQL, Keycloak и MinIO используйте Docker Compose:

```yaml
version: "3.8"
services:
  app:
    build: .
    ports:
      - "8620:8620"
    depends_on:
      - postgres
      - minio

  postgres:
    image: postgres:16
    environment:
      POSTGRES_DB: agro
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"

  minio:
    image: minio/minio
    command: server /data --console-address ":9001"
    ports:
      - "9000:9000"
      - "9001:9001"
```

---

## Тестирование

```bash
# Запуск всех тестов
mvn test

# Запуск с отчётом о покрытии
mvn test jacoco:report
```

---

## Мониторинг

Spring Actuator эндпоинты доступны для мониторинга:

```
GET /actuator/health    # Состояние приложения
GET /actuator/metrics   # Метрики
GET /actuator/info      # Информация о приложении
```

---

## Лицензия

Этот проект разработан в рамках дипломной работы.

---

<p align="center">
  <sub>Разработано с использованием Spring Boot</sub>
</p>
