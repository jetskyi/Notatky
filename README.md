# Notatky — исходники и постоянная подпись APK

Актуальная версия: **0.15.9**. Исходники находятся в корне репозитория;
старые ZIP сохранены только как история. Вносите изменения в `app/`, а не в ZIP.

GitHub Actions собирает исходники через Gradle Wrapper 8.9. После однократной настройки пяти
Actions Secrets каждый push в `main` выпускает APK с постоянной подписью и возрастающим versionCode.
Скачивание: [GitHub Releases](https://github.com/jetskyi/Notatky/releases/latest).

**До первого перехода с прежней debug-подписи обязательно прочитайте [инструкцию](handoff/SIGNING.md).**
Новый ключ не совместим с APK запуска 46646339266; простое обновление этой старой установки невозможно.
Подготовлены полное USB-копирование базы/настроек и безопасный порядок однократного перехода.
Отчёт о фактических проверках: [handoff/VERIFICATION.md](handoff/VERIFICATION.md).

Ниже — историческая документация, включая ограничения прежних сред разработки.

# Версія 0.3.0 — перероблений інтерфейс

За відеореференсом: графітовий фон, компактні картки з повною датою, заголовки місяців, плаваюча кнопка, бічне меню, окремі режими читання й редагування, заголовок нотатки, швидкі дії та папки. Попередні функції залишені у вихідному коді. Папки — назви, що присвоюються нотаткам; порожні папки окремо не зберігаються. Зірочки використовують попереднє поле закріплення. Undo/redo охоплює текст нотатки (до 30 знімків, попередні тексти до 100000 символів), а не заголовок.

SQLite v3 додає колонку folder, резервні копії версій 1–3 підтримуються новою версією. Перед оновленням експортуйте JSON: GitHub Actions може створити APK з іншим debug-ключем, тоді Android не дозволить встановити його поверх старого. Не видаляйте стару версію без перевіреної резервної копії.

Тести: 6 тестів пошуку, 15 тестів логіки імпорту, синтаксичний парсинг Java, перевірка XML та 128 ключів кожної мови, SQL-міграція v2→v3, призначення папки та захист порожньої чернетки з нагадуванням. Android SDK у середовищі відсутній; нова версія ще не скомпільована і не запущена на смартфоні.

---

Попередня документація нижче (історична версія).

# Нотатки — вихідний проєкт 0.1.0

Нативний Android, Java, SQLite. Android 8+ (API 26), compile SDK 35, target 34. Без мережевих дозволів і сторонніх бібліотек. Це вихідна версія для першої збірки, НЕ перевірений APK.

## Збірка Windows
1. Встановіть Android Studio з офіційного сайту https://developer.android.com/studio .
2. Розпакуйте архів і відкрийте папку Notatky як проєкт. В SDK Manager встановіть Android SDK Platform 35 і Build Tools 35.0.0. Використовуйте JDK 17 і Gradle 8.9 (можна встановити локально та вибрати в налаштуваннях Gradle Android Studio; wrapper не включено).
3. Дочекайтесь Gradle Sync. Build > Build App Bundle(s) / APK(s) > Build APK(s), або в терміналі `gradle :app:assembleDebug`.
4. Файл app/build/outputs/apk/debug/app-debug.apk перенесіть на телефон, дозвольте встановлення з цього джерела та відкрийте файл. Для постійних оновлень зберігайте той самий ключ підпису та applicationId. Debug APK не призначено для релізу.
5. У застосунку дозвольте сповіщення та (за потреби) точні нагадування. Якщо точний дозвіл відсутній, Android може затримати сповіщення. Після примусової зупинки системою нагадування не гарантовано працюють до повторного запуску.

Також додано GitHub Actions workflow для першої збірки у власному репозиторії. Він не запускався тут. Не завантажуйте до репозиторію приватні нотатки або ключі.

## Дані
JSON містить усі нотатки, кошик, нагадування та JPEG-обкладинки у Base64. Відновлення замінює дані транзакційно, тому спершу експортуйте поточну копію. TXT є простим текстом без метаданих; імпорт створює одну нотатку. Резервні файли не шифруються. Дані застосунку захищені стандартною ізоляцією Android, не окремим паролем. Під час видалення застосунку локальна база видаляється. Зміни схеми майбутніх версій потребують явної міграції; поточна версія відмовляється від невідомої міграції замість знищення таблиць.

## Інтеграція
Вхідний ACTION_SEND приймає текст після підтвердження користувачем, вихідний ACTION_SEND дозволяє вручну передати текст. Якщо ChatGPT не пропонує системне меню поширення, скопіюйте текст вручну. Прямого MCP/API сервера, авторизації або синхронізації немає. Майбутній адаптер має використовувати Store, а не відкривати SQLite у мережу: HTTPS, OAuth, окремі read/write scopes, відкликання доступу, журнал змін, підтвердження руйнівних операцій. Не додавайте секрети в APK. Повний custom MCP доступ за поточною документацією доступний організаційним планам; Pro має обмежений read/fetch. https://help.openai.com/en/articles/12584461-connecting-custom-mcp-servers-in-chatgpt

## Аудит та обмеження
- Пройшли JVM тести пошуку (tests/results.txt). Команда: `javac -d out app/src/main/java/ua/notatky/app/Search.java tests/SearchTest.java` та `java -cp out ua.notatky.app.SearchTest`.
- Реалізовано у вихідному коді, але не запускалося: CRUD, кошик, закріплення, автозбереження, календар, групи, пошук у редакторі, обкладинки з кадруванням, JSON/TXT, нагадування та відновлення після boot.
- Частково: нечіткий пошук оцінює рядки, не є повноцінною морфологією; пошук на головному потоці та список без віртуалізації можуть бути повільними у дуже великих базах. SQLite CursorWindow може обмежити дуже великі окремі записи. Повторення інтервальні, не гарантують однаковий місцевий час після зміни літнього часу. Немає окремого статусу скасування, лише завершення. Немає окремого повного набору UI/Android-тестів. Стан редактора під час знищення Activity системою не відновлюється повністю. JSON експорт/імпорт завантажує дані в пам'ять. Фото зберігається лише обрізаним; для нового кадру потрібно вибрати оригінал. Візуальний референс не був прикріплений у поточному повідомленні.
- Не реалізовано: хмарна синхронізація, діючий захищений API/MCP, релізний APK. SDK/Gradle/емулятор відсутні, мережеве завантаження SDK заблоковане. Збірка і робота Android-коду не підтверджені.
- Виправлено під час статичного перегляду: використання новіших Java API readAllBytes/isBlank/List.of, подвійні системні відступи, застаріле підсвічування після редагування. Повторено JVM тести. Ці виправлення не є результатом тестування на Android.

## Перед повсякденним використанням
Перевірте збірку, запуск, поворот екрана, всі меню, великі тексти, 1000+ нотаток з фото, відновлення JSON, спрацювання нагадувань у Doze і після перезавантаження, дозволи, оновлення під тим самим ключем. До завершення цих перевірок не використовуйте програму як єдине сховище важливих даних.

## Версія 0.2.0 — пункти 14–17

- Меню → Налаштування → Мова: українська (типова), російська, англійська. Ресурси Android `values`, `values-ru`, `values-en`; вибір через SharedPreferences, оновлення Activity без ручного перезапуску. Текст нотаток не перекладається. Назви місяців/днів залежать від обраної locale. Дати в частині екранів залишаються у форматі день-місяць-рік; час — 24-годинний. Системні вікна вибору файлів можуть використовувати системну мову. Повнота відображення та граматика у контексті не перевірені на Android.
- Налаштування → Оформлення: системна (типова), темна, світла. Окремі палітри, нативні теми Android, збереження вибору, системні панелі. Перемикання через Activity.recreate; автоматичне реагування на uiMode залежить від стандартного життєвого циклу Android, не перевірено на пристрої.
- Меню → Імпорт TXT: окремі або кілька файлів, папка з рекурсивним обходом, ZIP. Підтримується UTF-8, UTF-16LE/BE, Windows-1251; автоматичне визначення евристичне (особливо UTF-16 без BOM та пошкоджений UTF-8). Якщо текст виглядає неправильно, слід скасувати та вибрати кодування вручну. Роздільник є буквальним рядком; видаляються лише самі роздільники. Порожні частини зберігаються. Назви беруться з імен файлів; явний перший рядок `Created: 2024-11-25T10:30:00+01:00` відновлює дату, залишаючи заголовок метаданих у тексті. Інші формати метаданих не розпізнаються. Час модифікації файлу або ZIP не є часом створення й використовується тільки за вибором користувача. За відсутності дати використовуються вибрані користувачем дата імпорту або ручна дата. Дублікати — точний збіг тексту серед активних нотаток; політика одна для всього імпорту. Заміна зберігає ID, обкладинку та закріплення наявної нотатки. Попередній перегляд показує фрагменти перших 20 нотаток, не всі записи. Підготовка й запис відбуваються в окремому потоці, запис транзакційний. Скасування перевіряється між файлами/нотами; не гарантується миттєва реакція під час читання великого файлу. Поворот екрану під час імпорту не перевірений. Оригінальні файли відкриваються лише для читання.
- Межі безпеки для імпорту: 10 000 записів/файлів, 16 МіБ на файл, 64 МіБ текстових байтів на пакет, 400 000 символів на окрему нотатку для уникнення надмірного розміру SQLite CursorWindow. Великі файли можна розділити буквальним роздільником, якщо вони не перевищують загальної межі. ZIP не розпаковується у файлову систему; підрахунок розпакованих байтів обмежено. Пошкоджені файли та непідтримувані записи враховуються у звіті, проте пошкодження центрального каталогу ZIP та довільні двійкові дані не завжди виявляються. Під час підготовки текст перебуває в пам'яті; навантаження на телефон потрібно виміряти.
- База v2 додає `title` через ALTER TABLE, без очищення таблиць; резервні копії JSON v1 та v2 підтримуються. Назва нотатки редагується в меню та доступна глобальному пошуку. APK versionCode 2.

### Аудит 0.2.0

Фактично виконано: 6 попередніх тестів пошуку, 15 тестів Java логіки імпорту (включно з 2000 записами ZIP), синтаксичний розбір Java, XML, перевірка 114 ключів локалізації та SQLite-тест міграції одного запису. Результати — `tests/results.txt`. Немає Android SDK/Gradle/емулятора, тому збірка, реальна міграція Android SQLite, відображення UI, перемикання мов/тем, SAF, транзакційний масовий імпорт, продуктивність і поведінка на фізичному телефоні не перевірені. Тести чистої Java не є тестами Android. Немає готового APK. Перед використанням з важливими даними потрібні збірка, Android-тести та резервна копія.

Локальні тести без Android SDK (JDK 17+):
```
javac -encoding UTF-8 -d test-out app/src/main/java/ua/notatky/app/Search.java app/src/main/java/ua/notatky/app/ImportText.java tests/SearchTest.java tests/ImportTest.java
java -cp test-out ua.notatky.app.SearchTest
java -cp test-out ua.notatky.app.ImportTest
```

## 0.4.0 — MyNotes import and scrolling
- Select TXT import → Automatic (split dated MyNotes exports). The parser recognizes a date line, a weekday/time line and a dashed divider preceding another valid header. Dates are interpreted in the device time zone; ordinary files without this structure remain separate individual notes. Preview the count before confirming. Existing merged imports are not modified automatically. Reimport from the original file, then move the old merged note to trash only after checking the new notes.
- The home screen uses a virtualized ListView, bounded previews and an asynchronous query; reading no longer automatically opens the editor when touched. Physical-device smoothness is not verified.
- Pure Java tests include 2,000 dated entries, original dates, internal dividers, text preservation, ordinary TXT and explicit single-file mode. Android compilation still requires GitHub Actions.

## 0.4.1 — MyNotes import regression
- Accept Unicode horizontal spaces (including U+00A0 and U+202F), CRLF, blank lines in metadata and an optional MyNotes heading.
- Recognized dated records retain their local timestamps. The specific file MyNotes.txt no longer silently imports an unrecognized export containing separators as a single note in automatic mode.
- A localized diagnostic is included in the import preview if that file cannot be recognized.
- Tests use reconstructed samples, not the user's actual TXT file. Android build and UI verification remain outstanding.

### 0.4.2 — MyNotes import
Validated the exact user-provided export locally: 668 entries, 667 delimiters, all timestamps and exact body hashes independently matched. The original private export and generated backup are deliberately excluded from this source archive. Dated imports now compare both body and original date when detecting duplicates, not just body. MyNotes filenames with numeric download suffixes also receive strict parsing. Android compilation and device import still require verification. A separate JSON restore file, if supplied, replaces all current notes and reminders; back up existing data before restoring it. The TXT did not contain separate last-edited timestamps, so the generated backup uses creation time for edited as a placeholder. Dates are interpreted in Europe/Berlin for that backup; the Android importer uses the phone timezone.


## 0.5.0 — Cover update
- Built-in categorized emoji selector (8 groups, system font glyph filtering); up to ten emoji, adaptive display size. Existing overlong covers are visually capped; saving the picker replaces the legacy value. Exact Samsung Keyboard inventory is not available.
- Photo covers fill the card with a dark readability overlay, separate viewer button, zoom/position crop and replacement. New originals are preserved in local database chunks, with thumbnail caching and background loading. Old images only have the previously saved crop; reselect to restore full image.
- GIF original preserved; animation in full-screen viewer on Android 9+, static first frame on list and Android 8. Images up to 12 MiB. Original preview is downsampled on screen for memory safety.
- Schema 4 adds cover_media and cleanup trigger. JSON backup v4 contains original media; restores v1–v4. Old app versions cannot restore v4. Back up notes before uninstalling any previous debug-signed version.
- No Android SDK in authoring environment: build, image picker, glyph coverage, animations, and scrolling need verification on physical device.

## 0.5.1 — Visible-only animated GIF backgrounds
- Android 9+ uses ImageDecoder/AnimatedImageDrawable for GIF backgrounds, with infinite looping and the existing card shade. Android 8 remains on static thumbnails.
- Animation is eligible only for a card intersecting the current list viewport, attached and shown, in a resumed activity with window focus, no open drawer, and GIF animation enabled. Visibility is checked before drawing; leaving the viewport, detaching, navigating away or pausing stops playback and releases the animated drawable. Re-entering restarts from the beginning. Decode runs on one background worker; cancelled or stale results cannot start an animation. A static thumbnail remains during loading or on decode failure. No network access required.
- Settings → GIF cover animation, enabled by default. Stored in SharedPreferences.
- Schema 5 adds cropZoom/cropX/cropY. Migration preserves existing notes, reminders and original media; old GIF crop values were never stored, so older GIFs use a default centered crop for animation until edited and saved again. New crops and copies persist their parameters. JSON version 5 restores versions 1–5; older app versions cannot restore version 5.
- Android runtime/compile not verified locally. Check several visible GIFs, fast scrolling, menu/notification shade, foreground/background, opening a note, replacing/removing images, migration and backup/restore, and image crop on the actual phone. A corrupt or unsupported animated image falls back to the thumbnail. No measured device RAM or battery results.
- JVM test: `javac -d out app/src/main/java/ua/notatky/app/GifPolicy.java tests/GifPolicyTest.java && java -cp out ua.notatky.app.GifPolicyTest`.

## 0.5.2 — Adaptive cover text contrast
- Cover thumbnails are sampled separately in the left date area and right title/preview area, taking CENTER_CROP geometry and the light/dark card background into account. Dark backgrounds receive light text with a black outline; light backgrounds receive dark text with a white outline. Secondary labels retain a modest tone difference. The outline uses the existing native TextView layout in two drawing passes, with a 1.1dp total stroke and a subtle 0.9dp shadow. Covers use a ~12.5% black shade instead of the previous 60% shade; plain cards keep their original appearance.
- For GIFs, the saved first-frame thumbnail determines the palette; it is not recalculated for every frame. Opposite-colour outlines remain stable as the GIF plays. No per-frame pixel readback or new animation worker. The 0.5.1 visible-only playback policy is unchanged. Image text rendering still needs device verification, especially mixed backgrounds and animated frames.
- Application versionCode 9; SQLite schema and JSON format unchanged (v5).
- Actual tests in `tests/results.txt`: contrast policy, transparent images on both themes, monotonic grayscale classification, 14,544 coordinate cases, existing GIF/cover/search/import regression tests and syntax/XML parsing. Android SDK is unavailable locally, so no APK or physical rendering test here.

## 0.6.0
- Home overflow: remove all cover images, GIFs, videos and emoji, including trash, after explicit confirmation. Database transaction preserves note contents, dates and reminders. Only app-owned cover data is removed, not gallery originals.
- Cover picker accepts images and videos (including Telegram MP4). Videos must be at most 10 seconds and 12 MiB. Muted native MediaPlayer looping; visible cards only, with static thumbnail fallback. Full-screen playback and crop/replacement are supported. Codec availability depends on Android. No transcoding or trimming. The shared GIF/video animation setting controls card playback.
- Calendar in toolbar and navigation drawer marks creation dates with note counts; tap a date to filter. Excludes trashed notes; uses local timezone and handles DST.
- Language settings display native language names with flags and current selection. Retains chosen locale and date filter on activity recreation.
- Database/backup schema 6 adds mediaKind; old backups default to the prior photo/GIF behavior. JSON restore accepts any document MIME type to handle providers that label JSON as generic files.
- Tests: see tests/results.txt. Java syntax parsing is not Android compilation; actual video playback, crop alignment (especially rotated videos), picker behavior, interface and migration through Android require device testing. No Android SDK available in this environment.

## 0.7.0 — Ukrainian, Russian, English, German; calendar and flags

- Ukrainian is the default for fresh installations. Settings → Language offers four native names with flags. Existing language preferences are preserved.
- Star and pin are independent. Previous pinned notes retain their pin and receive a star during schema migration (v7) and legacy backup restoration. One pinned note appears directly at the top; two or more appear under a collapsible pinned heading. Collapse state is stored in preferences. Normal search keeps relevance grouping rather than pinned grouping.
- Calendar marks note counts, upcoming reminder counts and past/ended reminder counts separately. Tap a date for reminders with times/status and the notes for that day. Past recurring occurrences are retained starting with this release; only the next scheduled occurrence of a recurring reminder is shown in advance. Earlier recurring history cannot be recovered. An elapsed due time does not establish that Android delivered the notification. Legacy `done=1` means ended (previous versions did not distinguish cancelled from fired).
- Backup format v7 includes independent stars and reminder occurrence history. Old backups remain supported. Existing APK debug signatures may differ between cloud builds; back up data before installation.
- JVM logic tests, host SQLite schema/query tests, XML key/placeholder checks and Java parsing ran successfully (tests/results.txt). Android SDK/emulator unavailable here; APK compilation, visual localization, calendar layout and real notifications still need device verification.

## Version 0.8.0 — video ranges and interactive guide

- Video selection is non-destructive: source up to 5 minutes and 12 MiB, choose start and a range of up to 10 seconds (minimum 0.25 seconds for longer clips). Only selected range loops in the card and full-screen viewer. Preview and playback use volume zero. Original bytes (including audio tracks, if present) remain local and in JSON backups. No physical video transcoding or frame-perfect export is performed. Playback boundaries use MediaPlayer seek and position checks, so exact frame boundaries depend on device/codec.
- DB and backup version 8 adds clipStart/clipEnd (milliseconds); old media defaults to first 10 seconds or entire short source. Copy, backup, restore and clear covers include the new fields.
- Startup prompt appears on fresh normal launch, not when switching back from the file picker or recreating for theme/language. Later/Skip and Do not show again; Settings > Tutorial provides opt-in, quick course and topic-by-topic examples. Practice screens are isolated from actual notes/reminders. Settings > Connections describes local mode and share/JSON alternatives; no external integration.
- All new UI strings available in Ukrainian, Russian, English and German. Embedded cat GIF supplied by user and 15-second muted MP4 derived from it, for clip editor practice. The supplied personal screen recording is NOT bundled. Verify media distribution rights before public release.
- Verification: JVM tests (including 1100 clip interval cases), Android Java syntax parse, XML resource key parity, SQLite schema migration simulation, ffprobe verification of no audio in demo MP4. Android SDK/emulator unavailable here; compile and device UI, actual MediaPlayer clip loop, GIF and prompt behavior remain unverified. No APK included.

## Version 0.9.0 — consistent calendar, pinned groups and settings

- Calendar always renders six rows of equal height. Large vector navigation arrows with 48dp touch targets replace tiny text chevrons. The legend uses independent colored rows. Settings > Calendar offers persistent, independent switches for day markers and the legend. Hiding either does not hide notes or reminders in the day agenda.
- Pinned group header uses a subtle accent, a common pin icon and a count. Individual list cards in a pinned group of two or more omit their redundant pin; a single pinned note still shows its own pin. Stars remain independent. Editor controls still permit unpinning any individual note.
- Settings, Calendar preferences, Training and Connections now open as separate screens. Back navigation and the currently open settings page survive activity recreation. Language and theme choice retain their existing behavior. All four locales have the new resources.
- No database schema change in this update. Keep a JSON backup before installing an APK signed by a different debug key.
- Host tests and Java syntax checks are recorded in tests/results.txt. Android compilation and device UI checks have not been performed in this environment.

## Version 0.10.0 — Offline smart search

- Both global search and search within a note now use the same Unicode-aware matcher: exact substring, prefixes, Cyrillic/Latin transliteration, simplified suffix rules, adjacent-character transposition and edit distance, and a constrained phonetic/consonant fallback for long sound-alike words. Supports the four interface languages independently of the selected locale. This is not a full morphological dictionary, translation system, or semantic AI search. Similar unrelated words can still match. Numeric identifiers are not compared fuzzily.
- Exact results first; approximate results ordered by confidence. Approximate multiword matches use nearby distinct words on a single line, in any order. Exact literal matches can cross lines if the query itself includes a newline. Long queries (>16 words or a word >96 UTF-16 units) use literal matching only. Offsets refer to original text, and multiple independent same-line occurrences are retained. The bounded query cache is shared over the global scan, not stored in the database.
- Global search is fuzzy by default; exact-only mode is still available in the overflow menu and the chosen global mode is saved. In-note search always uses the smart matcher, includes title and body, runs off the UI thread, distinguishes exact (green) and fuzzy (amber) highlights, supports result navigation and auto-applies the global query when opening a result. Editing invalidates stale results and refreshes highlighting after a short debounce without moving the caret. Global and inner search cancel obsolete scans.
- App versionCode 14, versionName 0.10.0; package ID, database schema and backup format unchanged. Use the existing permanent signing workflow and key; if it is already configured, upload only the new source archive, do not replace the signing workflow. If the legacy workflow names a specific ZIP, update just its filename. Do not generate a different signing key.
- Tests: see tests/results-0.10.0.txt. All host JVM logic suites passed; original export was used locally as optional input and is not included in the archive. 668-note scan found the requested target in one note. No Android SDK/emulator here: APK compile, highlight rendering, scroll behavior and performance on device remain unverified.
- To run the new test: `javac --release 17 -encoding UTF-8 -d out app/src/main/java/ua/notatky/app/{Search,ImportText}.java tests/SmartSearchTest.java && java -cp out ua.notatky.app.SmartSearchTest`. Optionally pass a local MyNotes export containing the expected 668-note regression dataset; no actual note contents are printed.

## 0.11.0 — Animated tutorials
- Settings → Tutorials only. Startup tutorial prompts and their toggle removed for existing and new installations. Lesson catalog and nine animated lessons, plus a five-topic quick course. Tutorials follow the device system language (uk/ru/en/de, Ukrainian fallback), independently of existing app locale. Demo labels can therefore differ from the actual app UI if a different app language was manually selected.
- Local HTML animations in an isolated WebView: no JavaScript bridge, no network/file/content access, packaged synthetic example content only. Animated taps, tooltips, pause/replay/manual steps and reduced-motion handling. Muted bundled MP4 and supplied GIF are used in the cover lesson; static first frame when paused/hidden. Tutorials do not modify real notes, reminders, or settings. Browser-based demo illustrates actions rather than recording or driving the actual native UI.
- No database or signing configuration changes; versionCode 15. Use the same signing key for upgrades.
- Host Chromium tests in `tests/guide_browser_test.py` (Playwright + Chromium), 224 lesson steps and controls, 4 languages, both themes, 320px viewport; 11 JVM locale cases; prior regression tests and Java syntax parsing. See `tests/results-0.11.0.txt`. No Android SDK available; actual Android WebView media playback, system locale behavior and APK compilation require device testing.

## 0.12.0 — Live, native first-run tour
- The first normal launch of this release starts a guided spotlight tour on the real main screen (including existing installations, once). Skip or finish persists the completion preference. Replay: Settings → Tutorials → Guided tour in the app. Existing WebView animated lessons remain available in Settings; they are not used in the live tour.
- 11 real steps: create, write, emoji cover, photo/GIF/video cover, favorite, pin, reminder, save, open search, enter query, calendar. The user performs the actual actions. The note, covers, flags and any confirmed reminder are real and retained. No reminder is scheduled without the normal confirmation flow. Optional steps can be skipped via Next. Skip tour exits without deleting the user's work.
- The overlay dims non-target controls, passes touch through to the real highlighted view, shows a brief animated outline and repositions after layout/keyboard changes. It is removed while another window or system picker has focus. The existing native menu, file picker and crop/range dialogs are used; instructional hints are included in the applicable native dialogs.
- Tutorial text follows the device locale (uk/ru/en/de, Ukrainian fallback). Menu labels in the overlay are taken from the actual app language to avoid mismatch. Light and dark colors reuse the existing application palette.
- No database schema, application ID or signing changes. Build with the same workflow and ZIP filename updated to this version.
- Host regression tests: `tests/TourFlowTest.java` (91 state/restore/action checks), previous Java-only search/import/calendar/cover/locale tests, Java syntax parse and translation key parity. No Android SDK/emulator in the editing environment; native touch routing, dialog positioning, keyboard behavior and actual APK build must be verified on device. See `tests/results-0.12.0.txt`.

## 0.12.1 — Device language at startup and localized launcher

- Fresh installs and users who have never selected a language manually follow the primary phone language (Ukrainian, Russian, English or German). Other languages fall back to Ukrainian inside the app. Existing explicit language choices are preserved; select the new Phone language option in Settings → Language to return to automatic selection.
- Interface, dates, menus, reminders and both tutorials use the phone language by default. Tutorials always follow the phone independently of the optional in-app manual override. Note text is not translated. Device regional locale variants are retained in automatic mode.
- The launcher label is a localized Android manifest resource: Нотатки / Заметки / Notes / Notizen. Explicit Ukrainian resources plus the Ukrainian default resource are included. Android/launcher controls its own locale matching, cached label refresh and manual app language behavior; physical-device verification is required. With multiple unsupported/supported phone languages Android may select a secondary supported language for the launcher.
- No database or application ID change. Version code 17. Old debug workflow remains compatible, but different debug signing keys can prevent in-place updates. Back up before replacing.
- See tests/results-0.12.1.txt: host-side locale policy and regression tests, Java syntax and XML/label checks. No Android APK compilation or on-device launcher test performed in this environment.

## 0.13.0 — precise video cover editor and dialog polish

- Calendar and emoji picker have a native close button at the upper right, in addition to the existing localized bottom actions. Closing discards unsaved emoji selections. The category strip has a subtle divider and selected-category background.
- New videos are inspected through the Android document URI, not read into a source-sized byte array. There is no 12 MiB or five-minute restriction on the source; supported/seekable media, available storage, and platform codecs still constrain inputs. The integer playback duration is limited by the Android MediaPlayer range (~24 days).
- A video at most ten seconds long bypasses the time-range dialog. Longer files open a range editor with a sampled filmstrip, muted loop preview, start/duration sliders and editable seconds accepting decimal dot or comma (e.g. 6.31 or 6,31). Times are stored in milliseconds; video frame rate/codec determines actual cut granularity. Minimum selectable duration is 250 ms, or the whole source when shorter.
- Uses AndroidX Media3 Transformer 1.5.1 to export H.264 with no audio, limited resolution (long side at most approximately 960 px) and requested 2 Mbps bitrate. Only the chosen clip is retained; source files remain unchanged. Output is bounded to 12 MiB for the existing cover storage/backup system. Existing video originals stored by earlier versions remain compatible. New clips can be recropped without reopening the range editor; to pick a different segment outside the saved clip, select the original video again. The duration of the selected playback range is at most 10 seconds; encoded container duration can vary slightly with frame boundaries.
- Crop dialog uses the actual list-card layout and real note text, date, and marks. Sliders adjust zoom and position; video draft animates muted, static images use a live crop thumbnail. GIF crop preview is a still; saved GIF cards retain their previous visible-only animated playback. Database schema and application ID unchanged.
- Host-only tests: see `tests/results-0.13.0.txt`. No Android SDK/Gradle/emulator available here. Java parser and pure Java tests do not verify Android linkage, dependency resolution, codec export, UI touch behavior, or on-device playback. Verify on a real phone: select a 9-second file and a large video, type start 6.31/duration 8.75, check muted output, cancel export, crop, compare preview and card, verify close actions in both themes and all languages. This archive does not include user videos or notes.

## 0.13.1 — trim every video
- Always open the video range picker, including videos of 10 seconds or less, both when selecting a new video and when editing a saved video cover. The picker initializes to the whole short video or the saved range (first ten seconds for new long videos).
- Separate editable start and end timestamps (decimal point or comma); each has a slider. Duration is calculated from their difference. Commit a typed timestamp with Done, by leaving the field, or by pressing Next. Moving the start preserves the end when valid, otherwise adjusts it to a valid range. Minimum duration is 250 ms, or the whole source if shorter; maximum selected duration is 10 seconds.
- Frame thumbnails also load for existing stored video covers. The crop preview and muted playback are retained. The saved source for new covers is still the exported short clip, so selecting a segment outside that clip requires choosing the original video again. Re-editing a local cover saves a playback range within the stored clip.
- Application ID and database schema unchanged; versionCode 19. No Android APK built here; verify on phone that 9/10/30-second clips all open the picker, typed 6.31 and 8.25 are retained, and reopening the cover edit restores the last selected range. Host checks: tests/results-0.13.1.txt.

## 0.14.0 — bulk flag actions and folder builder
- Long press a note, a month/pinned-group heading, or blank space in the list for note-management actions. The main overflow and drawer overflow include the same bulk actions. Clear all stars and clear all pins are separate confirmation-protected operations across active (non-trash) notes. These change only the selected flag, never note data or folder membership.
- Build folders manually or filter candidates to starred notes or matching cover emoji. The editor uses a virtualized list, date and text preview, live selection count, plus/minus, and separate selected/available tabs. Short selection animations use the existing theme. Choose an emoji from the existing covers; exact matches (including presentation/skin-tone variants) rank before curated similar emoji families, e.g. hearts, cats, cars, sports. Suggestions are never saved automatically. The text filter searches the note title, first 240 body characters, folder and displayed emoji, not the full note. Unknown emoji families match by normalized equality only.
- Use Edit folder from the overflow to change membership or rename an existing folder. Removing from the preview removes membership only when saved; the note remains in the main list. Each note still belongs to at most one user folder; moving a member of another folder requires explicit confirmation. Empty folders are not supported by the existing per-note folder schema. Saving is transactional; name collisions and missing/deleted selections abort the save. Cancelling leaves the database unchanged. Folder filters remain available in the drawer, independently of the automatic pinned group. Flags, covers, content, timestamps and reminders are not modified by folder saves.
- No database or package ID changes, versionCode 20. All four locales and current palettes retained. Host-side tests: tests/results-0.14.0.txt. The SQL test is a simulation against the actual notes schema, not a native Android database run. APK compile, native dialogs, long presses and visual transitions still require Android testing.

### 0.14.1 — Quick access
Tap the home toolbar title or chevron to switch between all notes, starred, pinned, emoji, static photos, GIF/video, and any user folder. Counts exclude trash. The quick-access settings allow hiding individual built-in filters without deleting any notes or folders; all user folders remain listed. Calendar day navigation and the guided tour reset to all notes. No database or signing changes. See `tests/results-0.14.1.txt`; Android build and device UI testing remain pending.

## v0.15.0 — Inline audio, grouped note actions and undo

- Long-press a note and choose **Photo, GIF or video** to open the existing media picker directly. The long-press menu uses separated groups for note actions, undo/bulk changes and folders.
- In a note, use the audio icon in the bottom toolbar or **Audio** in the editor menu. Choose **Add audio file** and select MP3/WAV (or another Android-supported audio file) from the document picker, including exports from a voice recorder. No microphone recording feature is included. Files are stored in SQLite in 64 KiB chunks, without an app-imposed file-size limit; storage capacity and Android decoder support still apply.
- Audio references are inline blocks. Tap Play/Pause, tap the progress bar to seek, or use the block's three-dot menu to move/remove it. To move it, select **Move within text**, place the text cursor where it should go, tap the audio button, and choose **Move here**. This is cursor-based positioning, not drag-and-drop. Multiple tracks can be attached; only one plays at a time. Playback pauses when the app is backgrounded and is stopped when leaving the note. Playback materializes one temporary local file on disk and requires additional free storage. Unreferenced audio chunks are reclaimed at a subsequent cold start, after editor undo history is no longer available.
- Quick access and the left drawer include **With audio**; quick-access visibility is configurable. Text searches mask internal audio references, and TXT export/share substitutes a localized audio label (TXT does not carry the audio payload).
- The persistent undo journal keeps the last ten supported note metadata operations, including clearing all covers, stars or pins, individual cover replacement/removal, emoji, flag, date, folder, and trash changes. Undo restores the affected fields/media only, not subsequent text. Use **Undo last action** in the three-dot or long-press menu. Text/audio placement changes use editor text undo/redo while that editor remains open. Permanent trash deletion, backup restore, and reminder operations are not undoable through the global journal. Restoring a backup clears the local undo journal.
- Backup uses JSON when there are no audio attachments, and automatically creates a ZIP containing notes JSON and streamed audio files when audio is present. Use **Restore backup** for both formats. Audio ZIP backups require v0.15.0 or later. A previous-version JSON backup can still be restored. Undo history is local and is not included in exported backups. Backups and audio are local; no cloud transfer was added.
- Schema version 9 adds audio and undo tables; existing note, cover and reminder data are preserved by migration. Package name remains unchanged; versionCode 22.
- Verification: pure Java regression suite, desktop SQLite schema/undo/rollback and 200 MiB chunked ZIP stream simulation, localization and Java syntax checks. No Android SDK/Gradle/emulator available in this environment; APK compilation, native editor layout/touch interactions, playback/seek, actual Android large audio import and restore need testing on device. See tests/results-0.15.0.txt.


## 0.15.1 — Quick undo / redo
The home list shows only available undo/redo controls at the lower left. Each quick action executes without a confirmation step; the explicit menu actions retain confirmation. Up to ten supported note operations are stored persistently in a reversible journal, including cover media. A new journaled action discards the redo branch. The database migration from version 9 to 10 adds the undo state to the existing journal. Note text history remains separate and scoped to the open editor. Contextual and note action dialogs have stronger group separators; the overflow menus use platform group dividers or a grouped dialog fallback. Android runtime rendering and APK compilation have not been verified here.

## 0.15.2 — Live inline audio controls
Tap the audio block to play or pause; drag or tap the seek line to change position. A small equalizer animates from playback state (not measured audio amplitude). The progress fill and circular thumb use the same vertical coordinate. Playback position and duration are read from MediaPlayer. Inline cards are painted outside the text display-list cache, while spans reserve their layout space. The right-hand up/down arrow opens paragraph placement mode; tap a marked paragraph boundary to move, or use Back to cancel. The original audio management menu remains accessible from the editor toolbar. Database schema and application ID are unchanged. Android playback, hardware rendering and touch interactions still require device verification.

## 0.15.3 — Settings information refresh
- Settings → About the app displays the installed version, current capabilities, and local data/synchronization status, in the interface language.
- Settings → Training now has 12 animated topics, including inline audio, folders/quick access, and undo/redo; video trim and JSON/ZIP backup instructions have been updated. Demonstrations are illustrative and do not play an audio file or change real notes. Lessons retain the phone-language preference.
- The first-launch live tour, its completion preference, and all existing string values are unchanged. No database or package ID changes. VersionCode 25. Android compilation/device UI not tested here.

## 0.15.6 — Centered menu icons and session-only quick history
- Drawer and settings/lesson lists use centered vector icons with consistent dimensions and a classic outline folder. The starred drawer entry retains its yellow accent.
- Quick undo/redo buttons only expose journal actions from the live session. A new Activity session takes a baseline of the existing journal; configuration changes retain the session, while a full restart hides the quick buttons. Persistent history is still available in settings and the overflow menus. Undoing an older action explicitly from a menu makes that action eligible for quick redo during the current session.
- The first-launch tour, audio engine, SQLite schema, persistent undo journal and package ID remain unchanged. Version code 28, version name 0.15.6 (corrected the stale internal version from the two previous source archives).
- Host-side checks: `tests/results-0.15.6.txt`. Android compilation and on-device rendering not verified.

## 0.15.7 — Guide follows the selected app language
- Fixed the settings guide, animated examples, and replayed live tour ignoring a manual language selection. The system language remains the default. The Android launcher label still uses the platform locale.
- Localized the sample Anime title and the explanatory label. All 384 string keys are present in every supported locale.
- First-launch trigger, tour steps, database and package ID unchanged. Version code 29.
- Host-side tests: `tests/results-0.15.7.txt`. Android compilation and on-device switching not verified.

## 0.15.8 — Folder editor, pencil and tutorial polish
- Replaced the edit glyph with a closed vector pencil outline and internal detail.
- Separated folder tabs and filters using consistent spacing, selected states, bounded ripple backgrounds and adaptive heights. Added spacing between the controls, note list and footer; list transitions now fade without shifting the list under the controls.
- Animated lessons use centered vector toolbar icons and an independently animated touch ring. The ring is positioned using the actual target bounds and recalculated on layout changes; lesson scene changes no longer offset targets. First-launch live tour logic is unchanged.
- Existing database, signing configuration, package ID and translations are unchanged. Version code 30. Host verification: `tests/results-0.15.8.txt`; native rendering and APK compilation still require Android testing.

## 0.15.9 — Cover viewer toolbar

- Applied the supplied toolbar patch to fullscreen photo, GIF and video viewers: three equal-width buttons, consistent spacing, at least 48dp touch targets, theme-aware fills/borders and ripple feedback.
- Existing Ukrainian, Russian, English and German labels are retained. The light-theme primary text is darkened for readable contrast on its tinted background.
- This release contains the toolbar patch only; changes from the separate historical 0.15.9 handoff archive are not included.
- Package ID, SQLite schema, permanent signing key and automatic versionCode assignment are unchanged. See handoff/COVER-TOOLBAR-VERIFICATION.md for verification results.
