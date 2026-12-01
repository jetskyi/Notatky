# Проверка сохранения данных при смене debug → release

`SigningDataCheck.java` — instrumentation runner для ОТДЕЛЬНОЙ локальной копии приложения
с applicationId `ua.notatky.signingcheck`. В публикуемую сборку он не включается.
Runner проверяет имя пакета и отказывается работать с основным приложением.

В отдельной копии исходников задайте `testBuildType 'release'`,
`testInstrumentationRunner 'ua.notatky.app.SigningDataCheck'` и тестовый applicationId.
Отключите ReminderReceiver и BootReceiver в её manifest, чтобы не дублировать настоящие уведомления.
Скопируйте runner в `app/src/androidTest/java/ua/notatky/app/` этой копии.
Соберите переходный debug с `-PnotatkyMigrationSigning=true` и release с большим versionCode,
а также `:app:assembleReleaseAndroidTest`, используя один постоянный ключ.

На свежую тестовую установку восстановите проверенный TAR баз/SharedPreferences.
Установите APK instrumentation и выполните:

```text
adb shell am instrument -w -e mode snapshot ua.notatky.signingcheck.test/ua.notatky.app.SigningDataCheck
adb shell am instrument -w -e mode seed ua.notatky.signingcheck.test/ua.notatky.app.SigningDataCheck
adb install -r PATH_TO_TEST_RELEASE_APK
adb shell am instrument -w -e mode snapshot ua.notatky.signingcheck.test/ua.notatky.app.SigningDataCheck
```

`seed` выполняется ровно один раз и добавляет синтетические заметку/папку, WAV, напоминание и настройку.
Сравните все строки INSTRUMENTATION_RESULT последнего snapshot с результатом seed: они должны совпасть.
Runner выводит только количества/хеши, не содержимое заметок. Аудио проверяется реальным MediaPlayer.
Перед запуском обновления убедитесь, что оба тестовых APK имеют одинаковый сертификат и разные возрастающие versionCode.
После проверки удалите только тестовые пакеты. Не выполняйте эти команды удаления для `ua.notatky.app`.
Результаты и личные снимки не должны попадать в Git; храните их в `.signing-private/`.
