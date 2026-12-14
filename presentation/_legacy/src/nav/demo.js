import { emit } from './bus.js';
import { focusState } from './focus.js';

const DEMO_POSE = { x: 960, y: 540, scale: 1.08, rotateY: 0, rotateZ: 0, opacity: 1, interactive: true };

export class Demo {
  constructor({ manager, stage, live }) { this.m = manager; this.stage = stage; this.live = live; this.active = false; manager.demo = this; }
  toggle() { this.active ? this.exit() : this.enter(); }
  enter() {
    if (this.active || !this.m.scene.demoAllowed) return;
    this.active = true; document.body.classList.add('demo');
    this.m.tl?.progress(1);
    this.stage.hideExtras({ duration: 0.5 });
    this.stage.goTo(DEMO_POSE, { duration: 1.0 });
    this._focus(true);
    emit('demo', { active: true });
  }
  /** restore:false when a scene change is about to apply its own pose. */
  exit({ restore = true } = {}) {
    if (!this.active) return;
    this.active = false; document.body.classList.remove('demo');
    this._focus(false);
    if (restore) this.stage.applyScene(this.m.scene, { duration: 1.0 });
    emit('demo', { active: false });
  }
  _focus(v) { focusState.deviceFocused = v; this.stage.setFocused(v); if (v) this.live.focus(); else { this.live.setInputEnabled(false); this.stage.canvas.blur(); } }
}