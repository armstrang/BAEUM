# BAEUM "Soft Atelier" — shape & motion tokens

Why rounded: curvature preference is one of the most replicated findings in visual
aesthetics (Bar & Neta 2006, 2007; Bertamini et al. 2016; Vartanian et al. 2013).
Why springs: Material 3 Expressive replaces duration easing with physics; springs keep
velocity when interrupted, so motion never "jumps".

## Shapes (`ui/theme/BaeumShapes.kt`) — the only corners allowed
| Token | Radius | Use |
|---|---|---|
| Pill | 50% | buttons, text chips, toggles, progress tracks |
| XL | 32 dp | sheets, hero cards, dialogs, dock, screen containers in transition |
| L | 24 dp | cards, list groups, quiz options |
| M | 18 dp | inner tiles, inputs, rows, study-tool tiles |
| S | 12 dp | small badges, compact chips |
| Seal | superellipse | icon containers (DojangSeal) |
| Circle | — | avatars, audio buttons, dots |

`SoftShape` adds corner smoothing 0.6 (curve starts 1.6× the radius along each edge).
Nested rule: inner radius = outer − padding, rounded to the nearest token.

## Motion (`ui/theme/BaeumMotionTokens.kt`)
| Token | damping / stiffness | Use |
|---|---|---|
| spatialFast | 0.9 / 1400 | chips, toggles, press sink |
| spatialDefault | 0.8 / 700 | cards, nav indicator, page & container transforms |
| spatialSlow | 0.8 / 300 | hero elements, answer reveal, empty-state float |
| effectsFast | 1.0 / 3800 | exits, quick fades |
| effectsDefault | 1.0 / 1600 | colour/alpha changes |
| effectsSlow | 1.0 / 500 | ink ring, long fades |
| celebrate | 0.55 / 400 | ★★★ stamp, correct-answer pop only |
| loop / timed | duration | infinite loops, staggers, linear sweeps |

All tokens take `reduced` → snap. Reduced motion = in-app toggle **or** Android
"Remove animations". Material components use `MotionScheme.expressive()`
(standard when reduced). Guard: `DesignTokenGuardTest`.

## Signature moments
- Dock: indicator glides, stretches and morphs squircle → pill; icons fade their duotone in.
- Drill-in/back: shared-axis Z; predictive back shrinks the page (Android 14+).
- Container transform: Home tools & Learn cards bloom into their screens.
- Press: quick sink, ~3% springy rebound, ContextClick haptic.
- Quiz: result colour spreads from the fingertip; correct pick pops.
- ★★★: cookie-shaped gold seal drops in, confirm haptic, ink ring.

## Checking it
`./gradlew testDebugUnitTest -Pbaeum.screenshots=true --tests '*ScreenshotTour*'`
→ `app/build/screenshots/` (includes `trans_*` mid-transition frames).
Frame timing: GitHub Actions → "Baseline Profile & Benchmarks" (containerTransform, scrollTabs).
