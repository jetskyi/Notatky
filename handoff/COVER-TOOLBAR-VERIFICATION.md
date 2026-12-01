# Cover toolbar update — 2026-12-01

## Applied change

Applied the owner-provided Notatky-cover-toolbar.patch to current main based on 0.15.8.
Photo, GIF and video fullscreen viewers now share one themed toolbar: equal button widths/heights,
consistent spacing, outlined controls, ripple feedback and minimum 48dp touch targets.
One small correction darkens the light-theme primary label to #006b60 for sufficient text contrast.
VersionName is 0.15.9 for this toolbar release only; the unrelated historical 0.15.9 archive was NOT imported.
The original action bodies, media handling, application ID, database schema, signing setup and CI numbering are unchanged.

## Photo, GIF and video appearance

Actual Android 35 x86_64 emulator, WHPX acceleration, 720×1280 pixels / 320dpi (360dp wide).
Isolated ua.notatky.toolbarcheck fixture compiled from the patched app sources, with synthetic/bundled media only.
The test refuses to run on the personal package; no personal notes/backups are used or published.

| Interface | Light photo/GIF/video | Dark photo/GIF/video |
| --- | --- | --- |
| Ukrainian | PASS / PASS / PASS | PASS / PASS / PASS |
| Russian | PASS / PASS / PASS | PASS / PASS / PASS |
| English | PASS / PASS / PASS | PASS / PASS / PASS |
| German | PASS / PASS / PASS | PASS / PASS / PASS |

All 24 actual viewers checked: active locale/theme, translated labels, equal button bounds,
visible/clickable controls and successful Done dismissal. Captured 24 toolbar screenshots and visually reviewed
all of them in three contact sheets: no clipped labels, overlaps or inconsistent spacing were observed.
Eight additional native checks at 320dp verified equal widths, minimum touch sizes, no text clipping/ellipsis,
and the three callbacks. The initial accessibility query returned no buttons; enabling retrieval of interactive
windows/not-important views in the test harness resolved it. Production code did not need a correction for this issue.

Text contrast: light primary 5.31:1, dark primary 5.21:1, light secondary 15.52:1, dark secondary 8.80:1.
The harness and reproduction instructions are in tests/device-toolbar/.

## Build and signature

Debug and instrumentation APK compilation passed using JDK 21, Gradle Wrapper 8.9 and Android SDK 35.
Local release 100043 / versionName 0.15.9 compiled successfully with the existing permanent JKS.
apksigner verified it; aapt confirmed ua.notatky.app and the intended version.
Certificate SHA-256 matches the installed signing lineage:
`f93c66ea75e7e7cf4a3823d20b6c322d572590042f0e70b3e20e69ab829c8b6f`.
The local APK is a validation build; the published APK gets its greater versionCode from the existing CI workflow.
No key was generated or replaced, and no secret values were committed.

## Limits

The owner reported that the physical phone was unavailable; Samsung-specific rendering and installing this
update on the owner's phone were not tested in this task. The Android emulator results above are actual
native checks, not browser mockups. SAF replacement selection, crop/trim workflows, large media and playback
performance were not re-tested; the patch preserves their original action bodies.
Existing full-lint findings remain a separate, non-blocking CI report; this task does not claim to resolve them.
