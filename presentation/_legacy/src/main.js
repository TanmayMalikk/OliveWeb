import './styles/base.css'; import './styles/stage.css'; import './styles/ui.css';
import { scenes } from './content/scenes.js';
import { modules } from './scenes/index.js';
import { DeviceStage } from './stage/DeviceStage.js';
import { initLive } from './stage/live.js';
import { setTheme } from './stage/theme.js';
import { SceneManager } from './nav/SceneManager.js';
import { Demo } from './nav/demo.js';
import { Autoplay } from './nav/autoplay.js';
import { Controls } from './nav/controls.js';
import { initKeys } from './nav/keys.js';
import { audienceSync } from './nav/sync.js';

const canvas = document.getElementById('canvas');
const fit = () => { const k = Math.min(innerWidth / 1920, innerHeight / 1080); canvas.style.transform = `translate(${(innerWidth - 1920 * k) / 2}px, ${(innerHeight - 1080 * k) / 2}px) scale(${k})`; };
fit(); addEventListener('resize', fit);

setTheme('day', { immediate: true });
const stage = new DeviceStage(document.getElementById('device-layer'));
const live = initLive(stage.canvas);
live.on('status', (s) => window.dispatchEvent(new CustomEvent('live:status', { detail: s })));
window.addEventListener('stage:interactive', (e) => live.setInputEnabled(e.detail));
window.dispatchEvent(new CustomEvent('live:status', { detail: live.status }));

const manager = new SceneManager({ scenes, modules, root: document.getElementById('scenes'), stage, theme: setTheme });
const demo = new Demo({ manager, stage, live });
const autoplay = new Autoplay({ manager, demo });
const controls = new Controls({ manager, demo, autoplay, live, ui: document.getElementById('ui') });
initKeys({ manager, demo, autoplay, controls });
audienceSync({ manager, demo, autoplay, live });
manager.init();
Object.assign(window, { olive: { manager, stage, demo, live, autoplay } });