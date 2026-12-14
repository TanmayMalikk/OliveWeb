import { defaultBridgeBase } from '../stream/bridgeUrl.js';
// Maps pointer/wheel/keyboard events on a canvas to bridge /control messages.
const KEYS = { Enter: 66, Backspace: 67, Delete: 112, Tab: 61, ArrowUp: 19, ArrowDown: 20, ArrowLeft: 21, ArrowRight: 22, Home: 122, End: 123, PageUp: 92, PageDown: 93 };
export class DeviceInput {
  constructor(canvas, { base, bridge, serial = null, escapeIsBack = true } = {}) {
    this.canvas = canvas; this.serial = serial; this.base = (base || bridge || defaultBridgeBase()).replace(/\/$/, ''); this.enabled = true; this.keyboardEnabled = true; this.slots = new Map(); this.escapeIsBack = escapeIsBack;
    this.ws = null; this.down = new Set(); this.queue = []; this.lastMove = new Map();
    canvas.tabIndex = canvas.tabIndex >= 0 ? canvas.tabIndex : 0; canvas.style.touchAction = 'none'; canvas.style.outline = 'none';
    this._h = {
      pointerdown: (e) => this._pdown(e), pointermove: (e) => this._pmove(e), pointerup: (e) => this._pup(e, 'up'), pointercancel: (e) => this._pup(e, 'up'),
      wheel: (e) => this._wheel(e), keydown: (e) => this._key(e, 'down'), keyup: (e) => this._key(e, 'up'),
      contextmenu: (e) => e.preventDefault(),
    };
    for (const [k, f] of Object.entries(this._h)) canvas.addEventListener(k, f, { passive: false });
    this._open();
  }
  _open() {
    const ws = this.ws = new WebSocket(this.base + '/control' + (this.serial ? '?serial=' + encodeURIComponent(this.serial) : ''));
    ws.onopen = () => { for (const m of this.queue.splice(0)) ws.send(m); };
    ws.addEventListener('open', () => { this._retry = 0; });
    ws.onclose = () => { if (!this.destroyed) { this._retry = Math.min((this._retry || 0) + 1, 5); setTimeout(() => this._open(), 600 * this._retry); } };
    ws.onerror = () => {};
  }
  send(obj) { const s = JSON.stringify(obj); if (this.ws?.readyState === 1) this.ws.send(s); else if (this.queue.length < 50) this.queue.push(s); }
  setEnabled(v) { this.enabled = !!v; if (!v) this.releaseAll(); }
  // Browser pointerIds (arbitrary) -> small unique scrcpy pointer slots, so multi-touch never collides.
  _slot(pid) { if (!this.slots.has(pid)) { const used = new Set(this.slots.values()); let i = 0; while (used.has(i)) i++; this.slots.set(pid, i); } return this.slots.get(pid); }
  releaseAll() { for (const pid of this.down) this.send({ t: 'touch', action: 'up', pointerId: this._slot(pid), x: 0, y: 0 }); this.down.clear(); this.slots.clear(); }
  destroy() { this.destroyed = true; for (const [k, f] of Object.entries(this._h)) this.canvas.removeEventListener(k, f); this.ws?.close(); }
  // Normalised coords from the on-screen rect (valid under CSS scale/translate; not for rotate/3D).
  _norm(e) {
    const r = this.canvas.getBoundingClientRect();
    return { x: Math.min(1, Math.max(0, (e.clientX - r.left) / r.width)), y: Math.min(1, Math.max(0, (e.clientY - r.top) / r.height)) };
  }
  _pdown(e) {
    if (!this.enabled || (e.pointerType === 'mouse' && e.button !== 0)) return;
    e.preventDefault(); this.canvas.focus({ preventScroll: true }); this.canvas.setPointerCapture(e.pointerId);
    const id = this._slot(e.pointerId); this.down.add(e.pointerId); const { x, y } = this._norm(e);
    this.send({ t: 'touch', action: 'down', pointerId: id, x, y });
  }
  _pmove(e) {
    if (!this.enabled || !this.down.has(e.pointerId)) return;
    e.preventDefault(); const evs = e.getCoalescedEvents?.() || [e];
    for (const ev of evs.length ? evs : [e]) { const { x, y } = this._norm(ev); this.send({ t: 'touch', action: 'move', pointerId: this._slot(e.pointerId), x, y }); }
  }
  _pup(e) {
    if (!this.down.has(e.pointerId)) return; e.preventDefault(); this.down.delete(e.pointerId);
    const { x, y } = this._norm(e); this.send({ t: 'touch', action: 'up', pointerId: this._slot(e.pointerId), x, y }); this.slots.delete(e.pointerId);
  }
  _wheel(e) {
    if (!this.enabled) return; e.preventDefault(); const { x, y } = this._norm(e);
    const k = e.deltaMode === 0 ? 1 / 40 : 1; // pixels -> scroll "notches"
    this.send({ t: 'scroll', x, y, dx: -e.deltaX * k, dy: -e.deltaY * k });
  }
  _key(e, action) {
    if (!this.enabled || !this.keyboardEnabled || document.activeElement !== this.canvas || e.ctrlKey || e.metaKey || e.altKey) return;
    if (e.key === 'Escape' && this.escapeIsBack) { e.preventDefault(); if (action === 'down') this.send({ t: 'back' }); return; }
    if (KEYS[e.key] !== undefined) { e.preventDefault(); this.send({ t: 'key', keycode: KEYS[e.key], action }); return; }
    if (e.key.length === 1) { e.preventDefault(); if (action === 'down') this.send({ t: 'text', text: e.key }); }
  }
  back() { this.send({ t: 'back' }); } home() { this.send({ t: 'home' }); } recents() { this.send({ t: 'recents' }); } rotate() { this.send({ t: 'rotate' }); }
}
