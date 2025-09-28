# Agro-Back

Цифровая платформа онлайн-маркетплейса для аграрного сектора Казахстана.  
Проект разработан на **Java Spring Boot** и предоставляет REST API для работы с пользователями, товарами и заказами.

---

## 🚀 Возможности
- Регистрация и авторизация пользователей (фермеры, покупатели, администраторы)
- Управление товарами (добавление, редактирование, удаление, поиск)
- Формирование и обработка заказов
- Категории сельскохозяйственной продукции
- Поддержка платежей и интеграция со сторонними сервисами
- Панель администратора для управления платформой

---

## 🛠️ Технологии
- **Java 17+**
- **Spring Boot** (Web, Security, Data JPA)
- **Hibernate**
- **PostgreSQL**
- **Maven / Gradle**
- **Docker** (опционально для деплоя)
- **Swagger / OpenAPI** для документации API

---

## 📂 Структура проекта
```
agro-back/
 ├── src/
 │   ├── main/
 │   │   ├── java/com/agro/...
 │   │   │   ├── controller/     # REST-контроллеры
 │   │   │   ├── service/        # Бизнес-логика
 │   │   │   ├── model/          # Сущности JPA
 │   │   │   ├── repository/     # Репозитории
 │   │   │   └── config/         # Конфигурация Spring
 │   │   └── resources/
 │   │       ├── application.yml # Настройки проекта
 │   │       └── schema.sql      # SQL-скрипты
 │   └── test/                   # Тесты
 ├── pom.xml                     # Maven зависимости
 └── README.md                   # Документация
```

---

## ⚙️ Установка и запуск

### 1. Клонирование репозитория
```bash
git clone https://github.com/otkirbeksultanov/agro-back.git
cd agro-back
```

### 2. Настройка базы данных
Создайте PostgreSQL базу:
```sql
CREATE DATABASE agro_market;
```

Обновите настройки подключения в `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/agro_market
    username: postgres
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

### 3. Запуск приложения
```bash
mvn spring-boot:run
```

Приложение будет доступно по адресу:  
👉 `http://localhost:8080`

---

## 📖 API документация
После запуска доступно Swagger UI:  
👉 `http://localhost:8080/swagger-ui.html`

Примеры эндпоинтов:

| Метод | Путь              | Описание                  |
|-------|-------------------|---------------------------|
| POST  | `/api/auth/login` | Авторизация пользователя |
| POST  | `/api/products`   | Добавление товара        |
| GET   | `/api/products`   | Получение списка товаров |
| POST  | `/api/orders`     | Создание заказа          |
| GET   | `/api/orders`     | Список заказов пользователя |

---

## 🧪 Тестирование
Запуск юнит-тестов:
```bash
mvn test
```

---

## 📦 Деплой (Docker)

Пример `Dockerfile`:
```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/agro-back.jar agro-back.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "agro-back.jar"]
```

Сборка и запуск контейнера:
```bash
mvn clean package -DskipTests
docker build -t agro-back .
docker run -p 8080:8080 agro-back
```
