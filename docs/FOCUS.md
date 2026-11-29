# BAEUM focus rules — "one clear next step"

Problem (measured 2026-11-30, first screen 411×891dp): Home had 12 tappables and 39 text
blocks with three equal "start studying" entries; Exam showed 6 equal buttons; Learn
duplicated Home's syllabus chips. Learners didn't know what to tap.

## Rules
1. **One primary (filled) button per screen.** Everything else is secondary (tonal/outlined),
   a quiet row, or a text link.
2. **Next step first.** Home's hero is chosen by `domain/focus/NextStepEngine`:
   heavy due reviews (≥10) → next syllabus lesson (not yet done today) → mistake vault (≥5)
   → light reviews / daily goal → done (Blitz).
3. **Hierarchy, not hiding.** Today's content (daily phrase, quests, syllabus) and the other
   exams stay visible as calm secondary cards. Only genuinely optional extras sit in a
   collapsed `DisclosureSection` (Home "More practice", Progress details). Nothing is more
   than 2 taps away. (Rebalanced after feedback that v1 of the focus pass felt empty.)
4. **No duplicates on one screen.** A feature has one entry point per screen.
5. **Glow is reserved** for the one primary card; other cards are calm.
6. **Labels never clip.** Fixed-width labels use `FitText` (auto-size down at large fonts).

## Checks (ClutterBudgetTest, merged semantics = items as users/TalkBack perceive them)
- **Primary buttons on the whole screen: max 1** (`PrimaryActionKey` on `BaeumPrimaryButton`).
- **Equal tappables side by side: max 4** (Home's four shortcut tiles are the widest row).
- **Loose first-screen budget** (tappables / texts), only to catch regressions:

| Tab | Original (unmerged) | Focus v1 (merged) | Now (merged) | Budget |
|---|---|---|---|---|
| Home | 12 / 39 | 7 / 14 | 9 / 32 | 11 / 36 |
| Learn | 9 / 30 | 6 / 12 | 6 / 12 | 8 / 16 |
| Speak | 6 / 15 | 6 / 11 | 6 / 11 | 8 / 15 |
| Exam | 7 / 25 | 5 / 13 | 6 / 19 | 8 / 24 |
| Progress | 1 / 30 | 5 / 16 | 5 / 16 | 7 / 20 |

Bottom navigation is excluded. Raise a budget only with a written design reason.

## Where does a new feature go?
Is it the most valuable thing to do *right now* for most learners? → teach NextStepEngine,
not a new button. Otherwise → a row inside the relevant DisclosureSection or its hub tab.

## Accessibility
- Hero button speaks the whole step ("Start lesson: 6 Basic Vowels… Lesson 1 · ~3 min").
- Collapsible headers announce expanded/collapsed; headings marked for TalkBack navigation.
- 200% font: verified via `ScreenshotTour.tourLargeText` (CTA stays on screen, no clipped labels).

## Still to validate with people
5-second test (5–8 learners, EN/ID): "What would you tap to study now?" — target ≥ 90% on
the hero button. Record results here.
