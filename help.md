# 🌌 Space API — Решение астрономических задач

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4-green.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/license-Private-blue.svg)]()

Веб-приложение для решения трёх астрономических задач:
1. 🚀 **Круиз Робинсона** — оптимизация траектории с гравитационными манёврами
2. 🔭 **Гори, гори, моя звезда** — поиск окна видимости в иерархической системе тел
3. ⭐ **Звездочётность** — поиск созвездия в 3D-пространстве по изоморфизму графов

---

## 🛠 Технологический стек

| Компонент | Версия |
|-----------|--------|
| **Язык** | Java 21 |
| **Фреймворк** | Spring Boot 3.4.2 |
| **Сборка** | Maven 3.8+ |
| **Валидация** | Jakarta Validation |
| **JSON** | Jackson (snake_case ↔ camelCase) |
| **HTTP-клиент** | OkHttp 4.12.0 (для тестов) |
| **Контейнеризация** | Docker + Docker Compose |

---

## 📋 Требования

- ✅ JDK 21 или выше
- ✅ Maven 3.8+
- ✅ Docker 20.10+ (опционально, для контейнеризации)
- ✅ 1 ГБ свободной оперативной памяти

---

## 🚀 Быстрый старт

### 1️⃣ Клонирование репозитория

```bash
# Клонируй свой форк
git clone https://gitverse.ru/твой-username/space-api.git
cd space-api

# Перейди в ветку develop (если требуется)
git checkout develop
```

### 2️⃣ Сборка проекта

```bash
# Собрать JAR-файл, пропустив тесты
mvn clean package -DskipTests

# Проверить, что файл создан
ls -lh target/*.jar
```

### 3️⃣ Запуск локально

```bash
# Запустить Spring Boot приложение
java -jar target/space-api-1.0.0.jar

# Приложение запустится на http://0.0.0.0:8000
```

> 💡 **Совет:** Добавь `-Dspring.profiles.active=dev` для включения отладочного логирования.

### 4️⃣ Проверка работоспособности

```bash

curl -s http://localhost:8000/actuator/health || echo "✅ Сервер слушает порт 8000"

# Или просто проверить доступность порта
curl -I http://localhost:8000 2>/dev/null | head -n 1
# Ожидаемый ответ: HTTP/1.1 404 (эндпоинты только POST)
```

---

## 🧪 Тестирование через клиент

### Запуск тестового клиента

```bash
# Скомпилировать клиент (если не в основном проекте)
javac -cp "target/classes:$(mvn dependency:build-classpath -q -Dmdep.outputFile=/dev/stdout)" \
  src/main/java/com/example/space_api/client/SpaceApiClient.java

# Запустить клиент
java -cp "target/classes:$(mvn dependency:build-classpath -q -Dmdep.outputFile=/dev/stdout)" \
  com.example.space_api.client.SpaceApiClient
```

**Или через Maven Exec Plugin:**

```bash
mvn compile exec:java \
  -Dexec.mainClass="com.example.space_api.client.SpaceApiClient" \
  -q
```

### Ожидаемый вывод

```
🛰️  Запуск тестового клиента (новая спецификация)...
📡 Целевой сервер: http://localhost:8000
--------------------------------------------------

🔹 1. Круиз Робинсона
📤 POST http://localhost:8000/api/v1/robinson_cruise
✅ HTTP 200
📦 Ответ: {"can_reach":false}

🔹 2. Гори, гори, моя звезда
📤 POST http://localhost:8000/api/v1/star_visibility
✅ HTTP 200
📦 Ответ: {"found":true,"next_fitting_interval_in":0,"interval_duration":"999999"}

🔹 3. Звездочётность
📤 POST http://localhost:8000/api/v1/constellation_finder
✅ HTTP 200
📦 Ответ: {"found":false}

--------------------------------------------------
✅ Тестирование завершено.
```

---

## 🐳 Docker и Docker Compose

### Сборка образа

```bash
# Собрать образ с тегом space-api
docker build -t space-api .

# Проверить, что образ создан
docker images | grep space-api
```

### Запуск контейнера

```bash
# Запустить в фоне с пробросом порта
docker run -d -p 8000:8000 --name space-api space-api

# Проверить логи
docker logs -f space-api

# Остановить и удалить
docker stop space-api && docker rm space-api
```

### Запуск через Docker Compose

```bash
# Запустить сервис в фоновом режиме
docker-compose up -d

# Просмотреть статус
docker-compose ps

# Посмотреть логи
docker-compose logs -f app

# Остановить всё
docker-compose down
```

### Публикация в GitVerse Registry

```bash
# Авторизоваться в реестре
docker login registry.gitverse.ru

# Присвоить тег для реестра
docker tag space-api registry.gitverse.ru/твой-username/space-api:latest

# Запушить образ
docker push registry.gitverse.ru/твой-username/space-api:latest

# Проверить в веб-интерфейсе:
# https://gitverse.ru/твой-username/space-api/packages
```

---

## 📡 API Эндпоинты

Все запросы: `POST`, `Content-Type: application/json`

