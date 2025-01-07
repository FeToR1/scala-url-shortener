# URL Shortener Service

## Описание

**URL Shortener Service** — это сервис для сокращения длинных URL-адресов. Пользователи могут создавать короткие ссылки, управлять ими и получать оригинальные URL по сокращенным ссылкам. Также предусмотрен административный функционал для управления пользователями и ссылками.

### Основные возможности

- **Сокращение URL-адресов**.
- **Получение оригинального URL** по короткой ссылке.
- **Управление ссылками** для авторизованных пользователей.
- **Управление пользователями и ссылками** для администраторов.

### Swagger UI

Полная документация API доступна через интерфейс Swagger по адресу [`/docs`](http://localhost:8080/docs).

---

## Развертывание

### С помощью Docker Compose

Убедитесь, что у вас установлены **Docker** и **Docker Compose**.

1. **Запустите сервис с помощью Docker Compose**:

   ```bash
   docker-compose up
   ```

   Сервис будет запущен на `http://localhost:8080`.

---

## API Методы

### Ссылки

#### **Создать сокращенную ссылку**

```bash
curl -X 'POST' \
  'http://localhost:8080/links' \
  -H 'accept: application/json' \
  -H 'Authorization: Bearer <jwt token>' \
  -H 'Content-Type: application/json' \
  -d '{
    "originalUrl": "https://example.com"
  }'
```

**Доступ**: Только авторизованные пользователи.

---

#### **Удалить ссылку пользователя**

```bash
curl -X 'DELETE' \
  'http://localhost:8080/links/<linkId>' \
  -H 'accept: application/json' \
  -H 'Authorization: Bearer <jwt token>'
```

**Доступ**: Только авторизованные пользователи.

---

#### **Получить все ссылки пользователя**

```bash
curl -X 'GET' \
  'http://localhost:8080/links/all' \
  -H 'accept: application/json' \
  -H 'Authorization: Bearer <jwt token>'
```

**Доступ**: Только авторизованные пользователи.

---

#### **Получить конкретную ссылку пользователя**

```bash
curl -X 'GET' \
  'http://localhost:8080/links/<linkId>' \
  -H 'accept: application/json' \
  -H 'Authorization: Bearer <jwt token>'
```

**Доступ**: Только авторизованные пользователи.

---

#### **Получить оригинальный URL по сокращенной ссылке**

```bash
curl -X 'GET' \
  'http://localhost:8080/short/<shortId>' \
  -H 'accept: application/json'
```

**Доступ**: Доступно для всех пользователей.

---

#### **Получить все ссылки (административный доступ)**

```bash
curl -X 'GET' \
  'http://localhost:8080/admin/links/all' \
  -H 'accept: application/json' \
  -H 'Authorization: Bearer <jwt token>'
```

**Доступ**: Только администраторы.

---

### Пользователи

#### **Регистрация нового пользователя**

```bash
curl -X 'POST' \
  'http://localhost:8080/auth/register' \
  -H 'accept: application/json' \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'
```

**Доступ**: Доступно для всех пользователей.

---

#### **Авторизация (получение токена)**

```bash
curl -X 'POST' \
  'http://localhost:8080/auth/login' \
  -H 'accept: application/json' \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'
```

**Доступ**: Доступно для всех пользователей.

---

#### **Создание пользователя (административный доступ)**

```bash
curl -X 'POST' \
  'http://localhost:8080/admin/users' \
  -H 'accept: application/json' \
  -H 'Authorization: Bearer <jwt token>' \
  -H 'Content-Type: application/json' \
  -d '{
    "email": "admin@example.com",
    "password": "adminpass",
    "isAdmin": true
  }'
```

**Доступ**: Только администраторы.

---

#### **Получить всех пользователей (административный доступ)**

```bash
curl -X 'GET' \
  'http://localhost:8080/admin/users/all' \
  -H 'accept: application/json' \
  -H 'Authorization: Bearer <jwt token>'
```

**Доступ**: Только администраторы.

---

#### **Получить информацию о пользователе по email**

```bash
curl -X 'GET' \
  'http://localhost:8080/admin/users/<email>' \
  -H 'accept: application/json' \
  -H 'Authorization: Bearer <jwt token>'
```

**Доступ**: Только администраторы.

---

#### **Удалить пользователя по email**

```bash
curl -X 'DELETE' \
  'http://localhost:8080/admin/users/<email>' \
  -H 'accept: application/json' \
  -H 'Authorization: Bearer <jwt token>'
```

**Доступ**: Только администраторы.

---

### Примечание

Для выполнения запросов, требующих авторизации, необходимо передавать JWT-токен в заголовке:

```
Authorization: Bearer <jwt token>
```

Токен можно получить через метод авторизации `/auth/login` и `/auth/register`.

---