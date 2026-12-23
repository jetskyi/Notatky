# PROJECT_STATE

Updated: 2026-12-23

## Baseline and handoff

- Published 0.16.17: tag `build-100070`, commit `d168133cdf8fcee823fcd1431d24f60b8b641257`.
- Working branch: `development`. The 0.16.18 candidate was already based on that published commit.
- The release workflow and permanent signing configuration remain unchanged. No release was published during this review.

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

## Working candidate 0.16.15 — checklists
- Incremental local handoff: Notatky-v0.16.15-candidate.patch, based on the exact locally supplied 0.16.14 candidate (apply 0.16.14 first if needed). No remote repository writes or release operations. Published version after 0.16.12 has not been independently rechecked.
- Optional checklist creation: a separate home-screen checklist button creates a note with a `List — name` title (localized); the note toolbar adds an independent embedded checklist at the current text position with initial left/center/right alignment. Ordinary note creation remains unchanged.
- Creation asks for the list name and initial number of items, then item labels; the full-width plus adds items. The name and individual labels can be edited; individual items can be removed. Each checkbox has pending, completed (green tick), skipped/not done (red cross). A single tap toggles completion; a double tap changes the item to red. One progress bar displays adjacent green and red segments as fractions of all items, plus counts and remaining track. No daily automatic reset.
- Both list formats use the same local data model and rendered controls. Standalone lists use the full note width. Embedded lists can be moved and resized via the existing floating-object mechanism (double tap the header, drag, corner handles, shrink/expand, remove and done). Rotation and mirroring controls are excluded. The text flow reserves the actual list rectangle, not a full-width text row. Completion asks whether to delete or keep: keeping a standalone list returns to the note list and preserves it; deleting uses the existing note-trash action. Embedded completion can remove only that widget or keep it in place. A mixed-content note is never trashed by completing one of its widgets.
- Checklist marker payloads are versioned, bounded, and contained entirely in the existing note body. They include item names/states and geometry; no database schema change or separate bitmap storage. Existing photo markers continue to parse; checklist IDs are excluded from photo-store references. Search projection and plain-text export decode list labels; a truncated preview does not show the encoded payload. JSON backups retain the marker and all state via the original body. The Android import/backup and reader-mode scroll behavior still need end-to-end testing. Downgrading to 0.16.14 does not render checklist markers.
- Technical limits: 200 entries per checklist, up to 500 characters per entry, 120 per list title. Embedded lists are independent objects, not shared live links to standalone notes. Existing edit-history and note persistence mechanisms are reused.
- Validation: PhotoRulesTest passed 19 assertions, FloatingPhotoFlowTest passed 59,304 assertions, ChecklistRulesTest passed 3,035 checklist and 349 mixed-flow assertions. Java syntax parser passed for 6 complete changed classes plus the MainActivity and AudioRules recovered fragments. All 17 resource keys match across uk/ru/en/de; XML is valid.
- Only local patch sources and known base contexts were available, not a full Android checkout or SDK. Apply-check was performed against recovered exact contexts, not a complete checkout. Because the main-screen insertion is an exact single-line replacement with no neighboring source context available, use `git apply --unidiff-zero --check Notatky-v0.16.15-candidate.patch` and then `git apply --unidiff-zero Notatky-v0.16.15-candidate.patch` on the 0.16.14 base. Codex must verify actual repository context, compile Android APK, and run tests/device checks before release. Verify standalone and embedded list creation, tap/double-tap, editing, long lists/scroll, drag/resize, text/audio/photos, search, backup/restore, undo, themes and all four languages.


