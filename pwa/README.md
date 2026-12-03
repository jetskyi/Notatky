# Notatky PWA migration

Source: Android APK build 100058, commit 5287c3fa7ec65e1ef9fed6deb9c0f8e335240947. All web changes are isolated in the pwa-migration branch. Android main is unchanged.

## Current implementation

Offline IndexedDB storage with revision checks; note reader/editor, local text history and shared history; folders, flags, trash, search; emoji/image/GIF/video covers, drawing, inline audio; calendar/reminders while the app runs; appearance presets, custom colors/fonts/layouts/backgrounds; four languages and tutorial; JSON v1–8, ZIP v9 and TXT import/export; local recovery drafts; service worker update prompt.

## Run locally

From the repository root: `python3 -m http.server 8765 --directory pwa`. Open http://localhost:8765. Run `node --test pwa/*.test.mjs`; install Playwright separately for `node pwa/browser-smoke.mjs` and `PWA_BROWSER=webkit node pwa/browser-smoke.mjs`. CI runs both engines.

## Cloudflare Pages preparation (not published)

Connect the existing GitHub repository to a new Pages project. Select pwa-migration for the preview/initial release, no framework, no build command (static files), output directory pwa, repository root as the root directory. Use a separate preview project/URL until release approval; never switch Android main or overwrite another Pages project. HTTPS is required for install and service workers. The manifest includes PNG icons for Android/iOS, and _headers configures update-sensitive resources.

## Release gate

Verify current CI, compare original Android screens and all features, manually verify installed Android/Chrome, iPhone/Safari and desktop, export/import actual Android backup, test update with an existing dataset and offline startup. Do not describe CI WebKit as a real iPhone test. Confirm remaining localization, Pixel style parity and media encoding. Real device and deployment checks are not yet completed.

## Platform differences

No accounts, server sync or automatic APK data migration. Use backup files for moving data. Closed-app reminders are not guaranteed without push/server infrastructure. Silent MP4 trimming depends on supported browser codecs; fallback preserves original plus clip bounds. Browser storage may be cleared or evicted even after a persistence request; keep ZIP backups. PNG icons are derived from the current web SVG, not an assertion of exact Android launcher artwork.

## Performance

The home list mounts 64 rows at a time (headers count as rows), with automatic continuation near the end and a keyboard-accessible Show more button. Normal snippets use the Android 240/12000-character limits; full-text mode remains unbounded. Search reuses a bounded per-query word cache and localized date formatters. Media lookup is indexed per immutable state snapshot; thumbnails decode lazily and simultaneous animated covers are capped at eight. The 3000-note browser scenario measures startup/search and verifies access to the oldest note. IndexedDB still writes a single backup snapshot; no unverified storage schema migration is performed here.

## Android backup compatibility gate

Synthetic fixtures are derived from the Android Store.java and AudioArchive.java schema at build 100058: v1/v8 JSON and an independent DEFLATE ZIP v9 using Java-style data descriptors. Tests verify note IDs, flags, folder, cover bytes, audio bytes, reminder history and style; corrupt ZIP leaves existing data unchanged. The PWA detects ZIP by signature rather than filename. Actual APK-generated backup files and physical devices still need a manual round trip. Use ZIP for Android interchange when notes contain audio; Android's legacy JSON restore does not read the PWA-specific pwaAudio field. No claim is made that the PWA can receive native scheduled notifications while closed.