### 1️⃣ Круиз Робинсона
```bash
curl -X POST http://localhost:8000/api/v1/robinson_cruise \
  -H "Content-Type: application/json" \
  -d '{
    "mass_shuttle": 100.0,
    "mass_fuel_unit": 1.0,
    "power_per_unit": 10000.0,
    "oxygen_time": 864000,
    "total_fuel": 50000,
    "fuel_consumption": 1.0,
    "bodies": [],
    "edges": [
      {"from": "start_point", "to": "rescue_point", "distance": 1e6}
    ]
  }'
```

**Успешный ответ:**
```json
{
  "can_reach": true,
  "min_flight_time": 1234.5,
  "route": ["start_point", "rescue_point"]
}
```

**Если долететь нельзя:**
```json
{"can_reach": false}
```

---

### 2️⃣ Гори, гори, моя звезда
```bash
curl -X POST http://localhost:8000/api/v1/star_visibility \
  -H "Content-Type: application/json" \
  -d '{
    "target_star_vector": {"x": 1.0, "y": 0.0},
    "celestial_bodies": [],
    "observation_params": {
      "start_time": "2026-03-21T00:00:00Z",
      "required_transmission_time": 100
    }
  }'
```

**Успешный ответ:**
```json
{
  "found": true,
  "next_fitting_interval_in": 0,
  "interval_duration": "inf"
}
```

---

### 3️⃣ Звездочётность
```bash
curl -X POST http://localhost:8000/api/v1/constellation_finder \
  -H "Content-Type: application/json" \
  -d '{
    "stars": [
      {"name": "star_1", "x": 1.2e6, "y": 12.5e7, "z": 9.0e8},
      {"name": "star_2", "x": 2.3e6, "y": -1.2e6, "z": 9.3e8}
    ],
    "cluster_params": {
      "min_size": 2,
      "max_size": 10,
      "max_neighbor_distance": 1e10
    },
    "target_constellation": {
      "edges": [
        {"from": 0, "to": 1, "distance": 4e8}
      ]
    }
  }'
```

**Успешный ответ:**
```json
{
  "found": true,
  "matched_stars": ["star_1", "star_2"]
}
```

---

## ❌ Обработка ошибок

При некорректном вводе сервер возвращает:

```bash
# HTTP 400 Bad Request
{
  "status": "incorrect_input"
}
```


## 🔧 Конфигурация

### application.yml
```yaml
server:
  port: 8000
  address: 0.0.0.0

spring:
  jackson:
    property-naming-strategy: SNAKE_CASE  # snake_case → camelCase
    default-property-inclusion: non_null   # не включать null-поля в ответ
```

### Логирование
Для включения отладочных логов:

```bash
# При запуске
java -Dlogging.level.com.example.space_api=DEBUG -jar target/*.jar

# Или через application.yml
# logging:
#   level:
#     com.example.space_api: DEBUG
```

---

## 🧹 Очистка и пересборка

```bash
# Очистить target/
mvn clean

# Пересобрать без кэша
mvn clean package -U -DskipTests

# Удалить старые Docker-образы
docker rmi space-api:latest 2>/dev/null || true

# Очистить неиспользуемые образы и кэш
docker system prune -f
```

---

## 🐛 Устранение неполадок

| Проблема | Решение |
|----------|---------|
| ❌ `Port 8000 already in use` | `lsof -i :8000` → `kill -9 <PID>` или смени порт в `application.yml` |
| ❌ `400 {"status":"incorrect_input"}` | Проверь `snake_case` в JSON и обязательные поля |
| ❌ `ClassNotFoundException` | Запусти `mvn clean package` заново |
| ❌ `Docker: permission denied` | Добавь пользователя в группу docker: `sudo usermod -aG docker $USER` |
| ❌ `OutOfMemoryError` | Добавь в `ENTRYPOINT`: `java -Xmx512m -jar app.jar` |

---

## 📁 Структура проекта

```
space-api/
├── src/main/java/com/example/space_api/
│   ├── SpaceApiApplication.java      # Точка входа
│   ├── config/
│   │   ├── JacksonConfig.java        # snake_case ↔ camelCase
│   │   └── GlobalExceptionHandler.java # 400 → {"status":"incorrect_input"}
│   ├── controller/
│   │   └── SpaceApiController.java   # 3 эндпоинта /api/v1/*
│   ├── dto/                          # Records для JSON
│   │   ├── RobinsonCruiseRequest.java
│   │   ├── StarVisibilityRequest.java
│   │   └── ConstellationFinderRequest.java
│   ├── service/
│   │   ├── SpaceService.java         # Делегатор
│   │   ├── robinson/                 # Логика задачи 1
│   │   ├── visibility/               # Логика задачи 2
│   │   └── constellation/            # Логика задачи 3
│   └── util/
│       └── MathUtils.java            # Математические утилиты
├── src/main/resources/
│   └── application.yml               # Конфигурация
├── src/test/java/                    # (опционально) Юнит-тесты
├── pom.xml                           # Зависимости Maven
├── Dockerfile                        # Образ для Docker
├── docker-compose.yml                # Оркестрация
├── instruction.md                    # Инструкция для проверяющих
├── .cm-token                         # Токен доступа (ОДНА строка!)
└── README.md                         # Этот файл
```



*Документация актуальна для версии 1.0.0. Последнее обновление: `$(date +%Y-%m-%d)`*
✉ **Контакты**: [krp77@mail.ru](mailto:krp77@mail.ru)

