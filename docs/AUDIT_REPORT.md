# BAEUM (배움) — Pre-Release Audit Report

**Commit:** `5791bab` (v0.1-beta-4, versionCode 4) · **Date:** 2026-11-29 · **Mode:** read-only static audit

> **Limitation:** The audit workspace has no Android SDK, so `./gradlew testDebugUnitTest lint` could **not** be run here. The findings come from reading the code. CI (`build-apk.yml`) already runs `:app:testDebugUnitTest` on every push and PR. Lint results are still unverified, so run `./gradlew lint` once in CI.

## Summary

**Verdict: ready for Play Store closed testing after the P0s are fixed.** The codebase is better than most solo beta apps. It has clean domain engines (`domain/fsrs`, `domain/exam`, …), a repository layer, seeding on `Dispatchers.IO`, inexact alarms (no `SCHEDULE_EXACT_ALARM` needed), contextual mic and notification permission requests, no `GlobalScope`/`runBlocking`, no committed keystores or `.env` files, and an honest privacy policy.

| Severity | Count |
|---|---|
| P0 Blocker | 2 |
| P1 High | 4 |
| P2 Medium | 6 |
| P3 Low | 4 |

## Findings

| ID | Sev | Area | Location | Issue | Fix | Effort |
|---|---|---|---|---|---|---|
| A-01 | **P0** | Data | `data/local/BaeumDatabase.kt:41` | `fallbackToDestructiveMigration(dropAllTables = false)` at `version = 1`. Any schema change in a future update will **wipe all user progress** (FSRS cards, streak history, exams) for Play users. | Remove the destructive fallback before the first public release. From v2 on, ship explicit `Migration`/`@AutoMigration(from=1,to=2)`. | 1 h now, plus about 1 h per future migration |
| A-02 | **P0** | Data | `app/schemas/` missing | `room.schemaLocation` is set (`build.gradle.kts:88`) but the v1 schema JSON is **not committed**. Without it, AutoMigration and migration tests are impossible later. | Build once and commit `app/schemas/com.example.data.local.BaeumDatabase/1.json`. Add a `MigrationTestHelper` test when v2 arrives. | 0.5 h |
| A-03 | P1 | Data/Backup | `res/xml/backup_rules.xml`, `data_extraction_rules.xml` | Both are untouched templates. Auto Backup does back up everything by default, so progress survives a phone change. Not reviewing these files is still a risk, because cache or large seed data may be included in the backup. | Explicitly include `database` and `sharedpref`/DataStore and exclude cache. Test with `adb shell bmgr`. | 1 h |
| A-04 | P1 | Store/Legal | README, `Topik2MockBank.kt:4`, store copy | The README says "Simulasi Ujian TOPIK & EPS-TOPIK **Autentik**" and the code says "Authentic NIIED-modeled". TOPIK/EPS-TOPIK are names of official programmes, so Play may treat "authentic/official" wording as misleading or impersonation. The questions themselves look original, which is good. | Use "simulasi bergaya TOPIK" / "TOPIK-style practice" in the store listing and UI. Add the line "Tidak berafiliasi dengan NIIED/HRD Korea". | 0.5 h |
| A-05 | P1 | i18n | `data/audio/KoreanAudioController.kt:194` (+ ~543 `Text("…")` literals in screens) | The TTS-missing message is English-only, and that is the most common failure on budget phones for Indonesian users. Most UI strings are inline Kotlin (`bText(en, id)`) rather than `strings.xml`. | Short term: localize the TTS message and add an "Install Korean voice" button (`TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA`). Long term: move strings to resources. | 1 h / 1–2 days |
| A-06 | P1 | CI | `.github/workflows/build-apk.yml` | `permissions: contents: write`, and **every push to main** creates or `--clobber`s a GitHub Release. Lint is not run. There is no step that runs only on PRs and keeps signing secrets away from PR code. | Add `./gradlew lint`. Create releases only on tag push or `workflow_dispatch`. Restrict `contents: write` to the release job. | 1 h |
| A-07 | P2 | Correctness | `domain/fsrs/FsrsScheduler.kt:56–77, 245–253, 295` | The README says FSRS-4.5, but the code mixes versions. It uses the **FSRS-4.5 17-weight defaults** together with the **FSRS-5 formulas** for exponential initial difficulty (`w4 − e^{w5(G−1)} + 1`) and short-term stability (w17/w18 constants). FSRS-4.5's D₀ is linear (`w4 − (G−3)·w5`). Initial difficulties shift (Good: 5.32 vs 7.21), so intervals don't match the 4.5 reference. | Choose one version. The simplest is FSRS-5 with its 19 default weights. Then update the README and add golden-value tests against py-fsrs. | 2–3 h |
| A-08 | P2 | Correctness | `domain/exam/ExamEngine.kt:744–754` | TOPIK I (80/140) and TOPIK II (120/150/190/230) cut-offs are correct. The **EPS-TOPIK** "Competitive ≥140" band and the **TOPIK Speaking** bands (30/60/90/120/150/170) don't match a published source that I could verify. | Check them against HRD Korea / NIIED documents and cite the source in a code comment, or label them "perkiraan". | 1 h |
| A-09 | P2 | Architecture | 45 of 67 Kotlin files > 300 lines; largest: `ExamScreens.kt` 2317, `BeginnerSyllabusScreen.kt` 2266, `HomeDashboardScreen.kt` 1709, `BaeumViewModel.kt` 1534 | God files slow builds, make it hard for AI agents to edit them safely, and the single huge ViewModel causes wide recomposition. | Split per screen/sub-feature (one file per exam type, one per syllabus phase). Give each feature its own ViewModel. Do this gradually from v0.2. | 2–4 days |
| A-10 | P2 | Architecture | `build.gradle.kts` `namespace = "com.example"` | The namespace and packages are `com.example` while the applicationId is `com.armstrang.baeum`. It works, but stack traces look generic, and it is a template leftover. | Rename the package to `com.armstrang.baeum` in one dedicated commit, and update the R8 keep rules (`proguard-rules.pro` hardcodes `com.example.data.repository.*`). | 2 h |
| A-11 | P2 | Design | 53 × `Color(0x…)` in `ui/screens` | Hardcoded colors bypass the theme. Dark-mode contrast can't be guaranteed. | Move them to `ui/theme/Color.kt` tokens. Check WCAG AA (4.5:1) for each light/dark pair. | 3 h |
| A-12 | P2 | A11y | 61 × `contentDescription = null` | Some are decorative (fine). Icon-only buttons need labels. Hangul text is not marked with a Korean locale, so TalkBack reads it in an Indonesian voice. | Audit every `IconButton`. Add `Modifier.semantics { }` / `LocaleSpan(Locale.KOREAN)` on Korean text. | 3 h |
| A-13 | P3 | Code | 17 × `!!` (e.g. `UserPreferencesRepository.kt:763`) | Mostly safe (ThreadLocal `get()!!`), but each is a crash point. | Replace with `java.time.LocalDate.now().toString()` (minSdk 24 needs desugaring), or keep and add a comment. | 1 h |
| A-14 | P3 | Docs | `README.md` badge + download link | Says `v0.1-beta-3`, but the code is beta-4. | Update the badge and link, and add a CHANGELOG.md. | 15 min |
| A-15 | P3 | Size | `res/font/` 7 files | Cormorant Garamond, Outfit and Plus Jakarta Sans have no Hangul glyphs. Check that Korean text never uses them, otherwise the system fallback breaks the look. Pretendard ×4 adds several MB. | Use Pretendard only for Korean text. Consider a variable Pretendard or downloadable fonts. | 1 h |
| A-16 | P3 | Perf | — | No Baseline Profile, so cold start on low-end phones is slower than it needs to be. | Add `androidx.baselineprofile` in v0.2. | 2 h |

