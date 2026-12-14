import './styles/base.css'; import './styles/ui.css';
import { scenes } from './content/scenes.js';

const ch = new BroadcastChannel('olive-presentation');
const root = document.getElementById('p-root');
let st = { index: 0, demo: false, autoplay: false, device: 'unknown' };
let t0 = null, acc = 0;

root.innerHTML = `
  <div class="top"><span class="meta" id="pos"></span><span class="timer" id="timer">00:00</span>
    <button id="tstart">Start timer</button><button id="treset">Reset</button><span style="flex:1"></span>
    <button id="prev">Prev</button><button id="next">Next</button><button id="demo">Demo mode</button><button id="auto">Autoplay</button><button id="re">Reconnect device</button></div>
  <div class="meta" id="dev"></div>
  <div class="now"><div class="meta">Now</div><h1 id="title"></h1><p class="notes" id="notes"></p></div>
  <div class="next" id="nextup"></div>
  <div class="jump" id="jump">${scenes.map((s, i) => `<button data-i="${i}">${i + 1}. ${s.title}</button>`).join('')}</div>`;
const $ = (id) => document.getElementById(id);
const send = (m) => ch.postMessage({ type: 'cmd', ...m });

function render() {
  const s = scenes[st.index] || scenes[0], n = scenes[st.index + 1];
  $('pos').textContent = `Scene ${st.index + 1} / ${scenes.length}`;
  $('title').textContent = s.title; $('notes').textContent = s.notes;
  $('nextup').textContent = n ? `Next: ${n.title}` : 'Last scene';
  $('demo').classList.toggle('on', st.demo); $('auto').classList.toggle('on', st.autoplay);
  $('dev').textContent = `Device: ${st.device}   Demo: ${st.demo ? 'on' : 'off'}   Autoplay: ${st.autoplay ? 'on' : 'off'}${s.demoAllowed ? '' : '   (demo not offered in this scene)'}`;
  root.querySelectorAll('#jump button').forEach((b, i) => b.classList.toggle('on', i === st.index));
}
ch.onmessage = ({ data }) => { if (data.type === 'state') { st = data; render(); } };
$('prev').onclick = () => send({ cmd: 'prev' }); $('next').onclick = () => send({ cmd: 'next' });
$('demo').onclick = () => send({ cmd: 'demo' }); $('auto').onclick = () => send({ cmd: 'autoplay' }); $('re').onclick = () => send({ cmd: 'reconnect' });
$('jump').onclick = (e) => { const i = e.target.dataset.i; if (i !== undefined) send({ cmd: 'go', index: +i }); };
addEventListener('keydown', (e) => { if (e.key === 'ArrowRight' || e.key === ' ') { send({ cmd: 'next' }); e.preventDefault(); } else if (e.key === 'ArrowLeft') send({ cmd: 'prev' }); else if (e.key.toLowerCase() === 'd') send({ cmd: 'demo' }); });

const fmt = (ms) => { const s = Math.floor(ms / 1000); return `${String(Math.floor(s / 60)).padStart(2, '0')}:${String(s % 60).padStart(2, '0')}`; };
setInterval(() => { $('timer').textContent = fmt(acc + (t0 ? Date.now() - t0 : 0)); }, 250);
$('tstart').onclick = () => { if (t0) { acc += Date.now() - t0; t0 = null; $('tstart').textContent = 'Resume timer'; } else { t0 = Date.now(); $('tstart').textContent = 'Pause timer'; } };
$('treset').onclick = () => { t0 = null; acc = 0; $('tstart').textContent = 'Start timer'; };

render(); ch.postMessage({ type: 'hello' });
