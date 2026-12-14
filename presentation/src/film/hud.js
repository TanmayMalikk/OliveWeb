/** Presenter-only overlay (H). Hidden by default; audience never sees it. */
export function createHud(root, { devices }) {
  const el = document.createElement('div'); el.id = 'hud';
  el.innerHTML = `<div class="row"><span><b class="lbl"></b> <span class="dim note"></span></span><span class="state"></span><span class="devs"></span>
    <span class="dim" style="margin-left:auto">→/← checkpoint · Space pause · D device keys · Esc release · R restart · F fullscreen · H hide</span></div>
    <div class="scrub"><div class="bar"></div><div class="head"></div></div>`;
  root.appendChild(el);
  const $ = (s) => el.querySelector(s);
  let dir = null, on = false, built = false;
  const status = {};
  for (const [role, d] of Object.entries(devices)) { status[role] = d.live?.status; d.live?.on('status', (s) => (status[role] = s)); }
  const api = {
    bind(d) { dir = d; },
    toggle() { on = !on; el.classList.toggle('on', on); },
    hide() { on = false; el.classList.remove('on'); },
    update(d) {
      if (!on) return;
      const dur = d.tl.duration();
      if (!built) {
        built = true;
        const s = $('.scrub');
        for (const c of d.cps) { const i = document.createElement('i'); i.className = `cp${c.hold ? ' hold' : ''}`; i.style.left = `${(c.time / dur) * 100}%`; i.title = c.label; s.appendChild(i); }
        s.addEventListener('click', (e) => { const r = s.getBoundingClientRect(); d.seek(((e.clientX - r.left) / r.width) * dur); });
      }
      $('.head').style.left = `${(d.time / dur) * 100}%`;
      const cp = d.cps[d.index];
      $('.lbl').textContent = `${cp?.label ?? ''}  ${d.time.toFixed(1)}s`;
      $('.note').textContent = cp?.note ?? '';
      $('.state').textContent = d.paused ? 'paused' : d.moving ? 'playing' : d.hold ? `HOLD: ${d.hold.hold}${d.focused ? ' (keys → device)' : ''}` : 'stopped';
      $('.devs').innerHTML = Object.entries(status).map(([r, s]) => `<span><i class="dot ${s === 'streaming' ? 'ok' : s === 'connecting' || s === 'connected' ? 'warn' : ''}"></i>${r}: ${s}</span>`).join(' ');
    },
  };
  return api;
}
