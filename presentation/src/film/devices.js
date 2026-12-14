/** Persistent product objects. Built once, moved forever. CSS 3D: layered aluminium slices give real thickness at any angle. */
const W = 440, H = 963, T = 40;

export function createPhone({ id, live = false, src = '', mark = '', slices = 15, label = '' } = {}) {
  const el = document.createElement('div');
  el.className = 'obj phone'; el.id = id;
  // Rail: stacked rounded-rect slices whose border colour follows the anodised profile
  // (bright chamfer at both faces, specular line just inside, brushed olive body between).
  const prof = (u) => { // u 0..1 across thickness
    const e = Math.min(u, 1 - u);
    if (e < 0.001) return '#d4dfc8';          // front/back chamfer edge
    if (e < 0.09) return '#a9b99d';
    if (e < 0.15) return '#e3ecd9';            // specular line
    const m = 0.5 - Math.abs(u - 0.5);         // body falloff
    const k = Math.min(1, (e - 0.15) / 0.35);
    const mix = (a, b) => Math.round(a + (b - a) * k);
    return `rgb(${mix(150, 66)},${mix(166, 80)},${mix(138, 56)})`;
  };
  let s = '';
  for (let i = 0; i < slices; i++) {
    const u = i / (slices - 1);
    const z = -T / 2 + 0.5 + u * (T - 1);
    const end = i === 0 || i === slices - 1;
    s += `<i class="slice${end ? ' rim' : ''}" style="--c:${prof(u)};transform:translateZ(${z.toFixed(1)}px)"></i>`;
  }
  // buttons: small boxes protruding ~3px from the right rail (outer face + top/bottom + front/back faces)
  const btn = (top, h) => `<div class="btn" style="top:${top}px;height:${h}px">
    <i class="bf o" style="height:${h}px"></i><i class="bf t"></i><i class="bf b" style="top:${h - 7}px"></i>
    <i class="bf s1" style="height:${h}px"></i><i class="bf s2" style="height:${h}px"></i></div>`;
  const screen = live
    ? `<canvas width="1080" height="2424" tabindex="0" aria-label="Live Android device"></canvas>
       <div class="overlay"><div>Connecting to the device…</div><small class="sub"></small></div>`
    : (src ? `<img alt="" decoding="async" src="${src}">` : `<i class="glassoff"></i>`);
  el.innerHTML = `${s}
    ${btn(230, 96)}${btn(350, 150)}
    <div class="face back" style="transform:rotateY(180deg) translateZ(${T / 2}px)">
      <i class="env"></i>
      <div class="island"><i class="lens l1"></i><i class="lens l2"></i><i class="flash"></i></div>
      ${mark ? `<img class="mark" src="${mark}" alt="">` : ""}<i class="sheen"></i></div>
    <div class="face front" style="transform:translateZ(${T / 2}px)">
      <div class="screen">${screen}<i class="sleep"></i></div><i class="punch"></i><i class="sheen"></i></div>
    ${label ? `<div class="tag" style="transform:translateZ(${T / 2}px) translateX(-50%)">${label}</div>` : ''}`;
  const q = (sel) => el.querySelector(sel);
  return {
    el, id, kind: 'phone',
    canvas: q('canvas'), img: q('.screen img'), screen: q('.screen'), sleep: q('.sleep'), overlay: q('.overlay'),
    frontSheen: q('.front .sheen'), backSheen: q('.back .sheen'), tag: q('.tag'),
    setSrc(u) { if (this.img && u) this.img.src = u; },
  };
}

export function createWatch({ id = 'watch', src = '' } = {}) {
  const el = document.createElement('div');
  el.className = 'obj watch'; el.id = id;
  let sl = '';
  const N = 7, TW = 34;
  for (let i = 0; i < N; i++) {
    const u = i / (N - 1), e = Math.min(u, 1 - u);
    const c = e < 0.01 ? '#d4dfc8' : e < 0.2 ? '#aebda2' : '#566450';
    sl += `<i class="cs" style="--c:${c};transform:translateZ(${(-TW / 2 + u * TW).toFixed(1)}px)"></i>`;
  }
  el.innerHTML = `<div class="strap t"></div><div class="strap b"></div>
    <div class="case">${sl}<i class="crown"></i><i class="sbtn"></i>
      <div class="face" style="transform:translateZ(${TW / 2 + 0.5}px)">${src ? `<img src="${src}" alt="">` : ''}<i class="gl"></i></div></div>`;
  return { el, id, kind: 'watch', face: el.querySelector('.face') };
}

export function createLaptop({ id = 'laptop', src = '' } = {}) {
  const el = document.createElement('div');
  el.className = 'obj laptop'; el.id = id;
  let edge = '';
  for (let i = 1; i <= 4; i++) edge += `<i class="le" style="transform:translateZ(${-i * 2}px)"></i>`;
  el.innerHTML = `<div class="lid">${edge}<i class="lback"></i>
      <div class="display">${src ? `<img src="${src}" alt="">` : ''}</div></div>
    <div class="deck"><i class="base"></i><i class="hinge"></i></div>`;
  return { el, id, kind: 'laptop', lid: el.querySelector('.lid'), display: el.querySelector('.display') };
}
