# PROJECT_STATE

Updated: 2026-12-05

## Baseline
- Published Android version: 0.16.12, build 100060.
- Release: https://github.com/jetskyi/Notatky/releases/tag/build-100060
- Published source commit: d41e9cc1b53da76c0062f330ed6b986bddf1866a (main).
- Development branch initialized from this exact commit; future changes belong here.
- Previous candidate patch is integrated in the published baseline; no new unpublished code patch has been requested or produced in this step.

## Verification
- GitHub release metadata confirms APK, certificate and SHA256SUMS assets.
- GitHub Actions push run 47534111151 reported success for Build Android APK.
- No independent device testing or APK installation performed in this step.
- Ukrainian default resource file values/individual.xml is present in published source; a separate values-uk/individual.xml is not required for fallback. Russian, English and German files are present.

## Next work
- Await next user-defined feature or bug report; inspect current development sources before implementation.
- Preserve existing functions, data compatibility and four languages.
- Validate actual changes and generate a Git diff patch against the current published baseline.
- Codex alone handles publication. Do not write to main as part of GPT development.

## Working candidate 0.16.13 — inline photos
- Adds image import, repeated aspect-ratio placement outlines, left/center/right alignment, immutable photo storage, note duplication, archive/JSON backup and restore, and geometry controls (resize handles, rotation, mirror, move/remove).
- Native read mode and separate wrapped preview use text flow beside photos; native typing mode keeps image blocks on separate lines to preserve IME, text selection and inline audio. Live wrapping during typing and wrapping across explicit paragraph breaks remain open.
- Includes customization sliders glyph and monochrome pixel pencil from the previous UI request. Earlier UI patch was not present in development; the customization layout is now grouped, preview outlined, category tabs direct with counts and empty state, and buttons/tiles have visual tap feedback. Device verification remains outstanding.
- Four localizations; additive DB schema migration 12 → 13. Image import normalizes to at most 2048px. No publication.
- Validation status: PhotoRules.java and PhotoRulesTest.java compiled using desktop javac; all 19 assertions passed. Android compilation/device tests not performed here.
