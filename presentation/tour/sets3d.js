/*
  Ten continuous, multi-act 3D episodic diorama sets for "Four days with Noor".
  Characters are staged in the left and right thirds so the foreground phone sits cleanly over an open center.
  Strictly non-graphic: tension is conveyed through spacing, posture, doorway silhouettes, and lighting.
*/
import * as THREE from 'three';
import { createCharacter, poseCharacter } from './chars3d.js';

function mat(color, roughness = 0.82, metalness = 0.04, extra = {}) {
  return new THREE.MeshStandardMaterial({ color, roughness, metalness, ...extra });
}
function box(w, h, d, m, x = 0, y = 0, z = 0) {
  const mesh = new THREE.Mesh(new THREE.BoxGeometry(w, h, d), m);
  mesh.position.set(x, y, z);
  mesh.castShadow = true;
  mesh.receiveShadow = true;
  return mesh;
}
function cyl(rt, rb, h, m, x = 0, y = 0, z = 0, seg = 14) {
  const mesh = new THREE.Mesh(new THREE.CylinderGeometry(rt, rb, h, seg), m);
  mesh.position.set(x, y, z);
  mesh.castShadow = true;
  mesh.receiveShadow = true;
  return mesh;
}
function buildRoom(g, { wallColor, floorColor, backZ = -3.4, sideW = 14 }) {
  const floor = new THREE.Mesh(new THREE.PlaneGeometry(sideW + 6, 12), mat(floorColor, 0.72, 0.05));
  floor.rotation.x = -Math.PI / 2;
  floor.receiveShadow = true;
  g.add(floor);

  const wallMat = mat(wallColor, 0.9, 0.02);
  const back = new THREE.Mesh(new THREE.PlaneGeometry(sideW + 6, 7.5), wallMat);
  back.position.set(0, 3.7, backZ);
  back.receiveShadow = true;
  g.add(back);

  // Baseboard trim
  g.add(box(sideW + 6, 0.16, 0.08, mat(0x2d241c, 0.8), 0, 0.08, backZ + 0.04));
  return g;
}
function buildSofa(color = 0x5d4c3e, w = 2.15) {
  const g = new THREE.Group();
  const sm = mat(color, 0.92, 0.02);
  const smDk = mat(color, 0.95, 0.02);
  smDk.color.multiplyScalar(0.84);
  g.add(box(w, 0.34, 0.92, sm, 0, 0.25, 0));
  g.add(box(w, 0.62, 0.24, smDk, 0, 0.66, -0.34));
  g.add(box(0.22, 0.56, 0.92, smDk, -w / 2 + 0.11, 0.42, 0));
  g.add(box(0.22, 0.56, 0.92, smDk, w / 2 - 0.11, 0.42, 0));
  return g;
}
function buildChair(wood = 0x5c432b, pad = 0x7b6a58) {
  const g = new THREE.Group();
  const wm = mat(wood, 0.72);
  g.add(box(0.56, 0.08, 0.54, mat(pad, 0.9), 0, 0.48, 0));
  g.add(box(0.56, 0.52, 0.07, wm, 0, 0.78, -0.24));
  for (const lx of [-0.23, 0.23]) for (const lz of [-0.22, 0.22]) g.add(box(0.06, 0.48, 0.06, wm, lx, 0.24, lz));
  return g;
}
function buildLamp(shadeCol = 0xffe2a3, h = 1.65) {
  const g = new THREE.Group();
  g.add(cyl(0.18, 0.22, 0.05, mat(0x3a3228, 0.5, 0.4), 0, 0.025, 0));
  g.add(cyl(0.025, 0.03, h - 0.3, mat(0x7c6544, 0.45, 0.5), 0, h / 2 - 0.1, 0));
  const shade = new THREE.Mesh(
    new THREE.CylinderGeometry(0.16, 0.28, 0.32, 18, 1, true),
    new THREE.MeshStandardMaterial({ color: shadeCol, emissive: 0xffc66e, emissiveIntensity: 0.75, side: THREE.DoubleSide, roughness: 0.6 })
  );
  shade.position.y = h - 0.12;
  g.add(shade);
  const pl = new THREE.PointLight(0xffcb80, 3.2, 6.5, 1.5);
  pl.position.set(0, h - 0.22, 0.1);
  g.add(pl);
  return { group: g, light: pl, shade };
}
function buildDoorway(wallCol = 0x2a2420, glowCol = 0xffd58f) {
  const g = new THREE.Group();
  g.add(box(0.12, 2.55, 0.24, mat(wallCol, 0.8), -0.66, 1.275, 0));
  g.add(box(0.12, 2.55, 0.24, mat(wallCol, 0.8), 0.66, 1.275, 0));
  g.add(box(1.44, 0.14, 0.24, mat(wallCol, 0.8), 0, 2.6, 0));
  const back = new THREE.Mesh(
    new THREE.PlaneGeometry(1.22, 2.52),
    new THREE.MeshBasicMaterial({ color: glowCol })
  );
  back.position.set(0, 1.26, -0.35);
  g.add(back);
  const pl = new THREE.PointLight(glowCol, 2.2, 5.5, 1.5);
  pl.position.set(0, 2.1, -0.2);
  g.add(pl);
  return { group: g, backMat: back.material, light: pl };
}
function buildWindow(w = 1.6, h = 1.7, frameCol = 0x3b332b, skyCol = 0x2b3e5a) {
  const g = new THREE.Group();
  const fm = mat(frameCol, 0.75);
  const sky = new THREE.Mesh(new THREE.PlaneGeometry(w, h), new THREE.MeshBasicMaterial({ color: skyCol }));
  g.add(sky);
  g.add(box(w + 0.16, 0.1, 0.12, fm, 0, h / 2, 0.05));
  g.add(box(w + 0.16, 0.1, 0.12, fm, 0, -h / 2, 0.05));
  g.add(box(0.1, h, 0.12, fm, -w / 2, 0, 0.05));
  g.add(box(0.1, h, 0.12, fm, w / 2, 0, 0.05));
  g.add(box(0.05, h, 0.08, fm, 0, 0, 0.05));
  return { group: g, skyMat: sky.material };
}
function createRainField(count = 160, spanX = 11, spanY = 6, spanZ = 5) {
  const pos = new Float32Array(count * 3);
  const spd = [];
  for (let i = 0; i < count; i++) {
    pos[i * 3] = (Math.random() - 0.5) * spanX;
    pos[i * 3 + 1] = Math.random() * spanY;
    pos[i * 3 + 2] = (Math.random() - 0.5) * spanZ;
    spd.push(4.8 + Math.random() * 2.8);
  }
  const geo = new THREE.BufferGeometry();
  geo.setAttribute('position', new THREE.BufferAttribute(pos, 3));
  const pts = new THREE.Points(
    geo,
    new THREE.PointsMaterial({ color: 0xbfd6ea, size: 0.05, transparent: true, opacity: 0.45, depthWrite: false })
  );
  return {
    mesh: pts,
    update(dt) {
      const a = geo.attributes.position;
      for (let i = 0; i < count; i++) {
        let y = a.getY(i) - dt * spd[i];
        if (y < 0) y += spanY;
        a.setY(i, y);
      }
      a.needsUpdate = true;
    },
  };
}
function createDustField(count = 45, col = 0xffe8b0) {
  const pos = new Float32Array(count * 3);
  const vel = [];
  for (let i = 0; i < count; i++) {
    pos[i * 3] = (Math.random() - 0.5) * 9.5;
    pos[i * 3 + 1] = 0.4 + Math.random() * 3.2;
    pos[i * 3 + 2] = (Math.random() - 0.5) * 4.0;
    vel.push([(Math.random() - 0.5) * 0.14, 0.08 + Math.random() * 0.14]);
  }
  const geo = new THREE.BufferGeometry();
  geo.setAttribute('position', new THREE.BufferAttribute(pos, 3));
  const pts = new THREE.Points(
    geo,
    new THREE.PointsMaterial({ color: col, size: 0.06, transparent: true, opacity: 0.55, blending: THREE.AdditiveBlending, depthWrite: false })
  );
  return {
    mesh: pts,
    update(dt) {
      const a = geo.attributes.position;
      for (let i = 0; i < count; i++) {
        let x = a.getX(i) + vel[i][0] * dt;
        let y = a.getY(i) + vel[i][1] * dt;
        if (y > 3.8) y = 0.4;
        if (x > 5) x = -5; if (x < -5) x = 5;
        a.setXY(i, x, y);
      }
      a.needsUpdate = true;
    },
  };
}

