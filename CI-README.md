# CI сборка APK в облаке (GitHub Actions)

## Быстрый старт
1. Создай новый репозиторий на GitHub.
2. Содержимое этой папки залей в репозиторий (включая `.github/workflows/android.yml`).
3. Сделай `git push` — автоматически стартанет workflow **Android CI (Shizuku USB Tether Tile)**.
4. Готовые APK возьми во вкладке **Actions → последний билд → Artifacts → apks**.
   - Для релиза с загрузкой в **Releases** — создай тег `v1.0.0` и запушь его.

## Что делает workflow
- Поднимает Java 17 и Android SDK (API 35, build-tools 35.0.0).
- Собирает `assembleDebug` и `assembleRelease` без Gradle wrapper (через `gradle/gradle-build-action` с Gradle 8.9).
- Заливает APK как артефакты. Для тегов `v*` создаёт GitHub Release и прикрепляет APK.

## Примечания
- Подписанный release APK: текущая конфигурация собирает **unsigned release**. Если нужен подписанный APK — добавь keystore и `signingConfig` в `app/build.gradle`, а секреты (`KEYSTORE_BASE64`, `KEY_ALIAS`, `KEY_PASSWORD`, `KEYSTORE_PASSWORD`) — в `Settings → Secrets and variables → Actions`. Я могу подготовить тебе готовый workflow под подпись — скажи.
- Проект требует установленный и запущенный **Shizuku** на устройстве.