## Working candidate 0.16.16 — checklist interface revision
- Local incremental handoff: `Notatky-v0.16.16-candidate.patch`, based on the previously supplied local 0.16.15 candidate. No repository write, APK build or publication.
- Replaced the initial item-count prompt and second dialog with a single creation form containing a list title, one editable item tile, and a centered full-width plus. Up to five item tiles can be entered before creation; the existing 200-item limit applies after creation. Invalid empty items are highlighted. Four UI languages remain supported.
- Standalone checklist notes now route to a separate native scrollable screen, without the ordinary note body/editor, nested checklist card, duplicated note title or photo/audio insertion tools. Item rows have individual borders and spacing. The list retains its native folder, star, pin, reminder, metadata, sharing, search, trash, customization and local undo/redo actions. A large plus creates an editable tile inside the list; its check icon saves it, its close icon cancels it. Leaving the list through normal back/finish saves any nonempty pending tile. The pencil opens the list-content form with editable title, item labels, add/remove and save; status marks and progress persist.
- Embedded checklist rows are distinct bordered tiles. Only the checkbox, pencil, add and finish controls consume content actions. Double-tap on the title, labels or non-control space selects the floating object; selected objects prioritize dragging/geometry, with a done button to return to content interaction. The same toolbar/rotation dot used for photos now provides rotation and left/right 90-degree actions for lists. Side, top/bottom and corner handles support independent width/height adjustment and movement; mirroring stays disabled. Width is bounded to 25–100% of note width; the height factor is 75–200% of natural scaled height. Rotated geometry is fitted horizontally and text is excluded from the rotated polygon. Independent height scaling also scales the widget's rendered content vertically. The inverse coordinate transform maps checkbox/buttons back to their visible local locations after rotation and resize.
- 0.16.15 checklist markers parse unchanged. New marker suffix stores rotation and vertical scale only when different from the defaults; names, item states, note body and bitmap references remain compatible with current storage and backup. A standalone marker mixed with ordinary text does not enter the standalone screen or cause the note to be deleted by completing a widget. Downgrading to 0.16.15 cannot display the new geometry suffix.
- Local tests: PhotoRulesTest passed 19 assertions, FloatingPhotoFlowTest passed 59,304, ChecklistRulesTest passed 3,122 checklist and 920 mixed-flow assertions. Tests cover legacy markers, extended markers, independent side/height scaling, rotated hit coordinates, tile gaps/non-control areas, five-item creation limit, standalone routing and text flow. Java syntax parser passed for all seven complete changed Java classes and the modified MainActivity fragments. Four localized checklist XML files have equal keys; all are well-formed.
- Only local recovered source and verified patch contexts are available, not a complete Android checkout. The patch is checked against those local files; the Android API type-check, APK build and runtime/device behavior (including IME, standalone actions, accessibility and geometry gestures) remain unverified. Codex must apply against the actual 0.16.15 repository with `git apply --unidiff-zero --check` and `git apply --unidiff-zero`, run compilation/tests, verify the existing note functions, previous images and all list interactions on device, and publish only after validation.

## Working candidate 0.16.17 — editor scrolling and note quick actions
- Hid the two search navigation arrow buttons (handlers and jump implementation retained). Kept search count row height stable during debounced search refresh; entering edit mode does not select/jump to an old search hit. Preserve the reader's approximate top text offset when entering editing.
- Added pin, star and reminder icons in the fixed bottom-left footer of the long-press note actions dialog. Uses existing toggle and reminder actions; blank-space/group/trash menus remain unchanged. No new UI strings.
- Native note editor: vertical drag after touch slop, native taps/long press/horizontal gestures, bounded OverScroller inertia, cancelled on new touch, text changes, viewport size change and detach. Floating-note scroll releases also request inertia; photo/list controls and audio seeking keep their existing gesture handling.
- Plain text bypasses attachment parsing when no marker start exists. Existing audio/photo spans with matching positions are retained instead of recreated after each keypress. Database, marker formats, backup, four locales, media and note actions unchanged.
- Local validation: NoteScrollRulesTest passed 4,013 assertions; PhotoRulesTest passed 19; FloatingPhotoFlowTest passed 59,304; ChecklistRulesTest passed 3,122 checklist and 920 mixed-flow assertions. Java syntax parsing passed for three complete files and two recovered class fragments. All old Java hunk lines were matched to the published source; git apply checked against locally recovered exact contexts, including the complete InlinePhoto source. Main source 0.16.16 read-only check, no repository modification. Full Android compile, physical-device scrolling, Samsung keyboard/IME, photo/list and audio regression tests remain required.


## Verified candidate 0.16.18

