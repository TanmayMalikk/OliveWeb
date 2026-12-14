import gsap from 'gsap';

/**
 * Drives the master timeline between checkpoints. Right/Left tween the playhead (never cut),
 * holds enable input on exactly one live device once it has settled.
 */
export class Director {
  constructor({ tl, checkpoints, devices, hud }) {
    this.tl = tl; this.cps = checkpoints.sort((a, b) => a.time - b.time);
    this.devices = devices; // { user: {live, phone}, ... }
    this.hud = hud;
    this.drive = null; this.target = 0; this.paused = false;
    this.hold = null; this.focused = null;
    this.ch = new BroadcastChannel('olive-film');
    this.ch.onmessage = ({ data: m }) => this._remote(m);
    gsap.ticker.add(() => this._tick());
  }
  get time() { return this.tl.time(); }
  get index() { // last checkpoint at/behind the playhead
    let i = 0; for (let k = 0; k < this.cps.length; k++) if (this.cps[k].time <= this.time + 0.02) i = k; return i;
  }
  get moving() { return !!this.drive && this.drive.isActive(); }

  next() {
    const from = this.moving ? this.target : this.time;
    const cp = this.cps.find((c) => c.time > from + 0.02);
    if (cp) this.goto(cp, 1);
  }
  prev() {
    // while moving forward, Left means "go back from here", not from the pending target
    const from = this.moving && this.target < this.time ? this.target : this.time;
    const cp = [...this.cps].reverse().find((c) => c.time < from - 0.02);
    if (cp) this.goto(cp, 1);
  }
  /** Tween the playhead linearly so authored easing is preserved. Reverse runs a little faster. */
  goto(cp, speed = 1, { instant = false } = {}) {
    this._setHold(null);
    this.drive?.kill();
    this.paused = false;
    this.target = cp.time;
    const dist = cp.time - this.time;
    if (instant || Math.abs(dist) < 0.01) { this.tl.seek(cp.time); this._arrive(cp); return; }
    const rate = dist < 0 ? 1.7 : 1;
    // pressing again while already moving forward means "hurry": catch up faster
    const hurry = this._lastPress && performance.now() - this._lastPress < 1500 ? 1.8 : 1;
    this._lastPress = performance.now();
    this.drive = this.tl.tweenTo(cp.time, { duration: Math.abs(dist) / (rate * speed * hurry), ease: 'none', onComplete: () => this._arrive(cp) });
    this._pub();
  }
  togglePause() {
    if (!this.drive || !this.drive.isActive() && !this.paused) return;
    this.paused = !this.paused; this.paused ? this.drive.pause() : this.drive.resume(); this._pub();
  }
  restart() { this.drive?.kill(); this._setHold(null); this.tl.seek(0); this.target = 0; this.next(); }
  seek(t) { this.drive?.kill(); this._setHold(null); this.tl.seek(t); this.target = t; const cp = this.cps.find((c) => Math.abs(c.time - t) < 0.02); if (cp) this._arrive(cp); this._pub(); }

  _arrive(cp) { this._setHold(cp.hold ? cp : null); this._pub(); }
  _setHold(cp) {
    const prev = this.hold;
    this.hold = cp;
    for (const [role, d] of Object.entries(this.devices)) {
      const on = !!cp && cp.hold === role;
      d.live?.setInputEnabled(on);
      d.phone?.el.classList.toggle('is-hold', on);
    }
    if (!cp) this.release();
    if (prev !== cp) window.dispatchEvent(new CustomEvent('film:hold', { detail: cp }));
  }
  /** D: give the hold device keyboard focus (all keys except Esc go to Android). */
  focusDevice() {
    if (!this.hold) return false;
    const d = this.devices[this.hold.hold]; if (!d?.phone?.canvas) return false;
    d.phone.canvas.focus({ preventScroll: true }); this.focused = d; this._pub(); return true;
  }
  release() {
    const a = document.activeElement;
    const owned = Object.values(this.devices).some((d) => d.phone?.canvas === a);
    if (owned) a.blur(); // covers click-focus as well as D-focus
    if (this.focused || owned) { this.focused = null; this._pub(); }
  }
  get deviceHasKeys() {
    const a = document.activeElement;
    return !!this.hold && Object.values(this.devices).some((d) => d.phone?.canvas === a);
  }
  _tick() { this.hud?.update(this); }
  _pub() {
    const cp = this.cps[this.index];
    this.ch.postMessage({ type: 'state', time: this.time, duration: this.tl.duration(), index: this.index, label: cp?.label, note: cp?.note,
      hold: this.hold?.hold ?? null, moving: this.moving, paused: this.paused, focused: !!this.focused,
      cps: this.cps.map(({ label, time, hold, note }) => ({ label, time, hold, note })) });
  }
  _remote(m) {
    if (m.type === 'hello') return this._pub();
    if (m.type !== 'cmd') return;
    ({ next: () => this.next(), prev: () => this.prev(), pause: () => this.togglePause(), restart: () => this.restart(),
       seek: () => this.seek(m.time), goto: () => this.goto(this.cps.find((c) => c.label === m.label) ?? this.cps[0]),
       focus: () => this.focusDevice(), release: () => this.release() })[m.cmd]?.();
  }
}
