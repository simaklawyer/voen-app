# TODO voen-app

## Этап 1 — Compose-каркас

- [x] Создать отдельный Android-модуль с applicationId `com.simak.voenapp`.
- [x] Подключить Kotlin, Jetpack Compose, Material 3 и Navigation Compose.
- [x] Создать тёмную зелёную тему с собственными цветами и типографикой.
- [x] Добавить onboarding с выбором роли.
- [x] Добавить нижнюю навигацию: Главная, Разделы, Поиск, Профиль.
- [x] Добавить базовые экраны главной, разделов, поиска и профиля.
- [x] Добавить заготовки маршрутов Навигатор, Моё дело, Документы и Расчёты.
- [x] Добавить native motion layer: spring selected states, stagger cards, animated gradient и плавные search states.
- [ ] Проверить сборку в среде с Android SDK/Gradle.
- [ ] Добавить launcher icon и splash assets.

## Этап 2 — контент и состояние

- [x] Перенести 8 разделов и 51 метаданные статей из `pravoboytsa` в локальные JSON-ресурсы Android.
- [x] Добавить Kotlin-модели `Section`, `ArticleMeta`, `Article`, `NoteNode` и `DiagramEdge`.
- [x] Добавить `ContentRepository` с immutable-каталогом из `assets`.
- [x] Перенести локальный поиск: нормализация `ё/е`, stop words, stem-подобные токены, ranking title/summary/tags и пустое состояние.
- [x] Подключить реальные разделы и результаты поиска к Compose UI.
- [x] Добавить экран «Заметки и схемы» с нативным canvas, zoom/pan, draggable note cards, selection, edges, удалением и animated-friendly surface states.
- [x] Добавить Article Reader с заголовками, абзацами, списками, тегами, markdown-подобным форматированием и inline-ссылками между статьями.
- [x] Добавить Preferences DataStore для избранных статей и истории чтения с лимитом последних 30 материалов.
- [x] Сохранить состояние canvas в Preferences DataStore: узлы, связи, позиции, zoom и pan восстанавливаются после перезапуска.
- [x] Добавить поиск по сохранённым заметкам и тексту карточек схем.
- [x] Добавить редактирование заголовка и текста заметок через нативный диалог.
- [x] Добавить ручное создание связей между узлами через режим «Связать».
- [x] Усилить премиальный визуальный слой карточек: акцентные рамки, мягкое поднятие и более контрастные surface-состояния.
- [x] Добавить экран «Мы на связи» с официальным сайтом, email, Telegram компании и отдельным Telegram-контактом юриста.
- [x] Не добавлять форму обратной связи, WhatsApp и сбор персональных данных.
- [x] Выделить единый `AppRoutes`-контракт и добавить автоматические unit-тесты для маршрута `contacts`, bottom navigation и article paths.
- [x] Обновить дизайн Contact Screen: ambient-gradient hero, статусный бейдж, premium surfaces и выразительные action-иконки.