// ---------- Scene Factories ----------

export function createEpisodeScene(key, shield) {
  const g = new THREE.Group();
  const cues = { tTrigger: -99, tHold: -99, tScan: -99, tAlert: -99, resolved: false, darkLamp: false, mayaIn: false, onCall: false, orbs: [] };
  const cam = { x: 0, y: 1.65, z: 8.6, lookX: 0, lookY: 1.35, lookZ: 0 };
  const mood = { bg: 0x161d14, fog: 0x161d14, fogNear: 9, fogFar: 24, amb: 0.95, keyCol: 0xffe6bd, keyInt: 1.6, keyPos: [4, 6, 4] };
  let updater = () => {};

  if (key === 'advocate') {
    mood.bg = 0x171c19; mood.fog = 0x171c19; mood.amb = 0.85;
    buildRoom(g, { wallColor: 0x3b2c20, floorColor: 0x261d15 });
    // Wood paneling ribs
    for (let x = -5; x <= 5; x += 1.4) g.add(box(0.06, 6, 0.05, mat(0x2a1f16), x, 2.8, -3.36));
    const win = buildWindow(1.5, 1.9, 0x2a231c, 0x283e56);
    win.group.position.set(4.5, 2.3, -3.34);
    g.add(win.group);

    // Desk & lamp on right
    g.add(box(1.9, 0.08, 0.95, mat(0x6b4d31, 0.65), 2.7, 0.74, -0.1));
    g.add(box(0.1, 0.74, 0.82, mat(0x553c25), 1.85, 0.37, -0.1));
    g.add(box(0.1, 0.74, 0.82, mat(0x553c25), 3.55, 0.37, -0.1));
    const lamp = buildLamp(0xffe19c, 0.56);
    lamp.group.position.set(2.15, 0.78, -0.28);
    g.add(lamp.group);
    // Notebook on desk
    g.add(box(0.36, 0.025, 0.26, mat(0xf4efe2, 0.9), 2.75, 0.795, 0.02));

    const chN = buildChair(0x4a3524, 0x4b5e46); chN.position.set(-2.95, 0, 0.25); chN.rotation.y = 0.7; g.add(chN);
    const chA = buildChair(0x4a3524, 0x3d5c5a); chA.position.set(3.25, 0, -0.65); chA.rotation.y = -0.7; g.add(chA);

    const noor = createCharacter('noor');
    const adv = createCharacter('advocate');
    g.add(noor.root, adv.root);
    poseCharacter(noor, { x: -2.95, z: 0.25, rotY: 0.7, act: 'sit', mood: 'worried', snap: true }, 0, 1);
    poseCharacter(adv, { x: 3.25, z: -0.65, rotY: -0.7, act: 'sitListen', mood: 'calm', snap: true }, 0, 1);

    const dust = createDustField(35, 0xffe0a8); g.add(dust.mesh);
    shield.setState('calm', -2.35, 0.25, 0.35);

    updater = (t, dt, duo) => {
      dust.update(dt);
      cam.z = duo ? 10.6 : 8.6;
      cam.x = Math.sin(t * 0.16) * 0.35;
      cam.y = 1.62 + Math.cos(t * 0.14) * 0.08;
      // Ongoing episode: Advocate leans forward & writes notes, gestures encouragingly; Noor gradually looks up relieved
      const phase = (t % 14);
      const advAct = phase < 4.5 ? 'write' : phase < 9.5 ? 'sitListen' : phase < 12.5 ? 'wave' : 'sitListen';
      const noorMood = phase > 6 ? 'relieved' : 'worried';
      const noorAct = phase < 5 ? 'hunchPhone' : 'sitListen';
      poseCharacter(noor, { x: duo ? -4.1 : -2.95, z: 0.25, rotY: 0.75, act: noorAct, seated: true, phone: phase < 5, mood: noorMood }, t, dt);
      poseCharacter(adv, { x: duo ? 4.0 : 3.25, z: -0.65, rotY: -0.75, act: advAct, seated: true, mood: 'happy' }, t, dt);
    };
  } else if (key === 'kitchen') {
    mood.bg = 0x2c271d; mood.fog = 0x2c271d; mood.amb = 1.15; mood.keyCol = 0xfff0cc; mood.keyInt = 2.0;
    buildRoom(g, { wallColor: 0xd9cbb0, floorColor: 0x8f744e });
    // Kitchen counters left back
    g.add(box(3.0, 0.9, 0.8, mat(0x9b7a52), -4.2, 0.45, -2.85));
    g.add(box(2.0, 0.08, 1.1, mat(0x6d5033, 0.65), -2.75, 0.74, 0.15)); // kitchen table
    for (const lx of [-3.6, -1.9]) for (const lz of [-0.3, 0.6]) g.add(box(0.08, 0.74, 0.08, mat(0x5a4028), lx, 0.37, lz));
    const ch = buildChair(); ch.position.set(-3.15, 0, 0.2); ch.rotation.y = 1.25; g.add(ch);
    const door = buildDoorway(0x4d3c2b, 0xf6dfad); door.group.position.set(3.4, 0, -2.6); g.add(door.group);

    // Sunbeams + dust
    const sunShaft = new THREE.Mesh(
      new THREE.PlaneGeometry(3.2, 5.5),
      new THREE.MeshBasicMaterial({ color: 0xfff2cc, transparent: true, opacity: 0.09, blending: THREE.AdditiveBlending, depthWrite: false, side: THREE.DoubleSide })
    );
    sunShaft.position.set(-2.5, 2.2, -1.4); sunShaft.rotation.z = -0.45;
    g.add(sunShaft);
    const dust = createDustField(45, 0xfff2c0); g.add(dust.mesh);

    const noor = createCharacter('noor');
    const him = createCharacter('him');
    g.add(noor.root, him.root);
    poseCharacter(noor, { x: -3.15, z: 0.2, rotY: 1.25, act: 'sit', mood: 'calm', snap: true }, 0, 1);
    poseCharacter(him, { x: 4.8, z: -2.9, rotY: -1.5, act: 'walk', snap: true }, 0, 1);

    shield.setState('strong', -2.4, 0.15, 0.25);

    updater = (t, dt) => {
      dust.update(dt);
      cam.x = Math.sin(t * 0.15) * 0.3;
      const cyc = t % 13;
      // Act 1 (0-2s): Noor drinks tea quietly; Act 2 (2-10s): Him enters doorway & pauses watching across kitchen; Noor hides phone and glances; Act 3 (10-13s): Him leaves hallway
      const himIn = cyc > 2 && cyc < 10;
      const hx = cyc < 2 ? 5.2 : cyc < 4.5 ? THREE.MathUtils.lerp(5.2, 3.45, (cyc - 2) / 2.5) : cyc < 7.5 ? 3.45 + Math.sin(cyc) * 0.25 : cyc < 10 ? THREE.MathUtils.lerp(3.45, 5.4, (cyc - 7.5) / 2.5) : 5.4;
      const hAct = (cyc >= 4.5 && cyc <= 7.5) ? 'stand' : 'walk';
      const hRot = cyc >= 7.5 ? 1.5 : -0.7;
      poseCharacter(him, { x: hx, z: -2.2, rotY: hRot, act: hAct, mood: 'tense' }, t, dt);
      poseCharacter(noor, {
        x: -3.15, z: 0.2, rotY: 1.15,
        act: himIn ? 'hunchPhone' : 'sit', seated: true,
        phone: true, mug: !himIn, phoneColor: 0xa2e38f,
        glanceDir: himIn ? -0.68 : 0.1,
        mood: himIn ? 'worried' : 'calm',
      }, t, dt);
    };
  } else if (key === 'run') {
    mood.bg = 0x3b4d49; mood.fog = 0xd7b78a; mood.fogNear = 10; mood.fogFar = 28; mood.amb = 1.25; mood.keyCol = 0xffd89e; mood.keyInt = 2.1;
    // Lakeside sunrise trail: glowing rising sun, animated water, scrolling boardwalk & passing pine trees
    const skyGlow = new THREE.Mesh(new THREE.CircleGeometry(2.1, 32), new THREE.MeshBasicMaterial({ color: 0xffebb8 }));
    skyGlow.position.set(2.4, 2.3, -12);
    g.add(skyGlow);
    const sunHalo = new THREE.PointLight(0xffcf88, 4.0, 24);
    sunHalo.position.set(2.4, 2.5, -9);
    g.add(sunHalo);

    const water = new THREE.Mesh(new THREE.PlaneGeometry(32, 16), mat(0x527a82, 0.22, 0.3));
    water.rotation.x = -Math.PI / 2; water.position.set(0, -0.08, -6);
    g.add(water);
    const path = new THREE.Mesh(new THREE.BoxGeometry(30, 0.16, 4.4), mat(0xb8a37b, 0.85));
    path.position.set(0, 0, 0.2); path.receiveShadow = true;
    g.add(path);

    // Passing trees & boardwalk posts
    const props = [];
    const postMat = mat(0x5b4630, 0.8);
    const leafMat = mat(0x567a3e, 0.82);
    for (let i = 0; i < 12; i++) {
      const px = -12 + i * 2.2;
      const tree = new THREE.Group();
      tree.add(cyl(0.11, 0.14, 1.8, postMat, 0, 0.9, 0));
      const crown = new THREE.Mesh(new THREE.SphereGeometry(0.75 + (i % 3) * 0.18, 12, 10), leafMat);
      crown.position.y = 2.05; crown.castShadow = true;
      tree.add(crown);
      tree.position.set(px, 0, -2.5 - (i % 2) * 0.7);
      g.add(tree);
      const dash = box(0.7, 0.02, 0.14, mat(0xe8dfc0), px, 0.09, 0.2);
      g.add(dash);
      props.push({ tree, dash, baseX: px });
    }

    const noor = createCharacter('noor');
    const elise = createCharacter('elise');
    g.add(noor.root, elise.root);
    poseCharacter(noor, { x: -2.8, z: 0.4, rotY: 1.48, act: 'jog', mood: 'happy', snap: true }, 0, 1);
    poseCharacter(elise, { x: 2.9, z: -0.2, rotY: 1.48, act: 'jog', mood: 'happy', snap: true }, 0, 1);
    shield.setState('calm', -2.8, 0.4, 0.1);

    updater = (t, dt) => {
      cam.x = Math.sin(t * 0.35) * 0.25;
      cam.y = 1.55 + Math.sin(t * 0.5) * 0.05;
      // Continuous story episode on the run: jogging -> checking watch -> stretching -> jogging again!
      const cyc = t % 26;
      const spd = cyc < 18 ? 2.6 : 0.4;
      for (const p of props) {
        p.baseX -= dt * spd;
        if (p.baseX < -13) p.baseX += 26.4;
        p.tree.position.x = p.baseX;
        p.dash.position.x = p.baseX;
      }
      const nAct = cyc < 17 ? 'jog' : cyc < 22 ? 'walk' : 'stretch';
      const eAct = cyc < 17 ? 'jog' : cyc < 22 ? 'walk' : 'wave';
      poseCharacter(noor, { x: -2.85, z: 0.45, rotY: 1.38, act: nAct, mood: 'happy' }, t, dt);
      poseCharacter(elise, { x: 2.85, z: -0.25, rotY: 1.25, act: eAct, mood: 'happy' }, t + 0.3, dt);
    };
  } else if (key === 'tense') {
    mood.bg = 0x161412; mood.fog = 0x161412; mood.amb = 0.62; mood.keyCol = 0xffb36c; mood.keyInt = 1.2;
    buildRoom(g, { wallColor: 0x332b24, floorColor: 0x241d17 });
    const win = buildWindow(1.5, 1.85, 0x382e26, 0x2b3e58);
    win.group.position.set(-1.95, 2.35, -3.34);
    g.add(win.group);
    const sofa = buildSofa(0x665445, 2.1); sofa.position.set(-2.95, 0, -0.35); sofa.rotation.y = 0.45; g.add(sofa);
    const lamp = buildLamp(0xf3be72, 1.62); lamp.group.position.set(-4.35, 0, -1.25); g.add(lamp.group);
    const door = buildDoorway(0x231d19, 0xe89b5a); door.group.position.set(3.55, 0, -2.1); g.add(door.group);
    // Warm-red subtle doorway tension rim light (visualizes emotional tension without violence)
    const tensionLight = new THREE.PointLight(0xd9483b, 2.4, 5.5, 1.5);
    tensionLight.position.set(3.2, 2.0, -0.4);
    g.add(tensionLight);

    const rain = createRainField(110, 10, 5, 4); g.add(rain.mesh);
    const noor = createCharacter('noor');
    const him = createCharacter('him');
    g.add(noor.root, him.root);
    poseCharacter(noor, { x: -3.0, z: -0.22, rotY: 0.55, act: 'hunchPhone', seated: true, phone: true, mood: 'worried', snap: true }, 0, 1);
    poseCharacter(him, { x: 3.1, z: -0.6, rotY: -0.95, act: 'gestureTense', mood: 'angry', snap: true }, 0, 1);

    // The 3D Olive shield barrier stands clearly between Noor on the left and Him on the right!
    shield.setState('strong', -2.35, -0.1, 0.15);

    updater = (t, dt) => {
      rain.update(dt);
      cam.x = Math.sin(t * 0.25) * 0.22;
      cam.y = 1.62 + Math.cos(t * 0.2) * 0.06;
      const cyc = t % 32;
      // Continuous pacing + impatient gesturing on the right while Olive shield softly pulses emerald between them
      const paceX = 3.0 + Math.sin(t * 0.65) * 0.65;
      const hAct = (cyc % 10) < 5 ? 'gestureTense' : 'pace';
      const hRot = -1.1 + Math.sin(t * 0.65) * 0.25;
      poseCharacter(him, { x: paceX, z: -0.65 + Math.cos(t * 0.5) * 0.45, rotY: hRot, act: hAct, mood: 'angry' }, t, dt);
      poseCharacter(noor, {
        x: -2.95, z: -0.22, rotY: 0.6,
        act: 'hunchPhone', seated: true, phone: true, phoneColor: 0x99e088, phoneGlow: 0.85,
        glanceDir: -0.6, mood: 'worried',
      }, t, dt);
      tensionLight.intensity = 2.0 + Math.sin(t * 2.2) * 0.5;
    };
  } else if (key === 'broken') {
    mood.bg = 0x10151c; mood.fog = 0x10151c; mood.amb = 0.68; mood.keyCol = 0x9cb8db; mood.keyInt = 1.25;
    buildRoom(g, { wallColor: 0x3b4854, floorColor: 0x1d1b1a });
    const door = buildDoorway(0x282d33, 0xffd68e);
    door.group.position.set(3.45, 0, -1.9);
    g.add(door.group);
    // Hinged door leaf swinging open/ajar
    const doorPivot = new THREE.Group();
    doorPivot.position.set(2.8, 0, -1.95);
    doorPivot.add(box(1.22, 2.5, 0.08, mat(0x52463a, 0.7), 0.61, 1.25, 0));
    g.add(doorPivot);

    // Cracked 3D smartphone lying on dark wood floor center-left
    const floorPhone = new THREE.Group();
    floorPhone.position.set(-2.2, 0.02, 0.9);
    floorPhone.rotation.set(-Math.PI / 2, 0, 0.35);
    floorPhone.add(box(0.11, 0.21, 0.018, mat(0x141618, 0.3, 0.5)));
    const crackScreen = new THREE.Mesh(
      new THREE.PlaneGeometry(0.095, 0.19),
      new THREE.MeshBasicMaterial({ color: 0x2f3b44 })
    );
    crackScreen.position.z = 0.011;
    floorPhone.add(crackScreen);
    // Crisp bright glass crack lines across the dark screen
    for (let i = 0; i < 4; i++) {
      const cLine = box(0.085, 0.004, 0.002, mat(0xbfd2de, 0.2, 0.8), 0, -0.04 + i * 0.03, 0.012);
      cLine.rotation.z = (i % 2 ? 0.55 : -0.42);
      floorPhone.add(cLine);
    }
    const flickerLight = new THREE.PointLight(0x88b8e0, 0.6, 2.2);
    flickerLight.position.set(0, 0, 0.12);
    floorPhone.add(flickerLight);
    g.add(floorPhone);

    const noor = createCharacter('noor');
    const him = createCharacter('him');
    g.add(noor.root, him.root);
    poseCharacter(noor, { x: -3.2, z: -0.9, rotY: 0.7, act: 'leanWall', mood: 'sad', snap: true }, 0, 1);
    poseCharacter(him, { x: 2.3, z: -0.4, rotY: 2.8, act: 'walk', snap: true }, 0, 1);
    shield.setState('off', -2.5, 0, 0);

    updater = (t, dt) => {
      // Non-looping dramatic beat across ~7.5s: he storms out through open door -> door shuts half -> camera tilts gently toward cracked phone on floor
      const st = Math.min(t, 8.5);
      const outP = THREE.MathUtils.clamp((st - 0.3) / 3.5, 0, 1);
      const hx = THREE.MathUtils.lerp(2.2, 3.45, outP);
      const hz = THREE.MathUtils.lerp(-0.3, -3.6, outP);
      const hVisible = outP < 0.96;
      him.root.visible = hVisible;
      poseCharacter(him, { x: hx, z: hz, rotY: 2.95, act: 'walk', mood: 'angry' }, t, dt);
      doorPivot.rotation.y = THREE.MathUtils.lerp(-0.95, -0.35, THREE.MathUtils.clamp((st - 3.4) / 1.4, 0, 1));
      poseCharacter(noor, { x: -3.25, z: -0.9, rotY: outP < 0.7 ? 0.85 : 0.45, act: 'leanWall', mood: 'sad' }, t, dt);
      flickerLight.intensity = 0.2 + Math.max(0, Math.sin(t * 7.5) * Math.cos(t * 2.3)) * 0.95;
      cam.y = THREE.MathUtils.lerp(1.65, 1.32, THREE.MathUtils.clamp((st - 3.2) / 2.3, 0, 1));
      cam.lookY = THREE.MathUtils.lerp(1.3, 0.72, THREE.MathUtils.clamp((st - 3.2) / 2.3, 0, 1));
      cam.x = Math.sin(t * 0.2) * 0.2;
    };
  } else if (key === 'library') {
    mood.bg = 0x2b261c; mood.fog = 0x2b261c; mood.amb = 1.1; mood.keyCol = 0xffe9b5; mood.keyInt = 1.9;
    buildRoom(g, { wallColor: 0xcbb996, floorColor: 0x7b6344 });
    // Oak bookshelves with colored book blocks across background (left & right wings)
    const shelfMat = mat(0x5d452c, 0.75);
    const bookCols = [0x824438, 0x456342, 0x465d78, 0x9c7b46, 0x6f4b3e, 0x526e58];
    for (const sx of [-4.2, -1.8, 1.8, 4.2]) {
      g.add(box(1.9, 3.2, 0.45, shelfMat, sx, 1.6, -2.95));
      for (let row = 0; row < 4; row++) {
        for (let b = 0; b < 7; b++) {
          g.add(box(0.2, 0.42 + ((b + row) % 3) * 0.07, 0.3, mat(bookCols[(row * 7 + b) % bookCols.length]), sx - 0.75 + b * 0.24, 0.48 + row * 0.72, -2.76));
        }
      }
    }
    // Table & desktop monitor on left-center
    g.add(box(2.1, 0.08, 0.95, mat(0x63482e, 0.6), -2.75, 0.74, 0.25));
    const monScreen = new THREE.Mesh(new THREE.PlaneGeometry(0.66, 0.40), new THREE.MeshBasicMaterial({ color: 0xcbe3c5 }));
    monScreen.position.set(-2.25, 1.08, 0.06); monScreen.rotation.y = 0.25;
    g.add(box(0.72, 0.46, 0.05, mat(0x232724), -2.25, 1.08, 0.03));
    g.add(monScreen);
    // Green library banker lamp
    const bl = buildLamp(0x6ca860, 0.46); bl.light.color.setHex(0xffeaa8); bl.group.position.set(-3.45, 0.78, -0.05); g.add(bl.group);

    const ch = buildChair(0x523c26, 0x4a5d42); ch.position.set(-3.15, 0, 0.75); ch.rotation.y = 2.6; g.add(ch);
    const noor = createCharacter('noor');
    const patron = createCharacter('marcus');
    g.add(noor.root, patron.root);
    poseCharacter(noor, { x: -3.15, z: 0.75, rotY: 2.55, act: 'type', mood: 'calm', snap: true }, 0, 1);
    poseCharacter(patron, { x: -6.5, z: -2.0, rotY: 1.5, act: 'walk', snap: true }, 0, 1);

    const dust = createDustField(40, 0xfff0c4); g.add(dust.mesh);
    shield.setState('calm', -2.5, 0.4, 0.35);

    updater = (t, dt, duo) => {
      dust.update(dt);
      cam.z = duo ? 10.4 : 8.5;
      cam.x = Math.sin(t * 0.16) * 0.25;
      const cyc = t % 28;
      // Distant patron calmly walks down background library aisle; Noor glances briefly around ~11s, then types peacefully as monitor turns emerald
      const px = -6.5 + (cyc / 28) * 13.0;
      poseCharacter(patron, { x: px, z: -2.0, rotY: 1.5, act: 'walk', mood: 'calm' }, t, dt);
      const glance = cyc > 9 && cyc < 13;
      poseCharacter(noor, {
        x: duo ? -4.1 : -3.15, z: 0.75, rotY: 2.5,
        act: glance ? 'sitListen' : 'type', seated: true,
        headY: glance ? -0.75 : 0.05,
        mood: glance ? 'worried' : 'relieved',
      }, t, dt);
      monScreen.material.color.setHex(t > 4 ? 0xa9dba0 : 0xe3eadf);
    };
  } else if (key === 'nightdesk') {
    mood.bg = 0x0e161b; mood.fog = 0x0e161b; mood.amb = 0.55; mood.keyCol = 0x8fb0d8; mood.keyInt = 0.9;
    buildRoom(g, { wallColor: 0x1a2628, floorColor: 0x111717 });
    const win = buildWindow(1.5, 1.75, 0x263532, 0x142234); win.group.position.set(-4.35, 2.3, -3.34); g.add(win.group);
    // Moonlit orb outside window
    const moon = new THREE.Mesh(new THREE.CircleGeometry(0.24, 18), new THREE.MeshBasicMaterial({ color: 0xf4ecc8 }));
    moon.position.set(-4.1, 2.75, -3.32); g.add(moon);

    // Desk & bedside lamp on left
    g.add(box(2.0, 0.08, 0.92, mat(0x4b3928, 0.7), -2.95, 0.74, 0.05));
    const lamp = buildLamp(0xffe09c, 0.56); lamp.group.position.set(-2.2, 0.78, -0.2); g.add(lamp.group);
    g.add(box(0.42, 0.03, 0.30, mat(0xf0e9d6, 0.9), -2.95, 0.79, 0.14)); // open journal

    // Closed door on right with glowing hallway light bar underneath
    const door = buildDoorway(0x222f2c, 0xffd588); door.group.position.set(3.45, 0, -2.55); g.add(door.group);
    g.add(box(1.22, 2.52, 0.08, mat(0x1f2b29, 0.8), 3.45, 1.26, -2.5));
    const underLight = new THREE.Mesh(new THREE.PlaneGeometry(1.18, 0.16), new THREE.MeshBasicMaterial({ color: 0xffe098, transparent: true, opacity: 0.75 }));
    underLight.rotation.x = -Math.PI / 2; underLight.position.set(3.45, 0.02, -2.35);
    g.add(underLight);
    const shadowShoes = new THREE.Mesh(new THREE.PlaneGeometry(0.45, 0.16), new THREE.MeshBasicMaterial({ color: 0x05080a }));
    shadowShoes.rotation.x = -Math.PI / 2; shadowShoes.position.set(3.1, 0.03, -2.35);
    g.add(shadowShoes);

    const ch = buildChair(0x3a2e22, 0x3b4d38); ch.position.set(-3.15, 0, 0.65); ch.rotation.y = 2.9; g.add(ch);
    const noor = createCharacter('noor'); g.add(noor.root);
    poseCharacter(noor, { x: -3.15, z: 0.65, rotY: 2.85, act: 'write', mood: 'calm', snap: true }, 0, 1);

    const scanFlash = new THREE.PointLight(0xffffff, 0.0, 6);
    scanFlash.position.set(-2.9, 1.5, 0.8);
    g.add(scanFlash);
    shield.setState('strong', -2.4, 0.25, 0.25);

    updater = (t, dt) => {
      cam.x = Math.sin(t * 0.18) * 0.25;
      const cyc = t % 11;
      // Footsteps shadow passes quietly past door gap at t 2.5..7.5; Noor pauses briefly listening, then keeps writing
      const freeze = cyc > 3.0 && cyc < 6.5;
      shadowShoes.position.x = cyc < 2.5 ? 2.6 : cyc < 7.5 ? 2.6 + ((cyc - 2.5) / 5.0) * 1.7 : 4.3;
      shadowShoes.visible = cyc >= 2.5 && cyc <= 7.5;
      poseCharacter(noor, {
        x: -3.15, z: 0.65, rotY: 2.85,
        act: freeze ? 'sitListen' : 'write', seated: true,
        headY: freeze ? -0.65 : 0.0,
        mood: freeze ? 'worried' : 'calm',
      }, t, dt);
      // Camera flash / lamp pull reaction cues
      const df = Math.max(0, 1.0 - (t - cues.tScan) * 2.5);
      scanFlash.intensity = df * 6.0;
      lamp.light.intensity = cues.darkLamp ? 0.9 : 3.0;
      lamp.shade.material.emissiveIntensity = cues.darkLamp ? 0.2 : 0.75;
    };
  } else if (key === 'chat' || key === 'chat3') {
    mood.bg = 0x1c1712; mood.fog = 0x1c1712; mood.amb = 0.82; mood.keyCol = 0xffcfa0; mood.keyInt = 1.45;
    // Left apartment (Noor) & Right apartment (Elise + Maya)
    buildRoom(g, { wallColor: 0x3b3126, floorColor: 0x261f17 });
    const sofaL = buildSofa(0x635547, 1.9); sofaL.position.set(-4.35, 0, -0.35); sofaL.rotation.y = 0.55; g.add(sofaL);
    const sofaR = buildSofa(0x745844, 2.0); sofaR.position.set(4.35, 0, -0.35); sofaR.rotation.y = -0.55; g.add(sofaR);
    const lampL = buildLamp(0xffe0a3, 1.6); lampL.group.position.set(-5.5, 0, -1.0); g.add(lampL.group);
    const lampR = buildLamp(0xffe0a3, 1.6); lampR.group.position.set(5.5, 0, -1.0); g.add(lampR.group);

    const noor = createCharacter('noor');
    const elise = createCharacter('elise');
    const maya = createCharacter('maya');
    g.add(noor.root, elise.root, maya.root);
    poseCharacter(noor, { x: -4.25, z: -0.22, rotY: 0.65, act: 'hunchPhone', seated: true, phone: true, mood: 'relieved', snap: true }, 0, 1);
    poseCharacter(elise, { x: 4.15, z: -0.22, rotY: -0.65, act: 'hunchPhone', seated: true, phone: true, mood: 'happy', snap: true }, 0, 1);
    poseCharacter(maya, { x: 7.2, z: -0.1, rotY: -1.1, act: 'walk', mood: 'happy', snap: true }, 0, 1);
    maya.root.visible = key === 'chat3';

    shield.setState('calm', -3.6, 0, 0.25);

    // Flying glowing message orbs arching across between Noor & Elise
    const orbPool = [];
    for (let i = 0; i < 4; i++) {
      const orb = new THREE.Mesh(new THREE.SphereGeometry(0.11, 12, 12), new THREE.MeshBasicMaterial({ color: 0xb7eb9f }));
      const ol = new THREE.PointLight(0x9ee082, 1.4, 3.0);
      orb.add(ol); orb.visible = false;
      g.add(orb); orbPool.push({ mesh: orb, dir: i % 2 ? 1 : -1, phase: i * 1.4 });
    }

    updater = (t, dt, duo) => {
      cam.z = duo ? 10.6 : 8.8;
      cam.x = Math.sin(t * 0.2) * 0.25;
      const nx = duo ? -4.35 : -3.15;
      const ex = duo ? 4.15 : 3.05;
      const isCall = cues.onCall;
      poseCharacter(noor, {
        x: nx, z: -0.22, rotY: 0.72,
        act: isCall ? 'phoneCall' : 'hunchPhone', seated: true,
        phone: true, phoneColor: 0xa2e38f, glanceDir: 0.15, mood: 'relieved',
      }, t, dt);
      poseCharacter(elise, {
        x: ex, z: -0.22, rotY: -0.72,
        act: isCall ? 'phoneCall' : 'hunchPhone', seated: true,
        phone: true, phoneColor: 0xa2e38f, glanceDir: -0.15, mood: 'happy',
      }, t, dt);

      const showMaya = key === 'chat3' || cues.mayaIn;
      maya.root.visible = showMaya;
      if (showMaya) {
        const mArrive = Math.min(1, t / 3.5);
        const mx = THREE.MathUtils.lerp(6.4, duo ? 4.9 : 3.85, mArrive);
        poseCharacter(maya, {
          x: mx, z: -0.35, rotY: -0.78,
          act: mArrive < 0.95 ? 'walk' : (isCall ? 'wave' : 'sitListen'),
          seated: mArrive >= 0.95, mood: 'happy',
        }, t, dt);
      }

      // Continuous graceful glowing message orbs crossing background between Noor and Elise
      for (const ob of orbPool) {
        if (isCall) { ob.mesh.visible = false; continue; }
        ob.mesh.visible = true;
        const p = ((t * 0.22 + ob.phase) % 1.0);
        const x0 = ob.dir > 0 ? nx + 0.5 : ex - 0.5;
        const x1 = ob.dir > 0 ? ex - 0.5 : nx + 0.5;
        ob.mesh.position.set(THREE.MathUtils.lerp(x0, x1, p), 1.25 + Math.sin(p * Math.PI) * 1.15, 0.3);
      }
    };
  } else if (key === 'help') {
    mood.bg = 0x1e211f; mood.fog = 0x1e211f; mood.amb = 0.85; mood.keyCol = 0xffe4bd; mood.keyInt = 1.5;
    buildRoom(g, { wallColor: 0x352e27, floorColor: 0x221d18 });
    g.add(box(1.9, 0.08, 0.9, mat(0x6e5132), -2.9, 0.74, 0.1));
    g.add(box(1.9, 0.08, 0.9, mat(0x28343c), 3.0, 0.74, 0.1));
    const lamp = buildLamp(0xffe1a2, 0.54); lamp.group.position.set(-2.2, 0.78, -0.2); g.add(lamp.group);
    const mon = new THREE.Mesh(new THREE.PlaneGeometry(0.75, 0.44), new THREE.MeshBasicMaterial({ color: 0x8ad6bc }));
    mon.position.set(2.85, 1.08, -0.04); mon.rotation.y = -0.35;
    g.add(box(0.8, 0.5, 0.05, mat(0x161d22), 2.85, 1.08, -0.07));
    g.add(mon);

    const noor = createCharacter('noor');
    const priya = createCharacter('priya');
    g.add(noor.root, priya.root);
    poseCharacter(noor, { x: -3.05, z: 0.6, rotY: 2.7, act: 'write', mood: 'calm', snap: true }, 0, 1);
    poseCharacter(priya, { x: 3.15, z: 0.65, rotY: -2.6, act: 'type', mood: 'happy', snap: true }, 0, 1);

    const dust = createDustField(35, 0xa8e8c6); g.add(dust.mesh);
    shield.setState('calm', -2.35, 0.25, 0.25);

    updater = (t, dt, duo) => {
      dust.update(dt);
      cam.z = duo ? 10.6 : 8.6;
      cam.x = Math.sin(t * 0.18) * 0.25;
      const cyc = t % 20;
      poseCharacter(noor, { x: duo ? -4.15 : -3.05, z: 0.6, rotY: 2.7, act: cyc < 14 ? 'write' : 'sitListen', seated: true, mood: 'relieved' }, t, dt);
      poseCharacter(priya, { x: duo ? 4.15 : 3.15, z: 0.65, rotY: -2.6, act: cyc < 12 ? 'type' : 'wave', seated: true, mood: 'happy' }, t, dt);
    };
  } else if (key === 'street') {
    mood.bg = 0x17202e; mood.fog = 0x1c2536; mood.fogNear = 8; mood.fogFar = 25; mood.amb = 0.72; mood.keyCol = 0xffc67d; mood.keyInt = 1.4;
    // Wet dusk city sidewalk: apartment silhouette left back -> glowing route dots -> Elise's warm porch right!
    const road = new THREE.Mesh(new THREE.PlaneGeometry(24, 12), mat(0x242830, 0.35, 0.25));
    road.rotation.x = -Math.PI / 2; road.receiveShadow = true; g.add(road);
    const curb = box(24, 0.12, 3.0, mat(0x47494f, 0.8), 0, 0.06, -0.6); g.add(curb);
    // Warm porch house on far right
    g.add(box(2.5, 3.4, 2.2, mat(0x2f3b2c, 0.85), 4.6, 1.7, -2.5));
    const porchDoor = new THREE.Mesh(new THREE.PlaneGeometry(0.85, 1.9), new THREE.MeshBasicMaterial({ color: 0xffd584 }));
    porchDoor.position.set(4.1, 1.05, -1.38); g.add(porchDoor);
    const porchLight = new THREE.PointLight(0xffcb78, 3.5, 6.5, 1.4); porchLight.position.set(4.1, 2.1, -0.8); g.add(porchLight);
    // His lit apartment building left back
    g.add(box(2.2, 3.6, 2.0, mat(0x2b2421, 0.9), -4.8, 1.8, -3.2));
    const winL = new THREE.Mesh(new THREE.PlaneGeometry(0.7, 0.8), new THREE.MeshBasicMaterial({ color: 0xf7bd6a }));
    winL.position.set(-4.6, 2.2, -2.18); g.add(winL);

    // Glowing turquoise navigation dots on sidewalk
    const dots = [];
    for (let i = 0; i < 12; i++) {
      const d = new THREE.Mesh(new THREE.SphereGeometry(0.06, 8, 8), new THREE.MeshBasicMaterial({ color: 0x7dd3fc }));
      d.position.set(-3.4 + i * 0.65, 0.14, 0.3 - i * 0.06);
      g.add(d); dots.push(d);
    }

    const rain = createRainField(180, 12, 5.5, 5); g.add(rain.mesh);
    const noor = createCharacter('noor');
    const elise = createCharacter('elise');
    g.add(noor.root, elise.root);
    poseCharacter(noor, { x: -3.1, z: 0.35, rotY: 1.38, act: 'walk', bag: true, phone: true, snap: true }, 0, 1);
    poseCharacter(elise, { x: 4.1, z: -0.9, rotY: -1.1, act: 'wave', mood: 'happy', snap: true }, 0, 1);
    shield.setState('strong', -2.6, 0.35, 0.1);

    updater = (t, dt, duo) => {
      rain.update(dt);
      cam.z = duo ? 10.6 : 8.8;
      cam.x = Math.sin(t * 0.25) * 0.3;
      const walkX = duo ? -4.2 : (-3.3 + ((t * 0.18) % 1.4));
      poseCharacter(noor, { x: walkX, z: 0.35, rotY: 1.32, act: 'walk', bag: true, phone: true, phoneColor: 0x8be286, mood: 'calm' }, t, dt);
      poseCharacter(elise, { x: duo ? 4.3 : 3.9, z: -0.8, rotY: -1.1, act: 'wave', mood: 'happy' }, t, dt);
      shield.group.position.x = walkX + 0.45;
      dots.forEach((d, idx) => {
        const s = 0.75 + 0.45 * Math.sin(t * 4.5 - idx * 0.6);
        d.scale.setScalar(s);
      });
    };
  } else if (key === 'alarm') {
    mood.bg = 0x0b0f14; mood.fog = 0x0b0f14; mood.amb = 0.45; mood.keyCol = 0x88b0d8; mood.keyInt = 0.9;
    buildRoom(g, { wallColor: 0x161d24, floorColor: 0x0f1215 });
    const sofa = buildSofa(0x28323b, 2.0); sofa.position.set(-3.0, 0, -0.35); sofa.rotation.y = 0.48; g.add(sofa);
    const door = buildDoorway(0x161b20, 0xc86048); door.group.position.set(3.45, 0, -2.0); g.add(door.group);
    const redRim = new THREE.PointLight(0xd93832, 2.6, 6.0, 1.5); redRim.position.set(3.1, 2.1, -0.5); g.add(redRim);

    const noor = createCharacter('noor');
    const him = createCharacter('him');
    g.add(noor.root, him.root);
    poseCharacter(noor, { x: -3.05, z: -0.18, rotY: 0.55, act: 'hunchPhone', seated: true, phone: true, mood: 'worried', snap: true }, 0, 1);
    poseCharacter(him, { x: 2.95, z: -0.65, rotY: -0.95, act: 'gestureTense', mood: 'angry', snap: true }, 0, 1);
    shield.setState('strong', -2.35, 0.05, 0.18);

    updater = (t, dt) => {
      cam.x = Math.sin(t * 0.3) * 0.25;
      const holding = t - cues.tHold < 12;
      if (holding && cues.tHold > 0) shield.setState('beacon', -2.35, 0.05, 0.18);
      else shield.setState('strong', -2.35, 0.05, 0.18);
      poseCharacter(noor, {
        x: -3.05, z: -0.18, rotY: 0.55,
        act: 'hunchPhone', seated: true, phone: true,
        phoneColor: holding ? 0xe53935 : 0x99e088, phoneGlow: holding ? 1.4 : 0.75,
        mood: 'worried',
      }, t, dt);
      poseCharacter(him, {
        x: 2.95 + Math.sin(t * 0.8) * 0.45, z: -0.65, rotY: -1.0,
        act: 'gestureTense', mood: 'angry',
      }, t, dt);
    };
  } else if (key === 'office') {
    mood.bg = 0x10171d; mood.fog = 0x10171d; mood.amb = 0.75; mood.keyCol = 0x9ec8e8; mood.keyInt = 1.25;
    buildRoom(g, { wallColor: 0x17212a, floorColor: 0x11171c });
    // Dispatch desk on right + twin wall monitors
    g.add(box(2.3, 0.08, 1.0, mat(0x283540, 0.55), 3.65, 0.74, -0.15));
    const scr1 = new THREE.Mesh(new THREE.PlaneGeometry(1.1, 0.65), new THREE.MeshBasicMaterial({ color: 0x1c3a3e }));
    scr1.position.set(3.2, 1.6, -1.6);
    const scr2 = new THREE.Mesh(new THREE.PlaneGeometry(1.1, 0.65), new THREE.MeshBasicMaterial({ color: 0x1c3a3e }));
    scr2.position.set(4.5, 1.6, -1.6);
    g.add(scr1, scr2);
    const beaconDot = new THREE.Mesh(new THREE.SphereGeometry(0.08, 10, 10), new THREE.MeshBasicMaterial({ color: 0xe53935 }));
    beaconDot.position.set(3.2, 1.6, -1.55); g.add(beaconDot);
    const alertPl = new THREE.PointLight(0xe5483d, 0.0, 5.0); alertPl.position.set(3.3, 1.6, -0.8); g.add(alertPl);

    const noor = createCharacter('noor');
    const marcus = createCharacter('marcus');
    g.add(noor.root, marcus.root);
    poseCharacter(noor, { x: -4.2, z: 0.1, rotY: 0.65, act: 'hunchPhone', seated: false, phone: true, mood: 'worried', snap: true }, 0, 1);
    poseCharacter(marcus, { x: 4.15, z: 0.4, rotY: -2.6, act: 'type', mood: 'tense', snap: true }, 0, 1);
    shield.setState('beacon', -3.6, 0.1, 0.2);

    updater = (t, dt, duo) => {
      cam.z = duo ? 10.6 : 8.8;
      cam.x = Math.sin(t * 0.2) * 0.2;
      const alertOn = cues.tAlert > 0 || (t > 2.5);
      const pulse = alertOn ? 0.8 + 0.6 * Math.sin(t * 5.0) : 0.2;
      beaconDot.scale.setScalar(0.8 + pulse * 0.7);
      alertPl.intensity = alertOn ? 1.8 * pulse : 0.2;
      poseCharacter(noor, { x: duo ? -4.35 : -3.15, z: 0.1, rotY: 0.65, act: 'hunchPhone', phone: true, phoneColor: 0x99e088, mood: 'worried' }, t, dt);
      poseCharacter(marcus, { x: duo ? 4.25 : 3.25, z: 0.4, rotY: -2.6, act: 'type', seated: true, mood: 'tense' }, t, dt);
    };
  } else if (key === 'safe') {
    mood.bg = 0x261d17; mood.fog = 0x261d17; mood.amb = 1.05; mood.keyCol = 0xffcf94; mood.keyInt = 1.85;
    buildRoom(g, { wallColor: 0x45352b, floorColor: 0x2c221b });
    const sofa = buildSofa(0x7c5d49, 2.5); sofa.position.set(-2.9, 0, -0.35); sofa.rotation.y = 0.25; g.add(sofa);
    const win = buildWindow(1.5, 1.7, 0x4b3b2f, 0x1f2d42); win.group.position.set(3.9, 2.25, -3.34); g.add(win.group);
    const lamp = buildLamp(0xffd792, 1.65); lamp.group.position.set(3.2, 0, -1.0); g.add(lamp.group);

    const noor = createCharacter('noor');
    const elise = createCharacter('elise');
    g.add(noor.root, elise.root);
    poseCharacter(noor, { x: -3.25, z: -0.25, rotY: 0.45, act: 'sit', blanket: true, mug: true, mood: 'relieved', snap: true }, 0, 1);
    poseCharacter(elise, { x: 2.95, z: 0.2, rotY: -1.1, act: 'offerMug', mug: true, mood: 'happy', snap: true }, 0, 1);
    const dust = createDustField(35, 0xffdba4); g.add(dust.mesh);
    shield.setState('calm', -2.9, -0.2, 0.2);

    updater = (t, dt) => {
      dust.update(dt);
      cam.x = Math.sin(t * 0.16) * 0.25;
      const cyc = t % 11;
      poseCharacter(noor, { x: -3.2, z: -0.25, rotY: 0.52, act: 'sitListen', seated: true, blanket: true, mug: true, mood: 'relieved' }, t, dt);
      poseCharacter(elise, {
        x: cyc < 3 ? THREE.MathUtils.lerp(3.4, 2.55, cyc / 3) : 2.55,
        z: 0.15, rotY: -1.1,
        act: cyc < 3 ? 'walk' : cyc < 7 ? 'offerMug' : 'sitListen',
        seated: cyc >= 7, mug: true, mood: 'happy',
      }, t, dt);
    };
  } else if (key === 'staff') {
    mood.bg = 0x1a2628; mood.fog = 0x1a2628; mood.amb = 1.1; mood.keyCol = 0xfff0d0; mood.keyInt = 1.7;
    buildRoom(g, { wallColor: 0x233336, floorColor: 0x182224 });
    g.add(box(2.0, 0.08, 0.9, mat(0x2a373f), -2.95, 0.74, 0.0));
    g.add(box(2.0, 0.08, 0.9, mat(0x2a373f), 3.05, 0.74, 0.0));
    const statusMat = new THREE.MeshBasicMaterial({ color: 0xe5483d });
    const statusBoard = new THREE.Mesh(new THREE.PlaneGeometry(1.15, 0.65), statusMat);
    statusBoard.position.set(3.05, 1.65, -2.5);
    g.add(statusBoard);

    const priya = createCharacter('priya');
    const marcus = createCharacter('marcus');
    g.add(priya.root, marcus.root);
    poseCharacter(priya, { x: -3.05, z: 0.55, rotY: 2.65, act: 'type', mood: 'happy', snap: true }, 0, 1);
    poseCharacter(marcus, { x: 3.1, z: 0.55, rotY: -2.65, act: 'type', mood: 'calm', snap: true }, 0, 1);
    shield.setState('calm', -2.8, 0.2, 0.1);

    updater = (t, dt) => {
      cam.x = Math.sin(t * 0.18) * 0.25;
      statusMat.color.setHex(cues.resolved ? 0x62b85c : 0xe5483d);
      poseCharacter(priya, { x: -3.05, z: 0.55, rotY: 2.65, act: cues.resolved ? 'wave' : 'type', seated: !cues.resolved, mood: 'happy' }, t, dt);
      poseCharacter(marcus, { x: 3.1, z: 0.55, rotY: -2.65, act: cues.resolved ? 'sitListen' : 'type', seated: true, mood: cues.resolved ? 'happy' : 'calm' }, t, dt);
    };
  } else {
    // 'dawn': final hopeful sunrise window + swaying 3D olive tree outside + peaceful Noor with warm mug
    mood.bg = 0x2d2c20; mood.fog = 0xd6ba82; mood.fogNear = 12; mood.fogFar = 28; mood.amb = 1.3; mood.keyCol = 0xffe4aa; mood.keyInt = 2.2;
    buildRoom(g, { wallColor: 0xe4d6b5, floorColor: 0xa6895e });
    const win = buildWindow(2.6, 2.3, 0x6f5c3e, 0xf2d194);
    win.group.position.set(2.9, 2.1, -3.32); g.add(win.group);
    const sunDisc = new THREE.Mesh(new THREE.CircleGeometry(0.48, 24), new THREE.MeshBasicMaterial({ color: 0xfff5d4 }));
    sunDisc.position.set(3.25, 2.3, -3.28); g.add(sunDisc);
    // 3D Olive branch foliage silhouetted outside window + drifting golden sun motes
    const treeGroup = new THREE.Group();
    treeGroup.position.set(2.35, 1.35, -3.22);
    for (let i = 0; i < 6; i++) {
      const leaf = new THREE.Mesh(new THREE.SphereGeometry(0.26, 10, 8), mat(0x55733c, 0.78));
      leaf.position.set(Math.cos(i) * 0.45, 0.35 + Math.sin(i * 1.3) * 0.35, 0.05);
      treeGroup.add(leaf);
    }
    g.add(treeGroup);

    const noor = createCharacter('noor'); g.add(noor.root);
    poseCharacter(noor, { x: -2.95, z: 0.2, rotY: 0.72, act: 'stand', mug: true, mood: 'happy', snap: true }, 0, 1);
    const cafeTbl = cyl(0.48, 0.48, 0.05, mat(0x7c5c39, 0.65), -2.0, 0.72, 0.2);
    const cafeLeg = cyl(0.05, 0.08, 0.72, mat(0x523b24), -2.0, 0.36, 0.2);
    const vase = cyl(0.08, 0.1, 0.16, mat(0xc7c2b0), -2.0, 0.82, 0.2);
    g.add(cafeTbl, cafeLeg, vase);
    const dust = createDustField(55, 0xffe9a6); g.add(dust.mesh);
    shield.setState('calm', -2.7, 0.2, 0.25);

    updater = (t, dt) => {
      dust.update(dt);
      cam.x = Math.sin(t * 0.14) * 0.3;
      cam.y = 1.62 + Math.cos(t * 0.16) * 0.07;
      treeGroup.rotation.z = Math.sin(t * 1.1) * 0.05;
      const act = (t % 20) > 13 ? 'offerMug' : 'stand';
      poseCharacter(noor, {
        x: -2.9, z: 0.25, rotY: 0.75,
        act, mug: true, headY: Math.sin(t * 0.5) * 0.25, mood: 'happy',
      }, t, dt);
    };
  }

  return {
    group: g,
    cam,
    mood,
    cues,
    update: updater,
    dispose() {
      g.traverse((o) => {
        if (o.geometry) o.geometry.dispose();
        if (o.material) {
          const ms = Array.isArray(o.material) ? o.material : [o.material];
          ms.forEach((m) => m.dispose());
        }
      });
    },
  };
}
