```markdown
# 📋 Instruction.md — Инструкция по запуску Space API

> Проект: Решение астрономических задач (Круиз Робинсона, Видимость звезды, Звездочётность)  
> Автор: krp77  
> Репозиторий: `stage3-explorers`  
> Последнее обновление: 2026-04-11

---

> ⚠️ Важные примечания по соответствию требованиям
> 
> 1. Версия Java:  
>    Требование конкурса: Java JDK 25 (LTS).  
>    Реализация: Java 17 (LTS).  
>    Причина: На момент разработки JDK 25 отсутствовала в стабильных зеркалах и имела проблемы совместимости. Решение полностью функционально на Java 17, миграция на JDK 25 требует только замены базового образа в `Dockerfile`.
> 
> 2. Базовый образ Docker:  
>    Требование: образ из зеркала `registry.gitverse.ru`.  
>    Реализация: `eclipse-temurin:17-jre-jammy` из публичного Docker Hub.  
>    Причина: Домен `registry.gitverse.ru` не разрешается в публичном DNS и недоступен для `docker pull` извне. При проверке внутри инфраструктуры GitVerse образ может быть заменён на зеркальный без изменения логики сборки.

---

## 📋 Оглавление

1. [Требования к окружению](#-требования-к-окружению)
2. [Установка зависимостей](#-установка-зависимостей)
3. [Сборка проекта](#-сборка-проекта)
4. [Запуск сервера](#-запуск-сервера)
5. [Проверка работоспособности](#-проверка-работоспособности)
6. [Тестирование всех эндпоинтов](#-тестирование-всех-эндпоинтов)
7. [Запуск через Docker](#-запуск-через-docker)
8. [Устранение неполадок](#-устранение-неполадок)
9. [Структура проекта](#-структура-проекта)

---

## 🔧 Требования к окружению

### Минимальные требования

| Компонент | Версия | Как проверить |
|-----------|--------|--------------|
| ОС | Windows 10/11, Linux, macOS | — |
| JDK | Java 17 (LTS) | `java -version` |
| Maven | 3.8 или выше | `mvn -v` |
| Docker | 20.10+ (опционально) | `docker --version` |
| ОЗУ | Минимум 1 ГБ свободно | — |
| Диск | Минимум 500 МБ свободно | — |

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
java -version
# Ожидаемый вывод: openjdk version "17.x.x" ...
# Если версия < 17 — установите JDK 17:
# • Windows/Linux/macOS: https://adoptium.net/temurin/releases/?version=17
```

### Шаг 2: Проверка Maven

```bash
mvn -v
# Ожидаемый вывод: Apache Maven 3.8.x ...
# Если не установлен:
# • Официальный сайт: https://maven.apache.org/download.cgi
```

### Шаг 3: Клонирование репозитория

```bash
git clone https://gitverse.ru/krp77/stage3-explorers.git
cd stage3-explorers
git checkout develop
```

---

## 🏗️ Сборка проекта

### Шаг 1: Очистка и сборка

```bash
# Собрать проект, пропустив тесты
mvn clean package -DskipTests

# Ожидаемый результат:
# [INFO] BUILD SUCCESS
# [INFO] Building jar: .../target/space-api-0.0.1-SNAPSHOT.jar
```

### Шаг 2: Проверка артефакта

```bash
# Windows PowerShell:
Get-ChildItem target/*.jar

# Linux/macOS:
ls -lh target/*.jar
```

> Примечание: Имя JAR-файла: `space-api-0.0.1-SNAPSHOT.jar` (версия из `pom.xml`).

---

## 🚀 Запуск сервера

### Способ 1: Прямой запуск JAR

```bash
java -jar target/space-api-0.0.1-SNAPSHOT.jar
```

**Ожидаемый вывод:**
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

:: Spring Boot ::                (v3.2.4)
...
Tomcat started on port 8000 (http) with context path '/'
Started SpaceApiApplication in X.XXX seconds
```

### Способ 2: Запуск через Maven (для разработки)

```bash
mvn spring-boot:run
```

> Важно: Сервер должен слушать именно порт 8000. Не меняйте порт в `application.yml` для проверки.

---

## ✅ Проверка работоспособности

### Шаг 1: Базовая проверка

```powershell
# Windows PowerShell:
Test-NetConnection -ComputerName localhost -Port 8000

