# Live device bridge (PoC)

Approach: own Node bridge speaking the raw scrcpy-server v3.3.3 protocol (jar in `vendor/`,
from GitHub Genymobile/scrcpy v3.3.3). No scrcpy CLI, no Tango packages; only dep is `ws`.
Why: the 8093 "Android Viewer" is a self-contained app (WebSocket + VideoDecoder, no reusable
API), so it cannot be embedded in our frame/transforms. Raw protocol was ~300 lines and reliable.

Flow: adb push jar -> `adb forward tcp:0 localabstract:scrcpy_<scid>` -> `app_process ...Server 3.3.3
tunnel_forward=true audio=false control=true max_size=1440 h264` -> video socket (dummy byte, 64B
device name, codec meta, frame packets) + control socket. Bridge parses the SPS (size + avc1 string),
prepends config to keyframes, and fans out. New viewers trigger RESET_VIDEO (type 17) for a keyframe.
Session persists across browser reconnects; auto-restarts after 2 s if server/adb drops.

Run: `npm run presentation` (build + bridge + browser) or `npm start`; or `npm run bridge` alone.
Windows: `Start-Presentation.ps1`. Audience http://127.0.0.1:8787/ , presenter /presenter.html.
Static root: `dist/` if dist/index.html exists, else presentation/. Vite dev (5180) proxies /bridge -> 8787.
Endpoints work with or without a `/bridge` prefix (/video, /control, /api/*). Origin: localhost/127.0.0.1 any port.
Env: PORT, MAX_SIZE, BIT_RATE, MAX_FPS, DEVICE (preferred serial; default first `device`, emulator or USB).
API: /api/devices, /api/status, /api/connect?serial= (switches session), /api/preflight
(adb version, devices+model, selected, jarPresent, session, webPortal via HEAD :5173 800 ms).
WS: /video (JSON meta/status + binary [kind 2=key|3=delta][f64 pts][Annex B]), /control (JSON:
touch/scroll/key/text/back/home/recents/rotate/keyframe). Status msgs carry serial + model.
Client URL: src/stream/bridgeUrl.js (port 8787 -> same origin, else /bridge); LiveDevice/DeviceInput take `base`.

Reliability: on start removes stale `localabstract:scrcpy_*` forwards; on shutdown (SIGINT/SIGTERM) stops
session, removes forward, `pkill -f scid=<ours>` on device. Device loss/server death -> 'failed', then
'waiting-for-device' polling adb every 2 s, auto-restart. Canvas keeps the last frame while disconnected.
A new meta size (rotation) reconfigures the decoder and emits 'resize'.

Measured (emulator 1080x2424 -> 640x1440, Playwright Chromium, software decode):
- Peak decoded 28 fps while scrolling; ~23 fps average over continuous swipes; static screen ~0-5 fps.
- Input -> next displayed frame: ~55 ms average on moving screens (poc.html HUD).
- Verified: tap, drag/swipe, wheel scroll, keyboard text + Backspace, Back, Home, Recents all work.

Limitations: FLAG_SECURE screens render black (not bypassed, by design); multi-client not exercised; DeviceInput relies on getBoundingClientRect, so call setEnabled(false)
under rotate/3D CSS transforms; force-killing the bridge leaves an adb forward behind
(next start cleans it); text injection depends on the IME; the latency figure is only
meaningful when the touch changes the screen. Olive hidden screens were not checked for FLAG_SECURE.

## Multi-device (simultaneous sessions)
Bridge keeps a Map serial -> Session (own adb forward port + scid each), started lazily on the first
client for that serial. WS `/video?serial=X`, `/control?serial=X`; no serial => default device
(`/api/connect?serial=` choice, else env DEVICE, else first `device`). Unknown/detached serial => `status: no-device`.
`/api/devices` -> `[{serial, model, state, session}]` (session = idle|starting|running|failed|waiting-for-device|none).
`/api/status?serial=X`, `/api/connect?serial=X` (sets default, no longer stops other sessions); preflight adds `sessions`.
Client: `initLive(canvas,{serial})` returns `serial` + `setSerial(s)`; LiveDevice/DeviceInput take `serial`.
Keyboard only forwarded when that canvas is focused and the instance enabled.
Measured (2 emulators, Node WS clients, synthetic swipe): both stream at once, ~39 fps and ~12 fps (software emulator), bridge CPU low.
