import gsap from 'gsap';
import { on } from './bus.js';

export class Controls {
  constructor({ manager, demo, autoplay, live, ui }) {
    this.m = manager; this.demo = demo; this.ap = autoplay; this.live = live; this.overviewOpen = false;
    const N = manager.data.length;
    ui.insertAdjacentHTML('beforeend', `
      <div id="controls" class="is-hidden">
        <button data-a="prev" title="Previous (Left)">Prev</button><span class="count">1 / ${N}</span><button data-a="next" title="Next (Right)">Next</button>
        <div class="bar"><i></i></div>
        <button data-a="overview" title="Overview (O)">Overview</button><button data-a="fs" title="Fullscreen (F)">Fullscreen</button>
        <button data-a="ap" title="Autoplay (P)">Autoplay</button><button data-a="demo" title="Demo mode (D)">Demo</button>
        <span class="dot connecting" title="Device status"></span><button data-a="re" title="Reconnect device">Reconnect</button>
      </div>
      <div id="overview"><ol>${manager.data.map((s, i) => `<li><button data-go="${i}"><span class="n">${String(i + 1).padStart(2, '0')}</span><span class="t">${s.title}</span></button></li>`).join('')}</ol></div>`);
    this.el = ui.querySelector('#controls'); this.ov = ui.querySelector('#overview');
    this.count = this.el.querySelector('.count'); this.bar = this.el.querySelector('.bar i'); this.dot = this.el.querySelector('.dot');
    this.el.addEventListener('click', (e) => {
      const a = e.target.closest('button')?.dataset.a; if (!a) return;
      if (a === 'prev') manager.prev(); else if (a === 'next') manager.next();
      else if (a === 'overview') this.toggleOverview();
      else if (a === 'fs') (document.fullscreenElement ? document.exitFullscreen() : document.documentElement.requestFullscreen?.());
      else if (a === 'ap') autoplay.toggle(); else if (a === 'demo') demo.toggle(); else if (a === 're') live.reconnect();
      e.target.blur?.();
    });
    this.ov.addEventListener('click', (e) => { const g = e.target.closest('[data-go]'); if (g) { manager.go(+g.dataset.go); this.closeOverview(); } else if (e.target === this.ov) this.closeOverview(); });
    on('scene', ({ index }) => { this.count.textContent = `${index + 1} / ${N}`; gsap.to(this.bar, { scaleX: (index + 1) / N, duration: 0.6, ease: 'power2.out' });
      this.ov.querySelectorAll('button').forEach((b, i) => b.classList.toggle('cur', i === index)); autoplay._arm(); });
    on('demo', ({ active }) => this.el.querySelector('[data-a=demo]').classList.toggle('on', active));
    on('autoplay', ({ on: v }) => this.el.querySelector('[data-a=ap]').classList.toggle('on', v));
    window.addEventListener('live:status', (e) => { this.dot.className = 'dot ' + e.detail; this.dot.title = 'Device: ' + e.detail; });
    let idle; const wake = () => { this.el.classList.remove('is-hidden'); clearTimeout(idle); idle = setTimeout(() => this.el.classList.add('is-hidden'), 2500); };
    window.addEventListener('mousemove', wake); window.addEventListener('pointerdown', wake); wake();
  }
  toggleOverview() { this.overviewOpen ? this.closeOverview() : this.openOverview(); }
  openOverview() { this.overviewOpen = true; this.ov.classList.add('is-open'); }
  closeOverview() { this.overviewOpen = false; this.ov.classList.remove('is-open'); }
}