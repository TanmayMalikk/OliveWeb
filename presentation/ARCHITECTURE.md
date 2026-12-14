# Architecture (cinematic film)
Vite + vanilla ES modules + GSAP + CSS 3D. Entry `index.html` -> `src/film/main.js`. Old slide engine (`src/scenes`, `src/nav`, `src/content`, `src/stage/DeviceStage.js`) is retired.

## src/film/
- `world.js` persistent 1920x1080 stage scaled to fit; screen-space environment (`env.night/dusk/day`, `env.key` light, vignette, grain);
  `#camera` = 3D world; `cam` object applied every frame as the inverse transform; floor shadows synced per frame (`addShadow`).
- `devices.js` persistent objects: `createPhone` (13 aluminium slices = real thickness, front glass w/ live canvas or genuine image, back w/ camera island + genuine mark, sheens, sleep overlay), `createWatch`, `createLaptop`.
- `type.js` world typography with masked line reveals (`reveal`/`conceal`).
- `timeline.js` `buildFilm(world, objects)` -> `{tl, checkpoints}`. All state change = tweens on the master tl (scrub/reverse safe).
- `director.js` checkpoint navigation (tweenTo), pause, restart, seek, holds (input gating per device), keyboard focus, BroadcastChannel `olive-film`.
- `hud.js` presenter overlay (H), hidden by default.
- `main.js` builds objects + initial composition, live sessions, keys.

## Live devices (unchanged, preserved)
`bridge/server.js` (scrcpy v3.3.3 -> WS, 127.0.0.1:8787, per-serial sessions `/video?serial=`), `src/stream/LiveDevice.js`, `src/input/DeviceInput.js`,
seam `src/stage/live.js initLive(canvas,{serial})`. Input mapping uses `getBoundingClientRect` -> exact when the phone is front-facing (holds).
URL params: `?user=<serial>&responder=<serial>` choose devices; `?t=<sec>` seeks (dev).

## Focus model
Hold reached -> that device's input enabled (pointer). Clicking the screen or pressing D gives it the keyboard; then every key goes to Android except Esc (releases).
Leaving a hold disables input and releases focus.
