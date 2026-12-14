import gsap from 'gsap';

/** One persistent stage: screen-space environment + a 3D world moved by a virtual camera. */
export function createWorld(root) {
  root.innerHTML = `
    <div id="stage">
      <div class="env" id="env-night"></div><div class="env" id="env-dusk"></div><div class="env" id="env-day"></div>
      <div id="keylight"></div>
      <div id="shadows"></div>
      <div id="camera"></div>
      <div id="vignette"></div><div id="grain"></div>
    </div>`;
  const stage = root.querySelector('#stage');
  const cameraEl = stage.querySelector('#camera');
  const fit = () => {
    const k = Math.min(innerWidth / 1920, innerHeight / 1080);
    // Fill the whole viewport at any aspect ratio: content is designed for 1920x1080 and stays fully visible (min scale);
    // the stage itself grows to the viewport so extra width/height shows more environment instead of letterbox bars.
    stage.style.width = `${innerWidth / k}px`; stage.style.height = `${innerHeight / k}px`;
    stage.style.transform = `scale(${k})`;
  };
  fit(); addEventListener('resize', fit);

  /** Camera: look-at target (x,y,z) orbit (ry,rx), roll, dolly (+ = closer). Applied as the inverse transform on the world. */
  const cam = { x: 0, y: 0, z: 0, rx: 0, ry: 0, roll: 0, dolly: 0 };
  let last = '';
  const applyCamera = () => {
    const t = `translateZ(${cam.dolly.toFixed(2)}px) rotateZ(${cam.roll.toFixed(3)}deg) rotateX(${cam.rx.toFixed(3)}deg) rotateY(${cam.ry.toFixed(3)}deg) translate3d(${(-cam.x).toFixed(2)}px, ${(-cam.y).toFixed(2)}px, ${(-cam.z).toFixed(2)}px)`;
    if (t !== last) { cameraEl.style.transform = t; last = t; }
  };
  applyCamera();

  const env = {
    night: stage.querySelector('#env-night'), dusk: stage.querySelector('#env-dusk'), day: stage.querySelector('#env-day'),
    key: stage.querySelector('#keylight'), vignette: stage.querySelector('#vignette'),
  };

  // Floor shadows: screen-space ellipses that follow each device's projected base. Cheap per-frame sync.
  const shadowLayer = stage.querySelector('#shadows');
  const casters = [];
  const addShadow = (el, { width = 520, floor = 560, strength = 1 } = {}) => {
    const s = document.createElement('div'); s.className = 'shadow'; s.style.width = `${width}px`; s.style.marginLeft = `${-width / 2}px`;
    shadowLayer.appendChild(s); casters.push({ el, s, floor, strength, width, last: '' });
    return s;
  };
  // Shadow follows the device's *projected* footprint (exact under any camera move): bbox bottom-centre in stage px.
  const syncShadows = () => {
    const sr = stage.getBoundingClientRect(), k = sr.width / stage.offsetWidth;
    for (const c of casters) {
      const hidden = c.el.style.visibility === 'hidden' || +gsap.getProperty(c.el, 'opacity') === 0;
      let op = 0, t = c.lastT || '';
      if (!hidden) {
        const r = c.el.getBoundingClientRect();
        const cx = (r.left + r.width / 2 - sr.left) / k, by = (r.bottom - sr.top) / k, wpx = r.width / k, hpx = r.height / k;
        const gap = hpx * 0.06;
        op = Math.max(0, Math.min(1, c.strength * +gsap.getProperty(c.el, 'opacity') * Math.min(1, hpx / 500)));
        t = `translate(${cx.toFixed(1)}px, ${(by + gap).toFixed(1)}px) scale(${(wpx * 1.25 / c.width).toFixed(3)}, ${(Math.max(.4, wpx / c.width)).toFixed(3)})`;
        c.lastT = t;
      }
      const key = t + op.toFixed(2);
      if (key !== c.last) { c.s.style.transform = t; c.s.style.opacity = op.toFixed(2); c.last = key; }
    }
  };

  return { stage, cameraEl, cam, applyCamera, env, addShadow, syncShadows, fit };
}

/** Place a world object: centred on (x,y,z). */
export function place(el, vars) { gsap.set(el, { x: 0, y: 0, z: 0, transformPerspective: 0, force3D: true, ...vars }); }
