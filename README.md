# 📬 Notification Service

Backend сервис уведомлений, реализованный на Kotlin + Spring Boot с использованием Kafka (Aiven), PostgreSQL и Outbox Pattern.

---

# 🚀 Описание проекта

Сервис обрабатывает события (например, платежи), создает уведомления и гарантированно доставляет их через Kafka с использованием Outbox Pattern.

---

# 🧱 Стек технологий

* Kotlin
* Spring Boot
* Spring Data JPA
* PostgreSQL
* Kafka (Aiven)
* Jackson
* Maven

---

# ⚙️ Архитектура

```
Payment Service → Kafka → Notification Service
                         ↓
                  NotificationService
                         ↓
                PostgreSQL (notifications)
                         ↓
                    Outbox Table
                         ↓
                 Outbox Scheduler
                         ↓
                       Kafka
```

---

# 📦 Основные компоненты

## 1. NotificationService

* Создание уведомлений
* Обработка событий платежей
* Сохранение в БД
* Запись событий в Outbox

## 2. Kafka Consumer

* Получает события платежей
* Передает их в сервис

## 3. Outbox Scheduler

* Читает события из outbox таблицы
* Отправляет в Kafka
* Обновляет статус

## 4. Repository слой

* NotificationRepository
* OutboxRepository

---

# 📡 API

## Получить уведомления пользователя

```
GET /api/notifications/user/{userId}
```

## Получить по статусу

```
GET /api/notifications/status?status=PENDING
```

## Пагинация

```
GET /api/notifications?page=0&size=10
```

## Создать уведомление

```
POST /api/notifications
```

```json
{
  "userId": "uuid",
  "type": "PAYMENT_SUCCESS",
  "message": "Payment successful"
}
```

## Обновить статус

```
PATCH /api/notifications/{id}/status?status=SENT
```

## Пометить как прочитанное

```
PATCH /api/notifications/{id}/read
```

## Удалить

```
DELETE /api/notifications/{id}
```

# 🔄 Outbox Pattern

1. Сохраняем notification в БД
2. Создаем outbox событие
3. Scheduler отправляет событие в Kafka
4. После успешной отправки статус обновляется

Плюсы:

* Гарантия доставки
* Нет потери событий
* Транзакционная согласованность

---


# 📊 Возможные улучшения

* Retry механизм
* Dead Letter Queue (DLQ)
* Email/SMS отправка
* WebSocket для real-time уведомлений
* Метрики и мониторинг

---

# 💡 Цель проекта

Демонстрация:

* работы с Kafka
* реализации Outbox Pattern
* построения микросервисной архитектуры
* написания production-ready backend кода