- Local version name 0.16.18, default build/versionCode 32. CI continues to allocate increasing version codes using its existing workflow.
- Corrected invalid Java escape sequences in the candidate and kept focus in the search input while typing. The search panel now supports clearing, previous/next navigation, contextual result selection and an empty-result message in all four languages.
- Search results follow title and body order. Embedded checklist labels are searched as visible text, with correct original marker positions, highlighting and navigation. Standalone checklists use the same search panel. The title divider stays with the title when a note background is enabled.
- Added deterministic search and locale tests. Java regression suites and desktop SQLite regression tests passed. Android debug and signed release builds were verified locally with the existing permanent certificate and package `ua.notatky.app`.
- Android lint reports 75 errors and 202 warnings. Comparison with published 0.16.17 found the same 75 errors, with no added or removed error messages. Lint remains failing on existing findings.
- Android device and visual testing were not performed. Verify keyboard interaction, scrolling to results and embedded checklist highlighting on a phone.
- Complete source patch: `handoff/Notatky-v0.16.18-verified.patch`, relative to the published 0.16.17 commit above. The original candidate patch is retained for reference and excluded from the verified patch.


## Verified 0.16.19

- Base for this release: published 0.16.18, tag `build-100071`, commit `73919122a155107e2858c83d280582da7cebda50`. The candidate in development was based on 0.16.17 and already included in the branch.
- The note search panel is a floating popup anchored to the toolbar. It overlays the note, preserves the query on reopening and closes after selecting a result. Previous/next navigation keeps it open.
- The same popup is used for standalone checklists. Corrected its visibility and back-button handling, and hide the keyboard with the popup's window token when dismissing it.
- Search controls have a separator, white arrows and spaced result tiles. Version name is 0.16.19 and the default local version code is 33. CI version allocation and signing remain unchanged.
- Android release compilation and permanent-signature verification are performed with release versionCode 100072. Java regression suites and locale resource checks are run locally. Physical-device and visual verification remain outstanding.
- Source patch: `handoff/Notatky-v0.16.19-candidate.patch`. Its baseline is published 0.16.17. The release-specific verified patch is based on 0.16.18.


## Verified 0.16.20 — toolbar-integrated search

- Release base: published 0.16.19, tag `build-100072`. The candidate in development was based on the older 0.16.17 main source. Main remains unchanged.
- Search temporarily replaces the note toolbar with a search icon and text field. The floating results surface contains the counter, navigation arrows and suggestions.
- Tapping outside dismisses the suggestions. User vertical drags and Back restore the original toolbar, including on standalone checklists.
- Corrected scroll handling so programmatic jumps to search results and layout changes do not exit search mode. The toolbar popup is shown after its anchor has been laid out.
- Version name 0.16.20, default local version code 34. Release build uses versionCode 100073 and the existing permanent signing certificate.
- Android release compilation, certificate and package checks, 39 Java regression suites and locale resource checks are performed locally. Physical-device and visual testing remain outstanding.
- The original candidate patch is retained. The release-specific verified patch is `handoff/Notatky-v0.16.20-verified.patch`, relative to published 0.16.19.


## Working candidate 0.16.21 — restore original floating search UI and align controls
- Reverted the toolbar-replacement/search-mode changes introduced for 0.16.20. The note title/date and normal toolbar icons remain visible exactly as in the prior 0.16.19 floating-search behavior.
- Restored the same prior behavior for standalone checklist search. No toolbar replacement, scroll-to-exit mode, or special search toolbar remains.
- Kept the floating search popup and result tiles. Only the popup controls were adjusted: clear icon, match counter, previous arrow and next arrow now share a consistent 44dp control height and are centered vertically. Navigation arrows use the app's vector-drawn icon views instead of text glyphs, avoiding font-baseline misalignment.
- Search input is also centered vertically in the same 44dp row. Existing popup divider, spacing, white icon theme and result selection behavior are retained.
- Candidate version name 0.16.21, default local version code 35.
- Source-level integration checks confirm the toolbar-mode methods are absent and the original popup toggle is restored. Android compilation, automated tests and physical-device verification have not been run for this candidate.
- Candidate patch: `handoff/Notatky-v0.16.21-candidate.patch`, relative to the published main baseline.
