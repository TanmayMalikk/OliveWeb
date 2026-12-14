/*
  Real-time Three.js episodic WebGL stage for the Olive Branch guided tour.
  Manages WebGLRenderer, smooth camera drift, crossfade transitions, duo framing, and story cues.
*/
import * as THREE from 'three';
import { createOliveShield } from './chars3d.js';
import { createEpisodeScene } from './sets3d.js';

let host = null;
let renderer = null;
let scene = null;
let camera = null;
let ambLight = null;
let hemiLight = null;
let keyLight = null;
let shield = null;
let curEpisode = null;
let curKey = null;
let active = false;
let reduced = false;
let rafId = 0;
let lastMs = 0;
let elapsed = 0;
let fade = 1.0;
const curLook = new THREE.Vector3(0, 1.3, 0);
const targetBg = new THREE.Color(0x141b12);
const targetFog = new THREE.Color(0x141b12);
const targetKeyCol = new THREE.Color(0xffe7c2);
let targetAmb = 0.7;
let targetKeyInt = 1.6;
let targetFogNear = 9;
let targetFogFar = 25;

export function initStage3D(container) {
  if (host) return !!renderer;
  try {
    host = document.createElement('div');
    host.id = 'scene-3d';
    host.setAttribute('aria-hidden', 'true');

    renderer = new THREE.WebGLRenderer({ antialias: true, powerPreference: 'high-performance', alpha: false });
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.75));
    renderer.shadowMap.enabled = true;
    renderer.shadowMap.type = THREE.PCFSoftShadowMap;
    renderer.toneMapping = THREE.ACESFilmicToneMapping;
    renderer.toneMappingExposure = 1.04;
    renderer.outputColorSpace = THREE.SRGBColorSpace;
    renderer.domElement.className = 's3d-canvas';

    host.appendChild(renderer.domElement);
    container.insertBefore(host, container.firstChild);

    scene = new THREE.Scene();
    scene.background = new THREE.Color(0x141b12);
    scene.fog = new THREE.Fog(0x141b12, 9, 25);

    camera = new THREE.PerspectiveCamera(42, Math.max(1, window.innerWidth) / Math.max(1, window.innerHeight), 0.1, 60);
    camera.position.set(0, 1.65, 8.6);

    ambLight = new THREE.AmbientLight(0xffffff, 0.7);
    hemiLight = new THREE.HemisphereLight(0xdfe8df, 0x262118, 0.55);
    keyLight = new THREE.DirectionalLight(0xffe7c2, 1.6);
    keyLight.position.set(4, 6.5, 4);
    keyLight.castShadow = true;
    keyLight.shadow.mapSize.set(1024, 1024);
    keyLight.shadow.camera.near = 0.5;
    keyLight.shadow.camera.far = 22;
    keyLight.shadow.camera.left = -7;
    keyLight.shadow.camera.right = 7;
    keyLight.shadow.camera.top = 5;
    keyLight.shadow.camera.bottom = -2;
    keyLight.shadow.bias = -0.0005;
    scene.add(ambLight, hemiLight, keyLight);

    shield = createOliveShield();
    scene.add(shield.group);

    resizeStage();
    window.addEventListener('resize', resizeStage);
    return true;
  } catch (err) {
    console.warn('[tour] WebGL unavailable, using video/SVG fallback:', err?.message || err);
    if (host?.parentNode) host.parentNode.removeChild(host);
    host = null;
    renderer = null;
    return false;
  }
}

function resizeStage() {
  if (!renderer || !camera || !host) return;
  const w = Math.max(1, host.clientWidth || window.innerWidth);
  const h = Math.max(1, host.clientHeight || window.innerHeight);
  camera.aspect = w / h;
  camera.updateProjectionMatrix();
  renderer.setSize(w, h, false);
}

