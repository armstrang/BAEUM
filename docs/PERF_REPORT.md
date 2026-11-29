# BAEUM performance report — v0.1-beta-5 (branch fix/audit-beta-5)

## Measured here (JVM sandbox, no emulator)

| Metric | Before | After | How |
|---|---|---|---|
| Release AAB | 13.9 MB | **8.4 MB** (−40%); **9.0 MB** after Compose BOM 2026.11 + Material3 1.5 (newer libraries) | `bundleRelease`, R8 on |
| Pretendard fonts (4 weights) | 6.2 MB | **1.66 MB** | `tools/subset_fonts.py` (Latin + KS X 1001 2,350 hangul + jamo + every char the app uses); `FontCoverageTest` |
| Banner images | 2.5 MB JPEG (1376 px) | **153 KB WebP** (1080 px) | visually identical |
| Full-screen backdrop redraws | 60 fps forever, every screen | **8 fps**, paused when not resumed, off in Reduced motion / Battery Saver | code |
| CTA shimmer | 60 fps forever per button | **2 glints then idle** | code |
| TTS service bind | during cold start | **+1.2 s after start** (tap earlier still works) | code |
| Vocabulary search (6,643 words) | main thread, every keystroke | **debounced 180 ms, Dispatchers.Default** | code |
| Baseline profile in AAB | none | `baseline.prof` present (library rules) | bundle listing |

## Needs an emulator (CI job `.github/workflows/baseline-profile.yml`)
- App-specific Baseline + Startup Profile (startup → every tab → scroll).
- Macrobenchmarks: cold start with vs without profile (`StartupTimingMetric`),
  frame timing across tabs (`FrameTimingMetric`). Results uploaded as workflow artifacts;
  targets: TTID ≤ 900 ms mid-range, 0 frames > 50 ms.
Run it from GitHub → Actions → "Baseline Profile & Benchmarks" → Run workflow.

## Deliberately not changed
- `SharingStarted.Eagerly` flows: they feed collectors started in the ViewModel's init,
  so `WhileSubscribed` would not stop them and would risk stale `.value` reads.