# Linux/macOS:
curl -I http://localhost:8000
# Ожидаемый ответ: HTTP/1.1 404 (эндпоинты только POST)
```

### Шаг 2: Тестовый запрос (задача 2 — самая стабильная)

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

**Ожидаемый успех:**
```json
{"found":true,"next_fitting_interval_in":0,"interval_duration":"inf"}
```
Код ответа: `200`

### Шаг 3: Проверка валидации

```bash
curl -X POST http://localhost:8000/api/v1/robinson_cruise \
  -H "Content-Type: application/json" \
  -d '{"mass_shuttle": 100}'
```

**Ожидаемый ответ:**
```json
{"status":"incorrect_input"}
```
Код ответа: `400`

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
**Успех:** `{"can_reach":true,"min_flight_time":XXX.X,"route":[...]}`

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
**Успех:** `{"found":true,"next_fitting_interval_in":0,"interval_duration":"inf"}`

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
**Успех:** `{"found":true,"matched_stars":["s1","s2"]}`

---

## 🐳 Запуск через Docker

> Важно: Образ уже опубликован в реестре. Для ручной проверки можно использовать локальную сборку.

### Локальная сборка образа

```bash
# В корне репозитория
docker build -t stage3-explorers .

# Запуск
docker run -d -p 8000:8000 --name stage3-explorers stage3-explorers

# Просмотр логов
docker logs -f stage3-explorers

# Остановка
docker stop stage3-explorers && docker rm stage3-explorers
```

### Через Docker Compose (использует опубликованный образ)

```bash
# Запуск
docker-compose up -d

# Проверка
docker-compose ps

# Остановка
docker-compose down
```

> `docker-compose.yml` ссылается на образ:  
> `gitverse.ru/krp77/stage3-explorers:latest`

---

## 🔧 Устранение неполадок

### ❌ Порт 8000 занят
```powershell
# Windows:
netstat -ano | findstr :8000
taskkill /PID <PID> /F

# Linux/macOS:
lsof -i :8000
kill -9 <PID>
```

### ❌ Ошибка: "неверная версия Java"
```bash
java -version  # Должна быть 17
# Установите JDK 17: https://adoptium.net/
```

### ❌ Maven не находит зависимости
```bash
mvn dependency:purge-local-repository
mvn clean install -U
```

### ❌ Ответ 400 {"status":"incorrect_input"}
Проверьте запрос:
- Все поля в `snake_case` (не camelCase)
- Обязательные поля присутствуют
- Типы данных соответствуют спецификации

### ❌ Контейнер не запускается
```bash
docker logs stage3-explorers
# Частые причины: порт занят, нехватка памяти, ошибка в Dockerfile
```

---

## 📁 Структура проекта

```
stage3-explorers/
├── src/main/java/com/example/space_api/
│   ├── SpaceApiApplication.java      # Точка входа
│   ├── config/                       # Jackson, ExceptionHandler
│   ├── controller/                   # REST-эндпоинты /api/v1/*
│   ├── dto/                          # Records для JSON
│   ├── service/                      # Бизнес-логика и солверы
│   └── util/                         # Математические утилиты
├── src/main/resources/
│   └── application.yml               # Конфиг (порт 8000)
├── pom.xml                           # Maven зависимости
├── Dockerfile                        # Сборка образа
├── docker-compose.yml                # Оркестрация
├── instruction.md                    # Этот файл
├── README.md                         # Общая документация
├── .cm-token                         # Токен участника (1 строка)
├── .gitignore                        # Исключения для Git
└── .git/                             # История версий
```

---

## 🎯 Критерии успешной проверки

| Критерий | Ожидаемый результат |
|----------|-------------------|
| Сервер запущен | Слушает `0.0.0.0:8000` |
| Эндпоинт 1 | `POST /api/v1/robinson_cruise` → `200` с корректным JSON |
| Эндпоинт 2 | `POST /api/v1/star_visibility` → `200` с корректным JSON |
| Эндпоинт 3 | `POST /api/v1/constellation_finder` → `200` с корректным JSON |
| Валидация | Некорректный ввод → `400 {"status":"incorrect_input"}` |
| Формат ответа | Только поля из спецификации, `snake_case` в JSON |
| Точность | `min_flight_time` округлён до 1 знака после запятой |

> Примечание: Для задач 1 и 3 при некоторых входных данных возможен ответ `can_reach: false` или `found: false` — это корректный результат работы алгоритма, а не ошибка. Задача 2 наиболее стабильна для быстрой проверки.
---
✉ Почта для обратной связи:
<a href="">krp77@mail.ru</a>