export function setStageScene(key) {
  if (!renderer || !scene) return;
  if (key === curKey && curEpisode) return;
  const hadPrev = !!curEpisode;
  curKey = key;
  if (curEpisode) {
    scene.remove(curEpisode.group);
    curEpisode.dispose();
  }
  elapsed = 0;
  fade = 0.0;
  curEpisode = createEpisodeScene(key, shield);
  scene.add(curEpisode.group);

  const m = curEpisode.mood;
  targetBg.setHex(m.bg);
  targetFog.setHex(m.fog);
  targetFogNear = m.fogNear;
  targetFogFar = m.fogFar;
  targetAmb = m.amb;
  targetKeyCol.setHex(m.keyCol);
  targetKeyInt = m.keyInt;
  keyLight.position.set(...m.keyPos);

  if (!hadPrev) {
    scene.background.copy(targetBg);
    scene.fog.color.copy(targetFog);
    scene.fog.near = targetFogNear;
    scene.fog.far = targetFogFar;
    ambLight.intensity = targetAmb;
    keyLight.color.copy(targetKeyCol);
    keyLight.intensity = targetKeyInt;
    const c = curEpisode.cam;
    curLook.set(c.lookX, c.lookY, c.lookZ);
    camera.position.set(c.x, c.y, c.z);
    camera.lookAt(curLook);
  }

  if (active) renderFrame(0.016);
}

export function triggerStageCue(name) {
  if (!curEpisode) return;
  const c = curEpisode.cues;
  if (name === 'doc_scan') c.tScan = elapsed;
  else if (name === 'lamp_pull') c.darkLamp = !c.darkLamp;
  else if (name === 'maya_joined') c.mayaIn = true;
  else if (name === 'call_start') c.onCall = true;
  else if (name === 'call_end') c.onCall = false;
  else if (name === 'emergency_hold') { c.tHold = elapsed; shield?.triggerBeacon(); }
  else if (name === 'alert_arrived') c.tAlert = elapsed;
  else if (name === 'alert_resolved') c.resolved = true;
}

export function setStageActive(on, isReduced = false) {
  active = !!on && !!renderer;
  reduced = !!isReduced;
  if (host) host.classList.toggle('active', active);
  if (rafId) { cancelAnimationFrame(rafId); rafId = 0; }
  if (!active) return;
  resizeStage();
  lastMs = performance.now();
  if (reduced) {
    renderFrame(0.016);
  } else {
    rafId = requestAnimationFrame(tick);
  }
}

function renderFrame(dt) {
  if (!renderer || !scene || !camera || !curEpisode) return;
  elapsed += dt;
  fade = Math.min(1.0, fade + dt * 2.0);
  const s = fade * fade * (3 - 2 * fade);
  renderer.toneMappingExposure = 0.60 + 0.45 * s;

  const duo = document.body.classList.contains('duo');
  curEpisode.update(elapsed, dt, duo);
  shield.update(elapsed, dt);

  const mk = Math.min(1, dt * 3.2);
  scene.background.lerp(targetBg, mk);
  scene.fog.color.lerp(targetFog, mk);
  keyLight.color.lerp(targetKeyCol, mk);
  ambLight.intensity = THREE.MathUtils.lerp(ambLight.intensity, targetAmb, mk);
  keyLight.intensity = THREE.MathUtils.lerp(keyLight.intensity, targetKeyInt, mk);
  scene.fog.near = THREE.MathUtils.lerp(scene.fog.near, targetFogNear, mk);
  scene.fog.far = THREE.MathUtils.lerp(scene.fog.far, targetFogFar, mk);

  const c = curEpisode.cam;
  const stepback = document.body.classList.contains('stepback');
  const k = Math.min(1, dt * 4.5);
  camera.position.x = THREE.MathUtils.lerp(camera.position.x, c.x, k);
  camera.position.y = THREE.MathUtils.lerp(camera.position.y, c.y + (stepback ? 0.12 : 0), k);
  camera.position.z = THREE.MathUtils.lerp(camera.position.z, c.z + (stepback ? 0.65 : 0), k);
  curLook.set(
    THREE.MathUtils.lerp(curLook.x, c.lookX, k),
    THREE.MathUtils.lerp(curLook.y, c.lookY, k),
    THREE.MathUtils.lerp(curLook.z, c.lookZ, k)
  );
  camera.lookAt(curLook);

  renderer.render(scene, camera);
}

function tick(now) {
  if (!active) { rafId = 0; return; }
  const dt = Math.min(0.05, Math.max(0.001, (now - lastMs) / 1000));
  lastMs = now;
  renderFrame(dt);
  rafId = requestAnimationFrame(tick);
}