## What was checked and is fine
- **Secrets:** `.gitignore` covers `*.jks`, `*.keystore`, `.env`, `*.aab`, and none of them are tracked. Release signing reads only from CI secrets. Firebase dependencies are commented out, so no tracking SDK is bundled.
- **Manifest:** no `INTERNET` permission (truly offline). `StudyReminderReceiver` has `exported=false`. The boot receiver is exported but only handles system broadcasts (BOOT/PACKAGE_REPLACED/TIME changes), which is acceptable.
- **Permissions:** `RECORD_AUDIO` is requested only in Pronunciation Lab / Live Conversation, and `POST_NOTIFICATIONS` only in Settings. Both are contextual and match the privacy policy.
- **Alarms:** `setInexactRepeating`, rescheduled after reboot and time changes.
- **Threading:** seeding and repository writes use `Dispatchers.IO`. No GlobalScope, runBlocking, or TODO/FIXME left in main.
- **TTS:** handles `LANG_MISSING_DATA` gracefully (only the message needs work, see A-05).
- **Exam content:** questions appear to be original compositions, not copied past papers.
- **Tests:** 14 unit test files cover the FSRS ViewModel, quiz, exam mocks, habit/blitz, pronunciation, preferences and vocabulary. Missing: Room migration, exam timer during process death, streak day rollover across timezones.

