# Notatky PWA migration — initial slice

Baseline: Android APK build 100058, Git commit 5287c3fa7ec65e1ef9fed6deb9c0f8e335240947.
This branch does not replace the Android application. Do not deploy as production yet.

Implemented: initial JavaScript data model, JSON backup structure v1–8 (partial compatibility, preserving unknown fields), monotonic note IDs, independent stars/pins, trash flags, pin grouping, IndexedDB persistence. Unit tests: node --test pwa/core.test.mjs.

Pending: full Android backup validation including audio archives and appearance, transactional UI, original UI and all four locales, fuzzy search parity, cover/media editing and visibility, calendar, reminders (background scheduling requires a different strategy), folders, undo/redo including appearance, guide, TXT import, offline shell, manifest, update flow, browser and real iOS tests. No account or cloud sync and no automatic APK migration required. Keep Android main branch intact. Deploy only after parity review; Cloudflare project is not configured by this change.
