# AI-trainer

Native Android MVP для физических тренировок на Kotlin и Jetpack Compose.

## Возможности

- Стартовая тренировка приседаний.
- Камера и ML Kit Pose Detection для оценки угла колена и подсчёта повторений.
- Чат с коучем: локальный rule-based ответ или удалённый ИИ-бэкенд.
- Локальное сохранение истории тренировок и сводка по повторениям.

## Стек

- Kotlin 1.9, Android Gradle Plugin 8.5, compileSdk 34.
- Jetpack Compose, Navigation Compose, ViewModel.
- CameraX, ML Kit Pose Detection.
- OkHttp для удалённого коуча.

## Сборка

Нужны JDK 17 и Android SDK Platform 34. В `local.properties` укажите путь к SDK:

```properties
sdk.dir=/path/to/android-sdk
```

Команды:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

APK будет в `app/build/outputs/apk/debug/`.

## ИИ-коуч

Без дополнительной настройки приложение использует локального rule-based коуча. Для generative AI задайте `COACH_ENDPOINT` в `local.properties` или переменной окружения. Бэкенд должен принимать HTTPS POST:

```json
{
  "messages": [
    { "role": "user", "content": "Как правильно приседать?" }
  ]
}
```

И возвращать:

```json
{
  "reply": "Текст ответа коуча"
}
```

Секреты бэкенда должны оставаться на сервере, не в Android-приложении.

## Ограничения MVP

Анализ техники реализован только для приседаний и требует, чтобы вся нога была видна камере. Это не медицинская оценка и не замена тренера. Для других упражнений нужны отдельные модели и сценарии.