## Fix roadmap
- **Sprint A, before Play upload (~2 h):** A-01, A-02, plus the quick A-04 wording and A-14.
- **Sprint B, during closed testing:** A-03, A-05 (TTS message), A-06, A-07, A-08.
- **Sprint C, v0.2:** A-09 to A-13, A-15, A-16.

---

## Fix status — branch `fix/audit-beta-5` (v0.1-beta-5)

Verified locally: `testDebugUnitTest` **67/67 pass**, `lintDebug` **0 errors**, `assembleDebug` and a signed `bundleRelease` (R8 on, throwaway key) build OK (AAB 13.9 MB).

| ID | Status | Notes |
|---|---|---|
| A-01, A-02 | ✅ Fixed | No destructive fallback; `1.json` committed; `RoomSchemaGuardTest` |
| A-03 | ✅ Fixed | Backup = database + sharedpref + datastore only |
| A-04 | ✅ Fixed | "Authentic/Official" removed from UI + README; non-affiliation notice in Exam Center |
| A-05 | ✅ Fixed | Bilingual TTS notice + install button. Resource strings now follow the in-app language (`ProvideInAppLanguageResources`), `values-in` added, `locales_config` declared. In-app copy intentionally stays in `bText(en, id)` (already live-switching; moving ~1,000 literals to XML adds risk without user-visible gain) |
| A-06 | ✅ Fixed | Lint in CI; releases only from `v*` tags / manual run |
| A-07 | ✅ Fixed | Consistent FSRS-5 + golden tests |
| A-08 | ✅ Fixed | EPS/Speaking bands labeled estimate; sources documented |
| A-09 | 🟡 Mostly | 13 files split; `ExamSessionController` + UI models extracted from `BaeumViewModel` (1,534 → 1,341 lines, same API). Still long: a few single composables (e.g. lesson player ~1.3k lines) and data catalogs — splitting those safely needs on-device testing |
| A-10 | ✅ Fixed | Package `com.armstrang.baeum`; R8 rules updated |
| A-11 | ✅ Fixed | 0 `Color(0x…)` left in screens; core text colors ≥ 4.5:1 |
| A-12 | ✅ Fixed | All IconButtons were already labeled; Hangul text tagged `ko-KR`; exam options use radio semantics |
| A-13 | ✅ Fixed | UI/quiz `!!` removed; ThreadLocal `get()!!` kept (safe) |
| A-14 | ✅ Fixed | v0.1-beta-5, README, CHANGELOG |
| A-15 | ✅ Fixed | Unused Outfit/Plus Jakarta removed; serif is Latin-only text |
| A-16 | ⏸ Blocked | A Baseline Profile must be generated on an emulator/device; this sandbox has no KVM. Compose library profiles already ship via profileinstaller. Next step: add a `:baselineprofile` module and run it in CI on an emulator |

### UI/UX pass (ui-ux-pro-max checklist + Robolectric screenshot tour, EN/ID, dark/light)
- Launcher icon rebuilt as vector (adaptive + monochrome themed icon); notification icon uses the same "배" + sparkle mark.
- `BaeumIcons` registry; distinct icons for Words/Cards/Quiz/Grammar; emoji-as-icons replaced with vector `IconLabel`.
- Onboarding radio semantics; home time-of-day pill matches greeting; track chips no longer truncated (48dp).
- Uniform level notation on exam cards; Progress readiness copy localized.
- `ScreenshotTour` (dev-only): `./gradlew testDebugUnitTest -Pbaeum.screenshots=true --tests '*ScreenshotTour*'` → `app/build/screenshots/`.
