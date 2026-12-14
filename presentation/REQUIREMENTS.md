# Requirements (functional / technical)
- Live Android app in the primary phone at all times (scrcpy bridge -> WebCodecs canvas). No HTML re-creations, no recordings passed off as live.
- Same DOM phone/canvas for the whole film; navigation never interrupts the stream.
- Hold points: phone front-facing, large, decorative motion paused, input enabled & accurate; input disabled while transforming.
- Multi-device: each mockup showing a different user = separate genuine session (per-serial bridge sessions). Fallbacks clearly labelled.
- Controls: Right/Left = next/prev checkpoint (animated, reversible), Space = pause/resume, D = toggle live interaction,
  F = fullscreen, Esc = release device focus / hide controls, R = restart, H = presenter overlay. Keys never leak into Android text and vice versa.
- Presenter overlay hidden by default (scrubber, device status, active device). Optional presenter window via BroadcastChannel.
- Survives device disconnect (keeps last frame, auto + manual reconnect).
- Stack: Vite, vanilla ES modules, GSAP, CSS 3D. Three.js only if clearly beneficial. Target 60fps at 1920x1080 (measure, don't claim).
- Runs without Claude/MCP. Local only, 127.0.0.1.
