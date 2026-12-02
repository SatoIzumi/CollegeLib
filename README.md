# CollegeLib

Мобильное приложение для студентов и преподавателей колледжа: поиск литературы
сохранение книг в личную библиотеку и заметки к ним. Работает офлайн

## Источник данных
- Сервис: Open Library
- Документация: https://openlibrary.org/developers/api
- Способ авторизации: не требуется
- Формат: JSON по HTTPS
- Условия использования и ограничения запросов: (заполнить после прочтения документации)

## Методы API
1. Поиск книг: `GET https://openlibrary.org/search.json?q={запрос}`
2. Подробности о книге: `GET https://openlibrary.org/works/{id}.json`

## Требования к окружению
- Android Studio (актуальная стабильная версия), JDK встроенный в студию
- Android SDK: compileSdk 37, minSdk 26, targetSdk 37
- Эмулятор Android (API 26 и выше) или устройство с отладкой по USB
- Доступ в интернет при первой сборке (загрузка зависимостей Gradle)

## Сборка и запуск
1. Клонировать репозиторий: `git clone <ссылка на репозиторий>`
2. Открыть папку проекта в Android Studio (File → Open)
3. Дождаться окончания Gradle Sync
4. Выбрать эмулятор или подключённое устройство и нажать Run

Сборка APK: Build → Build Bundle(s) / APK(s) → Build APK(s)
Готовый файл: `app/build/outputs/apk/debug/app-debug.apk`

## Запуск тестов
Unit-тесты: правая кнопка по папке `app/src/test` → Run Tests
либо `./gradlew test` в терминале
