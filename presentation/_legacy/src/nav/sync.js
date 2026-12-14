import { on } from './bus.js';

/** Audience side of the presenter channel: publishes state, executes presenter commands. */
export function audienceSync({ manager, demo, autoplay, live }) {
  const ch = new BroadcastChannel('olive-presentation');
  const state = () => ({ type: 'state', index: manager.index, demo: demo.active, autoplay: autoplay.on, device: live.status });
  const pub = () => ch.postMessage(state());
  on('scene', ({ remote }) => pub()); on('demo', pub); on('autoplay', pub);
  window.addEventListener('live:status', pub);
  ch.onmessage = ({ data: m }) => {
    if (m.type === 'hello') return pub();
    if (m.type !== 'cmd') return;
    if (m.cmd === 'go') manager.go(m.index, { remote: true });
    else if (m.cmd === 'next') manager.next(); else if (m.cmd === 'prev') manager.prev();
    else if (m.cmd === 'demo') demo.toggle(); else if (m.cmd === 'autoplay') autoplay.toggle();
    else if (m.cmd === 'reconnect') live.reconnect();
  };
  pub();
}