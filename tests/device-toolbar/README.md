# Native cover toolbar matrix

`ToolbarMatrix.java` runs against an isolated copy with applicationId `ua.notatky.toolbarcheck`.
It refuses to run against the personal app. All notes and media used by it are synthetic/bundled fixtures.
No release signing secret is needed for this debug-only fixture.

In a disposable copy of the current sources, change only applicationId to `ua.notatky.toolbarcheck`
and set `testInstrumentationRunner 'ua.notatky.app.ToolbarMatrix'` in defaultConfig.
Copy ToolbarMatrix.java to `app/src/androidTest/java/ua/notatky/app/` in that copy.
Build `:app:assembleDebug :app:assembleDebugAndroidTest`, install both APKs on the test emulator,
and grant POST_NOTIFICATIONS to prevent the first-launch permission dialog from covering the viewers.

Run:

```text
adb -s SERIAL shell am instrument -w ua.notatky.toolbarcheck.test/ua.notatky.app.ToolbarMatrix
adb -s SERIAL pull /sdcard/Android/data/ua.notatky.toolbarcheck/files/toolbar-matrix OUTPUT_DIRECTORY
node tests/device-toolbar/contrast.cjs
```

The runner checks Ukrainian/Russian/English/German × light/dark × photo/GIF/video (24 actual viewer cases).
It verifies active locale/theme, translated labels, equal button bounds, visibility, clickability and Done dismissal.
Eight additional native measurement checks use 320dp width to detect text clipping/ellipsis, small touch targets,
unequal widths and miswired callbacks. Each viewer produces a toolbar screenshot for visual review.
The contrast script checks the four explicit text/fill palettes against 4.5:1.

This does not test SAF file selection, video editing codecs, large user media or physical Samsung rendering.
After the run remove only the two isolated test packages and shut down the test emulator.
