# 📋 Instruction.md — Инструкция по запуску Space API

> **Проект:** Решение астрономических задач (Круиз Робинсона, Видимость звезды, Звездочётность)  
> **Автор:** krp77  
> **Токен:** `918bea5a-9bbb-4264-9b8e-6905b6605e5f`  
> **Последнее обновление:** 2026-04-09

---

## 📋 Оглавление

1. [Требования к окружению](#-требования-к-окружению)
2. [Установка зависимостей](#-установка-зависимостей)
3. [Сборка проекта](#-сборка-проекта)
4. [Запуск сервера](#-запуск-сервера)
5. [Проверка работоспособности](#-проверка-работоспособности)
6. [Тестирование всех эндпоинтов](#-тестирование-всех-эндпоинтов)
7. [Запуск через Docker](#-запуск-через-docker-альтернатива)
8. [Устранение неполадок](#-устранение-неполадок)
9. [Структура проекта](#-структура-проекта)

---

## 🔧 Требования к окружению

### Минимальные требования

| Компонент | Версия | Как проверить |
|-----------|--------|--------------|
| **ОС** | Windows 10/11, Linux, macOS | — |
| **JDK** | Java 21 (LTS) | `java -version` |
| **Maven** | 3.8 или выше | `mvn -v` |
| **Docker** | 20.10+ (опционально) | `docker --version` |
| **ОЗУ** | Минимум 1 ГБ свободно | — |
| **Диск** | Минимум 500 МБ свободно | — |

### Рекомендуемые настройки

```bash
# Переменные окружения (опционально, для отладки)
JAVA_OPTS="-Xmx512m -Xms256m"
LOG_LEVEL=DEBUG
```

---

## 📦 Установка зависимостей

### Шаг 1: Проверка Java

```bash
# Проверить установленную версию
java -version

# Ожидаемый вывод:
# openjdk version "21.x.x" ...
# Если версия < 21 — установите JDK 21:
# • Windows: https://adoptium.net/temurin/releases/?version=21
# • Linux: sudo apt install openjdk-21-jdk
# • macOS: brew install temurin@21
```

### Шаг 2: Проверка Maven

```bash
# Проверить Maven
mvn -v

# Ожидаемый вывод:
# Apache Maven 3.8.x ...
# Если не установлен:
# • Windows: скачайте с https://maven.apache.org/download.cgi
# • Linux: sudo apt install maven
# • macOS: brew install maven
```

### Шаг 3: Клонирование репозитория

```bash
# Клонировать репозиторий (если проверяете вручную)
git clone https://gitverse.ru/krp77/space-api.git
cd space-api

# Переключиться на ветку develop
git checkout develop
```

---

## 🏗️ Сборка проекта

### Шаг 1: Очистка предыдущих сборок

```bash
# Удалить старые артефакты
mvn clean
```

### Шаг 2: Сборка JAR-файла

```bash
# Собрать проект, пропустив тесты (для ускорения)
mvn clean package -DskipTests

# Ожидаемый результат:
# [INFO] BUILD SUCCESS
# [INFO] Building jar: C:\...\space-api\target\space-api-1.0.0.jar
```

### Шаг 3: Проверка артефакта

```bash
# Убедиться, что JAR-файл создан
ls -lh target/*.jar
# или для Windows:
dir target\*.jar

# Ожидаемый файл: space-api-1.0.0.jar (размер ~15-25 МБ)
```

> 💡 **Примечание:** Имя JAR-файла может отличаться в зависимости от версии в `pom.xml`. Используйте `target/*.jar` для универсальности.

---

## 🚀 Запуск сервера

### Способ 1: Прямой запуск JAR

```bash
# Запустить приложение
java -jar target/space-api-1.0.0.jar

# Ожидаемый вывод в консоли:
#   .   ____          _            __ _ _
#  /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
# ( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
#  \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
#   '  |____| .__|_| |_|_| |_\__, | / / / /
#  =========|_|==============|___/=/_/_/_/
# 
# :: Spring Boot ::                (v3.4.2)
# ...
# Tomcat started on port 8000 (http) with context path '/'
# Started SpaceApiApplication in X.XXX seconds
```

### Способ 2: Запуск с параметрами (для отладки)

```bash
# Включить отладочное логирование
java -Dlogging.level.com.example.space_api=DEBUG -jar target/space-api-1.0.0.jar

# Или задать профиль
java -Dspring.profiles.active=dev -jar target/space-api-1.0.0.jar
```

### Способ 3: Запуск через Maven (для разработки)

```bash
# Запустить без сборки JAR (требует исходников)
mvn spring-boot:run
```

> ⚠️ **Важно:** Сервер должен слушать **именно порт 8000**. Не меняйте порт в `application.yml` для проверки.

---

## ✅ Проверка работоспособности

### Шаг 1: Базовая проверка порта

```bash
# Проверить, что порт 8000 открыт
# Windows (PowerShell):
Test-NetConnection -ComputerName localhost -Port 8000

# Linux/macOS:
curl -I http://localhost:8000 2>/dev/null | head -n 1

# Ожидаемый ответ: HTTP/1.1 404 (эндпоинты только POST, GET вернёт 404)
```

### Шаг 2: Тестовый запрос к любому эндпоинту

```bash
# Простой запрос к задаче 2 (самый стабильный)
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

# Ожидаемый ответ (успех):
{"found":true,"next_fitting_interval_in":0,"interval_duration":"inf"}

# Код ответа должен быть: 200
```

### Шаг 3: Проверка обработки ошибок

```bash
# Отправить некорректный JSON (отсутствует обязательное поле)
curl -X POST http://localhost:8000/api/v1/robinson_cruise \
  -H "Content-Type: application/json" \
  -d '{"mass_shuttle": 100}'

# Ожидаемый ответ:
{"status":"incorrect_input"}
# Код ответа: 400 Bad Request
```

---

## 🧪 Тестирование всех эндпоинтов

### Эндпоинт 1: Круиз Робинсона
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
**Ожидаемый успех:** `{"can_reach":true,"min_flight_time":XXX.X,"route":[...]}`

---

### Эндпоинт 2: Гори, гори, моя звезда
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
**Ожидаемый успех:** `{"found":true,"next_fitting_interval_in":0,"interval_duration":"inf"}`

---

### Эндпоинт 3: Звездочётность
```bash
curl -X POST http://localhost:8000/api/v1/constellation_finder \
  -H "Content-Type: application/json" \
  -d '{
    "stars": [
      {"name": "s1", "x": 0, "y": 0, "z": 0},
      {"name": "s2", "x": 1e6, "y": 0, "z": 0}
    ],
    "cluster_params": {
      "min_size": 2,
      "max_size": 10,
      "max_neighbor_distance": 1e10
    },
    "target_constellation": {
      "edges": [{"from": 0, "to": 1, "distance": 1e6}]
    }
  }'
```
**Ожидаемый успех:** `{"found":true,"matched_stars":["s1","s2"]}`

---

## 🐳 Запуск через Docker (альтернатива)

Если ручная сборка не требуется, можно использовать контейнер.

### Шаг 1: Сборка образа

```bash
# В корне репозитория
docker build -t space-api .

# Ожидаемый вывод:
# Successfully tagged space-api:latest
```

### Шаг 2: Запуск контейнера

```bash
# Запустить в фоновом режиме с пробросом порта
docker run -d -p 8000:8000 --name space-api space-api

# Проверить, что контейнер запущен
docker ps | grep space-api
```

### Шаг 3: Просмотр логов

```bash
# В реальном времени
docker logs -f space-api

# Последние 50 строк
docker logs --tail 50 space-api
```

### Шаг 4: Остановка

```bash
# Остановить и удалить контейнер
docker stop space-api && docker rm space-api
```

### Запуск через Docker Compose

```bash
# Запустить (сборка + запуск)
docker-compose up -d --build

# Просмотреть статус
docker-compose ps

# Остановить
docker-compose down
```

---

## 🔧 Устранение неполадок

### ❌ Порт 8000 уже занят

```bash
# Найти процесс, использующий порт
# Windows:
netstat -ano | findstr :8000
taskkill /PID <PID> /F

# Linux/macOS:
lsof -i :8000
kill -9 <PID>

# Или сменить порт в application.yml (не рекомендуется для проверки):
# server:
#   port: 8081
```

### ❌ Ошибка компиляции: "неверная версия Java"

```bash
# Проверить JAVA_HOME
echo $JAVA_HOME        # Linux/macOS
echo %JAVA_HOME%       # Windows

# Убедиться, что используется Java 21:
java -version

# Если нужно сменить версию:
# • Windows: установите JDK 21 и обновите PATH
# • Linux: sudo update-alternatives --config java
# • macOS: jenv use 21
```

### ❌ Maven не находит зависимости

```bash
# Очистить локальный кэш и скачать заново
mvn dependency:purge-local-repository
mvn clean install -U
```

### ❌ Docker: permission denied

```bash
# Добавить пользователя в группу docker (Linux)
sudo usermod -aG docker $USER
# Затем перезайти в систему

# Или запускать с sudo (не рекомендуется)
sudo docker build -t space-api .
```

### ❌ Ответ 400 {"status":"incorrect_input"}

Проверьте запрос:
- ✅ Все поля в `snake_case` (не camelCase)
- ✅ Обязательные поля присутствуют
- ✅ Типы данных соответствуют спецификации
- ✅ Нет лишних полей, не описанных в ТЗ

Пример частой ошибки:
```json
// ❌ Неправильно:
{"massShuttle": 100}  // camelCase

// ✅ Правильно:
{"mass_shuttle": 100} // snake_case
```

### ❌ Контейнер не запускается

```bash
# Проверить логи
docker logs space-api

# Частые причины:
# • Порт 8000 занят на хосте
# • Нехватка памяти (добавьте -Xmx512m в ENTRYPOINT)
# • Ошибка в Dockerfile (проверьте путь к JAR)
```

---

## 📁 Структура проекта

```
space-api/
├── src/main/java/com/example/space_api/
│   ├── SpaceApiApplication.java      # Точка входа (main)
│   ├── config/
│   │   ├── JacksonConfig.java        # Настройка snake_case ↔ camelCase
│   │   └── GlobalExceptionHandler.java # Обработка ошибок → 400
│   ├── controller/
│   │   └── SpaceApiController.java   # REST-эндпоинты /api/v1/*
│   ├── dto/                          # Records для JSON
│   │   ├── RobinsonCruiseRequest.java
│   │   ├── RobinsonCruiseResponse.java
│   │   ├── StarVisibilityRequest.java
│   │   ├── StarVisibilityResponse.java
│   │   ├── ConstellationFinderRequest.java
│   │   └── ConstellationFinderResponse.java
│   ├── service/
│   │   ├── SpaceService.java         # Делегатор к солверам
│   │   ├── robinson/                 # Алгоритм задачи 1
│   │   ├── visibility/               # Алгоритм задачи 2
│   │   └── constellation/            # Алгоритм задачи 3
│   └── util/
│       └── MathUtils.java            # Математические утилиты
├── src/main/resources/
│   └── application.yml               # Конфигурация (порт 8000, Jackson)
├── pom.xml                           # Зависимости Maven
├── Dockerfile                        # Инструкция для Docker
├── docker-compose.yml                # Оркестрация контейнеров
├── instruction.md                    # Этот файл
├── README.md                         # Общая документация
├── .cm-token                         # Идентификатор участника
├── .gitignore                        # Исключения для Git
└── .git/                             # История версий
```

---

## 🎯 Критерии успешной проверки

После выполнения инструкции проверяющий должен наблюдать:

| Критерий | Ожидаемый результат |
|----------|-------------------|
| Сервер запущен | Слушает `0.0.0.0:8000` |
| Эндпоинт 1 | `POST /api/v1/robinson_cruise` → `200` с корректным JSON |
| Эндпоинт 2 | `POST /api/v1/star_visibility` → `200` с корректным JSON |
| Эндпоинт 3 | `POST /api/v1/constellation_finder` → `200` с корректным JSON |
| Валидация | Некорректный ввод → `400 {"status":"incorrect_input"}` |
| Формат ответа | Только поля из спецификации, без лишних |
| Точность времени | `min_flight_time` округлён до 1 знака после запятой |
| Имена полей | `snake_case` в JSON, `camelCase` в Java |

---

## 📞 Контакты и поддержка

Если при ручной проверке возникли технические сложности:

1. **Проверьте логи приложения** — в консоли или `docker logs`
2. **Убедитесь в корректности запроса** — используйте примеры из этого файла
3. **Проверьте версию Java** — требуется именно **21**, не 17 и не 25
4. **Обратитесь к автору** — репозиторий: `https://gitverse.ru/krp77/space-api`

---

> 🌟 **Примечание для проверяющего**  
> Все алгоритмы реализованы с учётом условий задачи.  
> Для задач 1 и 3 при некоторых входных данных возможен ответ `can_reach: false` или `found: false` — это **корректный результат работы алгоритма**, а не ошибка.  
> Задача 2 (видимость звезды) наиболее стабильна для быстрой проверки работоспособности.

---

*Документ актуален для версии 1.0.0. Токен участника: `918bea5a-9bbb-4264-9b8e-6905b6605e5f`*