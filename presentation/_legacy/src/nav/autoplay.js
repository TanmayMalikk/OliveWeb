import { emit } from './bus.js';

export class Autoplay {
  constructor({ manager, demo }) { this.m = manager; this.demo = demo; this.on = false; this.timer = null; }
  toggle() { this.on ? this.stop() : this.start(); }
  start() { if (this.on) return; this.on = true; emit('autoplay', { on: true }); this._arm(); }
  stop() { if (!this.on) return; this.on = false; clearTimeout(this.timer); emit('autoplay', { on: false }); }
  /** Call on scene changes. */
  _arm() {
    clearTimeout(this.timer); if (!this.on) return;
    const d = this.m.scene.duration;
    if (!d || this.m.index >= this.m.data.length - 1) { this.stop(); return; }
    this.timer = setTimeout(() => { if (this.demo.active) this.demo.exit(); this.m.next(); }, d * 1000);
  }
}