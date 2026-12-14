# Project State
_Updated: 2026-12-04_

## Status: full film functional, reviewed twice, QA'd (2026-12-04)
The slide engine is retired. New film engine in `src/film/` (see ARCHITECTURE.md, MOTION_TIMELINE.md). Entry: `index.html`; presenter window: `presenter.html` (BroadcastChannel `olive-film`).
Run (dev): `node bridge/server.js` + `npx vite` -> http://127.0.0.1:5180/ . Prod: `npm run presentation` -> http://127.0.0.1:8787/.

## Milestones
- [x] Agents (.claude/agents, 14) + CLAUDE.md delegation rules. New agents load on next session start; this session invokes them via general-purpose + model.
- [x] Product/role/asset audit -> COVERAGE.md, ASSET_MANIFEST.md, EMERGENCY_WALKTHROUGH.md; genuine assets in public/brand, stills in public/rec/stills, captures in public/screens.
- [x] Bridge: per-serial multi-device sessions (emulator-5554 User "presuser", emulator-5556 Safe Contact).
- [x] Prototype 0-27s (opening -> live hold -> continuation), independent review (qa/review1), device realism pass (qa/render1).
- [x] Full 196 s timeline: 13 checkpoints, 7 live holds (user x6, safe x1). See MOTION_TIMELINE.md.
- [x] Review 2 (qa/review2) fixes; QA (qa/qa3): nav/hurry/reverse/pause/restart, input mapping 1366-2560, gating in transit, per-device holds,
      stream persistence, reconnect ~2.8 s, 59.8 fps mean / 58.5 1%-low on Intel UHD (headed, 1920x1080). Esc/click-focus bug fixed.
- [x] Brand authenticity: all brand files sha256-match sources. Old slide engine moved to _legacy/.
## Open
- Occasional transient raster gap on secondary phones during fast turns (now dark, not pale); one off-frame Tree phone at ~180 s.
- Not tested: real fullscreen (headless), physical USB device, live admin (Olive Tree) session, live emergency step (deliberately not triggered).

## Known constraints
- Olive app on emulator-5556 captures as blank (secure screen) -> fallback to genuine still, labelled.
- No Olive Fitness / Olive Tree screen captures (aliases disabled / no admin session) -> icon + name only.
- Live emergency step hits the real Firebase project + emails admins: presenter-only, see EMERGENCY_WALKTHROUGH.md.
