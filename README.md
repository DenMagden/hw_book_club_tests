<h1 align="center">API-тесты Book Club</h1>

<p align="center">
  <img alt="Java 17" src="https://img.shields.io/badge/Java-17-315777?style=flat-square&amp;logo=openjdk&amp;logoColor=white">
  <img alt="JUnit 5" src="https://img.shields.io/badge/JUnit-5-247A48?style=flat-square&amp;logo=junit5&amp;logoColor=white">
  <img alt="REST Assured" src="https://img.shields.io/badge/REST_Assured-326338?style=flat-square">
  <img alt="Gradle" src="https://img.shields.io/badge/Gradle-02303A?style=flat-square&amp;logo=gradle&amp;logoColor=white">
  <img alt="Allure Report" src="https://img.shields.io/badge/Allure_Report-6554C0?style=flat-square">
</p>

Учебный проект с автотестами REST API книжного клуба QA.GURU. Тесты проверяют работу с учётной записью и профилем пользователя, HTTP-статусы, структуру JSON-ответов и сообщения об ошибках.

## Покрытие

| Операция | Примеры проверок |
| --- | --- |
| Регистрация | Создание пользователя, пустые и пропущенные обязательные поля |
| Вход | Получение пары токенов, неверный логин или пароль |
| Выход | Выход с действующим refresh-токеном, пустой, пропущенный и некорректный токен |
| Обновление профиля | Полное обновление через PUT и частичное через PATCH, сохранение остальных полей при PATCH, ошибки валидации |

## Инструменты

- Java, JUnit 5 и Gradle — написание и запуск тестов, в том числе параметризованных.
- REST Assured, JSON Schema Validator, Hamcrest и AssertJ — HTTP-запросы и проверки ответов.
- Jackson и Lombok — работа с Java-моделями запросов и ответов.
- Allure Report — отчёты с шагами тестов и HTML-вложениями HTTP-запросов и ответов.
- Datafaker — генерация учётных данных, имён и адресов электронной почты.

## Запуск

Понадобятся JDK 17 и доступ к учебному стенду [Book Club](https://book-club.qa.guru). Тесты сами создают пользователей. Выполняйте команды из корня проекта.

Весь набор тестов:

```bash
./gradlew test
```

Только тесты обновления профиля:

```bash
./gradlew test --tests 'tests.UpdateUserTests*'
```

## Просмотр отчёта Allure

После прогона тестов запустите локальный сервер отчёта:

```bash
./gradlew allureServe
```

Откройте интересующий тест и раскройте шаг отправки запроса, чтобы посмотреть запрос и ответ API. Для сборки статического HTML-отчёта используйте `./gradlew allureReport`.
