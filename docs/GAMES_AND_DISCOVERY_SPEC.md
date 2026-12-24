# SANAD Play & Discovery — Implementation Specification
Version: 1.0
Status: approved product direction; phased implementation required.

## Goal
Make SANAD enjoyable to revisit even when students do not currently need help. Play supports belonging, light entertainment and learning while keeping peer support central.

## Play home
- Continue playing (only when prior progress exists).
- Recommended for you, with a short explanation.
- Quick 2-minute games.
- Medical learning games.
- Relax / non-medical puzzles.
- Play with friends appears only after real multiplayer is ready.

## Optional preference setup
Ask once, with Skip:
- Interests: medical quizzes; anatomy and physiology; clinical cases; word games; logic puzzles; memory games; casual games; multiplayer.
- Round length: under 2 min, 2–5 min, 5–10 min.
- Challenge: relaxed, balanced, difficult.
Allow edits under Profile > Play preferences. The entire catalogue remains browseable without answering.

## Initial original game catalogue
1. Term Match — pair medical terms with concise student-friendly meanings.
2. Word Sprint — find medical vocabulary in a letter grid; untimed mode available.
3. Memory Pairs — match words, symbols or general-knowledge pairs; offline.
4. Logic Break — short non-medical logic puzzles; offline.
Use original content or properly licensed assets; do not copy proprietary game art or question banks.

## Recommendation rules
Use explicit preferences, game category, selected difficulty and the user's own voluntary recent play. Explain each recommendation. Provide Not interested, Show me less and Reset recommendations. No hidden profiling.

## Multiplayer later phase
Friend challenges and small-group rounds require invite links initiated by the user, server-validated scores, anti-cheat checks, block/report controls and opt-in pseudonymous leaderboards. Do not expose the feature before it works.

## Healthy engagement
No gambling, betting, loot boxes, manipulative streak penalties, pay-to-win, forced notifications, autoplay or ad gates. Cosmetic badges only. Do not award SANAD Credits for repetitive taps or low-quality game activity.

## Offline, accessibility and privacy
Cache compact game definitions/assets; store progress locally and sync safely. Support Arabic/English, RTL/LTR, scalable text, screen readers, pause/restart and intermittent connectivity. Collect only starts, completions, voluntary ratings and preference/hide/reset events. Explain analytics and provide controls.

## Release gates
- Three functional games, not mock tiles.
- End-to-end test for every game.
- Offline start/play/reopen test.
- Arabic/English and RTL/LTR test.
- Preference-based ordering and reset tests.
- Accessibility and low-end Android checks.
- No placeholder buttons or unimplemented multiplayer claims.
