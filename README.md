# Food Delivery App

Мобильное приложение для заказа еды с микросервисной архитектурой.  
Авторизация, меню, корзина, оформление заказа.

## 🛠 Технологии

- **Android**: Kotlin, Android Studio, Retrofit
- **Бэкенд**: Java, Spring Boot, JWT, PostgreSQL
- **Инфраструктура**: Docker

## 🗂 Структура

food-delivery-app/
├── backend/
│   ├── auth-service/
│   ├── menu-service/
│   └── order-service/
├── frontend/
│   └── android-app/
└── docker-compose.yml

## 🚀 Запуск

1. **Запустите базу данных:**
   ```bash
   docker-compose up postgres

2. Запустите сервисы (в отдельных окнах):
   ./gradlew bootRun
   (в папках auth-service, menu-service, order-service)
   
4. Запустите Android-приложение в Android Studio.
