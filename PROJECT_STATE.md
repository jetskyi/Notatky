# PROJECT_STATE

Updated: 2026-12-05

## Baseline and handoff
- Last independently verified published Android release: 0.16.12, build 100060 (main d41e9cc1b53da76c0062f330ed6b986bddf1866a).
- Base for this incremental patch: 0.16.13-candidate, source commit 8f2a732b47044f8612481fe13f44c74bb99a2d75. The user tested the inline-photo implementation on a phone. Publication of 0.16.13 was not rechecked.
- Working candidate: 0.16.14. Local handoff: Notatky-v0.16.14-candidate.patch, apply to the 0.16.13 source (not to 0.16.12).
- No branch writes, commits to GitHub, APK publication or release operations in this update. Codex handles integration, Android build, tests and publication.

## Implemented in 0.16.14
- Replaced the full-width inline photo ReplacementSpan with a floating-rectangle layout. The existing native Editable remains the single source of note text and IME input. Photo markers occupy zero native layout width and are excluded from the visible flow; actual text is measured in free intervals around the transformed photo polygon, including across newline boundaries and around multiple images.
- Full-width text resumes above/below photos; centered photos can have text on both sides when sufficient space exists. Audio cards are still drawn by the existing player and placed on full-width rows outside image obstacles. Notes without photos retain the original native rendering path.
- Gallery → initial left/center/right alignment → repeated dashed placement contours. The actual image dimensions determine each outline; a uniform fit avoids changing the aspect ratio when drawing the border and plus. Original proportions also govern resizing, rotation and the fullscreen image viewer.
- Double tap activates a border, corner resize handles, rotation dot and a responsive toolbar on the photo inside the note. Dragging the photo moves it horizontally and vertically, including across text anchors; text is laid out again during each gesture. One completed gesture changes the stored marker once, avoiding intermediate text-history entries. Single tap opens fullscreen view; no separate photo edit/manage dialog.
- Seven inspected vector glyphs: shrink, expand, rotate left/right 90 degrees, horizontal reflection, delete (confirmation only), done. Controls use the note palette and compact rows on narrow screens. Tool action labels are localized in Ukrainian, Russian, English and German.
- Existing 0.16.13 markers still parse. Extended markers store normalized horizontal position and vertical offset relative to a text anchor; the same immutable image IDs and existing SQLite storage/backup code are retained, without a new schema migration. Downgrade to 0.16.13 will not understand extended geometry markers.
- Text selection/cursor hit-testing, scroll-to-search-result, hardware arrows, photo-marker atomic deletion and inline audio gestures have explicit floating-layout adapters. Native text/IME operations remain on the existing field; device-level behavior of those adapters is not verified yet.

## Validation performed locally
- Existing PhotoRulesTest: 19 assertions passed.
- FloatingPhotoFlowTest: 59,304 deterministic assertions passed (intrinsic/preview aspect, rotated boundaries, marker compatibility, raw↔visible mapping, movement, full/narrow/full line widths, center wrap, audio isolation, empty note, randomized multi-photo flow). The flow tests use a deterministic monospaced measurer; Android uses StaticLayout.
- Parsed seven changed/new Java source files plus the integrated AudioField hook with javac's syntax parser. Android API type-check/build was not performed: Android SDK/Gradle are unavailable in this environment.
- Visually inspected the actual seven vector path definitions rendered locally, with aspect-ratio contour examples.
- Verified four inline_photo.xml files have identical keys and valid XML. Git patch apply check performed against the full locally recovered photo sources and the exact inspected base contexts for InlineAudio, MainActivity and build.gradle (not a complete Android checkout).

## Outstanding validation before publication
- Codex: apply to 0.16.13, compile Android APK, run existing and new tests. Verify on real devices: IME composition, cursor navigation and selection/copy/paste, search highlight scrolling, photo import, gestures and edge scrolling, fullscreen, audio playback/seek/move in mixed notes, undo/redo, four languages, theme and backup/restore. Check performance with long notes and many photos. No APK/device verification was performed locally.
