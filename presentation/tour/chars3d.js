/*
  Articulated stylized 3D character rigs, continuous procedural acting, props, and the genuine 3D Olive
  protective shield for the Three.js episodic tour stage. Strictly non-graphic; uses /brand/olive.svg only.
*/
import * as THREE from 'three';

const PRESETS = {
  noor:     { skin: 0xc99474, hair: 0x221b18, top: 0x4b6e44, pants: 0x2d3342, shoes: 0x1a1c22, hairStyle: 'shoulder', scale: 1.0,  bulk: 0.96 },
  him:      { skin: 0xb78266, hair: 0x171413, top: 0x442023, pants: 0x1d1f26, shoes: 0x121216, hairStyle: 'short',    scale: 1.09, bulk: 1.24 },
  elise:    { skin: 0xdeb090, hair: 0x613c24, top: 0xc97f42, pants: 0x414456, shoes: 0x24201f, hairStyle: 'bun',      scale: 1.01, bulk: 0.98 },
  maya:     { skin: 0xd0a07f, hair: 0x352116, top: 0x6f5194, pants: 0x35394a, shoes: 0x1e1e26, hairStyle: 'long',     scale: 0.99, bulk: 0.96 },
  advocate: { skin: 0xc69374, hair: 0x4e3729, top: 0x367d78, pants: 0x2e3945, shoes: 0x1b2026, hairStyle: 'bob',      scale: 1.03, bulk: 1.0  },
  priya:    { skin: 0xb98768, hair: 0x1e1917, top: 0x367d78, pants: 0x2c3642, shoes: 0x1a1e24, hairStyle: 'shoulder', scale: 1.01, bulk: 0.97, headset: true },
  marcus:   { skin: 0x996d51, hair: 0x181512, top: 0x495663, pants: 0x252a33, shoes: 0x15161a, hairStyle: 'short',    scale: 1.05, bulk: 1.1  },
};

const damp = (cur, target, lambda, dt) => THREE.MathUtils.damp(cur, target, lambda, Math.min(dt, 0.08));

function mat(color, roughness = 0.78, metalness = 0.04, extra = {}) {
  return new THREE.MeshStandardMaterial({ color, roughness, metalness, ...extra });
}

function addShadows(obj) {
  obj.traverse((c) => {
    if (c.isMesh) {
      c.castShadow = true;
      c.receiveShadow = true;
    }
  });
  return obj;
}

export function createCharacter(name = 'noor') {
  const p = PRESETS[name] || PRESETS.noor;
  const skinMat = mat(p.skin, 0.68, 0.02);
  const hairMat = mat(p.hair, 0.72, 0.05);
  const topMat = mat(p.top, 0.88, 0.02);
  const pantsMat = mat(p.pants, 0.86, 0.03);
  const shoeMat = mat(p.shoes, 0.65, 0.08);
  const eyeWhiteMat = mat(0xf6f6f2, 0.3, 0.0);
  const pupilMat = mat(0x211916, 0.25, 0.05);
  const mouthMat = mat(0x6e4338, 0.7, 0.0);

  const root = new THREE.Group();
  root.scale.setScalar(p.scale);

  // Pelvis anchor (origin at ground y=0; pelvis stands at y=0.84)
  const pelvis = new THREE.Group();
  pelvis.position.set(0, 0.84, 0);
  root.add(pelvis);

  const hipMesh = new THREE.Mesh(new THREE.CapsuleGeometry(0.115 * p.bulk, 0.08, 8, 14), pantsMat);
  hipMesh.scale.set(1.22, 0.85, 0.92);
  pelvis.add(hipMesh);

  // Legs
  function makeLeg(side) {
    const hip = new THREE.Group();
    hip.position.set(side * 0.095 * p.bulk, -0.02, 0);
    pelvis.add(hip);

    const thigh = new THREE.Mesh(new THREE.CapsuleGeometry(0.062 * p.bulk, 0.30, 6, 12), pantsMat);
    thigh.position.y = -0.19;
    hip.add(thigh);

    const knee = new THREE.Group();
    knee.position.set(0, -0.39, 0);
    hip.add(knee);

    const shin = new THREE.Mesh(new THREE.CapsuleGeometry(0.050 * p.bulk, 0.30, 6, 12), pantsMat);
    shin.position.y = -0.19;
    knee.add(shin);

    const foot = new THREE.Mesh(new THREE.CapsuleGeometry(0.045, 0.10, 6, 10), shoeMat);
    foot.rotation.x = Math.PI / 2;
    foot.position.set(0, -0.41, 0.045);
    knee.add(foot);

    return { hip, knee };
  }
  const legL = makeLeg(-1);
  const legR = makeLeg(1);

  // Spine & Chest
  const spine = new THREE.Group();
  spine.position.set(0, 0.06, 0);
  pelvis.add(spine);

  const waist = new THREE.Mesh(new THREE.CapsuleGeometry(0.11 * p.bulk, 0.16, 8, 14), topMat);
  waist.position.y = 0.14;
  waist.scale.set(1.16, 1.0, 0.88);
  spine.add(waist);

  const chest = new THREE.Group();
  chest.position.set(0, 0.25, 0);
  spine.add(chest);

  const torso = new THREE.Mesh(new THREE.CapsuleGeometry(0.135 * p.bulk, 0.18, 10, 16), topMat);
  torso.position.y = 0.12;
  torso.scale.set(1.24, 1.0, 0.86);
  chest.add(torso);

  // Optional cozy blanket wrap (used when safe/resting on sofa)
  const blanketMesh = new THREE.Mesh(
    new THREE.CylinderGeometry(0.17 * p.bulk, 0.21 * p.bulk, 0.42, 16, 1, false),
    mat(0x6c8762, 0.94, 0.0)
  );
  blanketMesh.position.set(0, 0.03, 0.01);
  blanketMesh.visible = false;
  chest.add(blanketMesh);

  // Optional backpack for walk scenes
  const bag = new THREE.Group();
  bag.position.set(0, 0.11, -0.16 * p.bulk);
  const bagPack = new THREE.Mesh(new THREE.BoxGeometry(0.24, 0.31, 0.13), mat(0x3a4f31, 0.88, 0.04));
  const bagFlap = new THREE.Mesh(new THREE.BoxGeometry(0.25, 0.09, 0.14), mat(0x2d3f26, 0.88, 0.04));
  bagFlap.position.set(0, 0.11, 0.005);
  bag.add(bagPack, bagFlap);
  bag.visible = false;
  chest.add(bag);

  // Arms
  function makeArm(side) {
    const shoulder = new THREE.Group();
    shoulder.position.set(side * 0.20 * p.bulk, 0.22, 0);
    chest.add(shoulder);

    const upper = new THREE.Mesh(new THREE.CapsuleGeometry(0.046 * p.bulk, 0.22, 6, 10), topMat);
    upper.position.y = -0.13;
    shoulder.add(upper);

    const elbow = new THREE.Group();
    elbow.position.set(0, -0.26, 0);
    shoulder.add(elbow);

    const forearm = new THREE.Mesh(new THREE.CapsuleGeometry(0.038 * p.bulk, 0.20, 6, 10), topMat);
    forearm.position.y = -0.12;
    elbow.add(forearm);

    const hand = new THREE.Group();
    hand.position.set(0, -0.24, 0);
    elbow.add(hand);

    const palm = new THREE.Mesh(new THREE.SphereGeometry(0.042, 10, 10), skinMat);
    palm.scale.set(0.9, 1.15, 0.75);
    hand.add(palm);

    return { shoulder, elbow, hand };
  }
  const armL = makeArm(-1);
  const armR = makeArm(1);

  // Phone prop in right hand
  const phone = new THREE.Group();
  phone.position.set(0, -0.02, 0.035);
  const phoneBody = new THREE.Mesh(new THREE.BoxGeometry(0.075, 0.14, 0.014), mat(0x161918, 0.35, 0.4));
  const phoneScreenMat = new THREE.MeshStandardMaterial({
    color: 0xa6e391,
    emissive: 0x76c964,
    emissiveIntensity: 1.6,
    roughness: 0.2,
  });
  const phoneScreen = new THREE.Mesh(new THREE.PlaneGeometry(0.064, 0.124), phoneScreenMat);
  phoneScreen.position.z = 0.008;
  const phoneGlow = new THREE.PointLight(0x88dc74, 0.0, 1.6);
  phoneGlow.position.set(0, 0, 0.06);
  phone.add(phoneBody, phoneScreen, phoneGlow);
  phone.visible = false;
  armR.hand.add(phone);

  // Mug prop (on left or right hand)
  const mug = new THREE.Group();
  mug.position.set(0, -0.04, 0.045);
  const mugCup = new THREE.Mesh(new THREE.CylinderGeometry(0.045, 0.04, 0.095, 14), mat(0xf4efe2, 0.35, 0.05));
  const teaTop = new THREE.Mesh(new THREE.CircleGeometry(0.04, 12), mat(0x8a5832, 0.2, 0.1));
  teaTop.rotation.x = -Math.PI / 2;
  teaTop.position.y = 0.044;
  mug.add(mugCup, teaTop);
  mug.visible = false;
  armL.hand.add(mug);

  // Neck & Head
  const neck = new THREE.Group();
  neck.position.set(0, 0.27, 0);
  chest.add(neck);

  const neckCyl = new THREE.Mesh(new THREE.CylinderGeometry(0.048, 0.054, 0.09, 10), skinMat);
  neckCyl.position.y = 0.03;
  neck.add(neckCyl);

  const head = new THREE.Group();
  head.position.set(0, 0.16, 0.01);
  neck.add(head);

  const skull = new THREE.Mesh(new THREE.SphereGeometry(0.145, 20, 18), skinMat);
  skull.scale.set(0.95, 1.07, 0.98);
  head.add(skull);

  const nose = new THREE.Mesh(new THREE.CapsuleGeometry(0.015, 0.024, 4, 8), skinMat);
  nose.position.set(0, -0.005, 0.142);
  nose.rotation.x = -0.25;
  head.add(nose);

  // Ears
  for (const s of [-1, 1]) {
    const ear = new THREE.Mesh(new THREE.SphereGeometry(0.026, 8, 8), skinMat);
    ear.scale.set(0.55, 1.0, 0.75);
    ear.position.set(s * 0.138, 0.0, -0.005);
    head.add(ear);
  }

  // Expressive Eyes + Blinking Eyelids + Brows
  function makeEye(side) {
    const eg = new THREE.Group();
    eg.position.set(side * 0.044, 0.018, 0.118);
    const sclera = new THREE.Mesh(new THREE.SphereGeometry(0.017, 10, 10), eyeWhiteMat);
    sclera.scale.set(1.0, 1.02, 0.55);
    const pupil = new THREE.Mesh(new THREE.SphereGeometry(0.0115, 10, 10), pupilMat);
    pupil.scale.set(1.0, 1.0, 0.65);
    pupil.position.set(0, 0, 0.008);
    const lid = new THREE.Mesh(new THREE.SphereGeometry(0.0185, 10, 8, 0, Math.PI * 2, 0, Math.PI * 0.55), skinMat);
    lid.scale.set(1.06, 0.25, 0.68);
    lid.position.set(0, 0.006, 0.002);
    eg.add(sclera, pupil, lid);
    head.add(eg);

    const brow = new THREE.Mesh(new THREE.CapsuleGeometry(0.006, 0.030, 4, 6), hairMat);
    brow.rotation.z = Math.PI / 2;
    brow.position.set(side * 0.044, 0.050, 0.126);
    head.add(brow);
    return { eg, pupil, lid, brow };
  }
  const eyeL = makeEye(-1);
  const eyeR = makeEye(1);

  const mouth = new THREE.Mesh(new THREE.CapsuleGeometry(0.007, 0.036, 4, 8), mouthMat);
  mouth.rotation.z = Math.PI / 2;
  mouth.position.set(0, -0.056, 0.132);
  head.add(mouth);

  // Sculpted Hair Variants
  const hairCap = new THREE.Mesh(
    new THREE.SphereGeometry(0.153, 18, 16, 0, Math.PI * 2, 0, Math.PI * 0.62),
    hairMat
  );
  hairCap.rotation.x = -0.18;
  hairCap.position.set(0, 0.022, -0.01);
  head.add(hairCap);

  if (p.hairStyle === 'shoulder' || p.hairStyle === 'bob' || p.hairStyle === 'long') {
    const hLen = p.hairStyle === 'long' ? 0.26 : p.hairStyle === 'shoulder' ? 0.20 : 0.13;
    const backHair = new THREE.Mesh(new THREE.CapsuleGeometry(0.125, hLen, 8, 12), hairMat);
    backHair.scale.set(1.12, 1.0, 0.62);
    backHair.position.set(0, -hLen * 0.42, -0.075);
    head.add(backHair);
    for (const s of [-1, 1]) {
      const strand = new THREE.Mesh(new THREE.CapsuleGeometry(0.035, hLen * 0.72, 6, 8), hairMat);
      strand.position.set(s * 0.125, -hLen * 0.35, -0.005);
      head.add(strand);
    }
  } else if (p.hairStyle === 'bun') {
    const bun = new THREE.Mesh(new THREE.SphereGeometry(0.068, 12, 12), hairMat);
    bun.position.set(0, 0.125, -0.125);
    head.add(bun);
  }

  // Headset for Priya on Support
  if (p.headset) {
    const bandMat = mat(0x202528, 0.4, 0.5);
    const band = new THREE.Mesh(new THREE.TorusGeometry(0.155, 0.010, 8, 20, Math.PI), bandMat);
    band.position.set(0, 0.03, 0);
    const cupL = new THREE.Mesh(new THREE.CylinderGeometry(0.034, 0.034, 0.024, 12), bandMat);
    cupL.rotation.z = Math.PI / 2;
    cupL.position.set(-0.155, 0.005, 0);
    const micBoom = new THREE.Mesh(new THREE.CylinderGeometry(0.004, 0.004, 0.13, 6), bandMat);
    micBoom.rotation.z = Math.PI / 2 - 0.3;
    micBoom.rotation.y = 0.55;
    micBoom.position.set(-0.105, -0.04, 0.075);
    head.add(band, cupL, micBoom);
  }

  addShadows(root);

  const state = {
    x: 0, y: 0, z: 0, rotY: 0,
    blinkTimer: 1.5 + Math.random() * 2.5,
    blinkVal: 0,
  };

  return {
    name, root, pelvis, spine, chest, neck, head,
    legL, legR, armL, armR, eyeL, eyeR, mouth,
    phone, phoneScreenMat, phoneGlow, mug, bag, blanketMesh,
    state,
  };
}

const MOODS = {
  calm:     { browY: 0.050, browZ: 0.0,  mouthS: 1.0,  mouthY: -0.054 },
  worried:  { browY: 0.054, browZ: 0.22, mouthS: 0.72, mouthY: -0.058 },
  sad:      { browY: 0.052, browZ: 0.30, mouthS: 0.68, mouthY: -0.060 },
  tense:    { browY: 0.044, browZ: -0.22,mouthS: 0.78, mouthY: -0.057 },
  angry:    { browY: 0.038, browZ: -0.38,mouthS: 0.90, mouthY: -0.058 },
  relieved: { browY: 0.056, browZ: 0.05, mouthS: 1.25, mouthY: -0.051 },
  happy:    { browY: 0.058, browZ: 0.06, mouthS: 1.40, mouthY: -0.049 },
};

export function poseCharacter(rig, spec, t, dt) {
  const act = spec.act || 'stand';
  const mood = MOODS[spec.mood || 'calm'] || MOODS.calm;
  const s = rig.state;

  // Position & facing
  const tx = spec.x ?? s.x;
  const ty = spec.y ?? 0;
  const tz = spec.z ?? s.z;
  const troty = spec.rotY ?? s.rotY;
  const kPos = spec.snap ? 60 : 5.5;
  s.x = damp(s.x, tx, kPos, dt);
  s.y = damp(s.y, ty, kPos, dt);
  s.z = damp(s.z, tz, kPos, dt);
  s.rotY = damp(s.rotY, troty, kPos, dt);

  rig.root.position.set(s.x, s.y, s.z);
  rig.root.rotation.y = s.rotY;

  // Props visibility & glow
  rig.phone.visible = !!spec.phone;
  if (spec.phoneColor) {
    rig.phoneScreenMat.color.setHex(spec.phoneColor);
    rig.phoneScreenMat.emissive.setHex(spec.phoneColor);
    rig.phoneGlow.color.setHex(spec.phoneColor);
  }
  rig.phoneGlow.intensity = spec.phone ? (spec.phoneGlow ?? 0.55) : 0.0;
  rig.mug.visible = !!spec.mug;
  rig.bag.visible = !!spec.bag;
  rig.blanketMesh.visible = !!spec.blanket;

  // Base breathing & natural idle micro-motion
  const breath = Math.sin(t * 1.9);
  const sway = Math.sin(t * 0.95);
  let pelvY = 0.84;
  let spineX = 0.02 + breath * 0.015;
  let spineY = sway * 0.03;
  let headX = spec.headX ?? breath * 0.02;
  let headY = spec.headY ?? Math.sin(t * 0.65) * 0.08;
  let hipLX = 0, kneeLX = 0, hipRX = 0, kneeRX = 0;
  let armLX = 0.08, armLZ = -0.10, elbLX = -0.20;
  let armRX = 0.08, armRZ = 0.10, elbRX = -0.20;

  if (act === 'sit' || act === 'sitListen') {
    pelvY = 0.54;
    hipLX = -1.42; kneeLX = 1.44;
    hipRX = -1.42; kneeRX = 1.44;
    spineX = act === 'sitListen' ? 0.10 : 0.05;
    armLX = -0.35; armLZ = -0.06; elbLX = -0.55;
    armRX = -0.35; armRZ = 0.06; elbRX = -0.55;
    if (act === 'sitListen') {
      headX += Math.sin(t * 2.2) * 0.04;
    }
  } else if (act === 'hunchPhone') {
    pelvY = spec.seated ? 0.54 : 0.84;
    if (spec.seated) { hipLX = -1.42; kneeLX = 1.44; hipRX = -1.42; kneeRX = 1.44; }
    spineX = 0.22 + breath * 0.02;
    headX = 0.28;
    // Periodically glance anxiously over shoulder/side
    const glance = Math.max(0, Math.sin(t * 0.55 - 0.6));
    headY = glance * (spec.glanceDir ?? 0.58);
    headX -= glance * 0.22;
    armRX = -0.95; armRZ = -0.22; elbRX = -1.10;
    armLX = -0.82; armLZ = 0.22; elbLX = -1.05;
  } else if (act === 'write' || act === 'type') {
    pelvY = 0.54;
    hipLX = -1.42; kneeLX = 1.44; hipRX = -1.42; kneeRX = 1.44;
    spineX = 0.18;
    headX = 0.30;
    const scrib = act === 'write' ? Math.sin(t * 7.0) * 0.07 : Math.sin(t * 10.0) * 0.04;
    armLX = -0.78; elbLX = -0.82 + (act === 'type' ? scrib : 0);
    armRX = -0.84 + scrib * 0.4; elbRX = -0.88 - scrib;
  } else if (act === 'walk' || act === 'jog' || act === 'pace') {
    const spd = act === 'jog' ? 9.2 : act === 'pace' ? 4.8 : 5.6;
    const ph = t * spd;
    const stride = act === 'jog' ? 0.78 : 0.52;
    pelvY = 0.84 + Math.abs(Math.sin(ph)) * (act === 'jog' ? 0.08 : 0.035);
    spineX = act === 'jog' ? 0.16 : 0.06;
    hipLX = Math.sin(ph) * stride;
    kneeLX = Math.max(0.05, -Math.sin(ph) * 0.72 + 0.15);
    hipRX = -Math.sin(ph) * stride;
    kneeRX = Math.max(0.05, Math.sin(ph) * 0.72 + 0.15);
    if (act === 'jog') {
      armLX = -Math.sin(ph) * 0.7 - 0.3; elbLX = -1.45;
      armRX = Math.sin(ph) * 0.7 - 0.3; elbRX = -1.45;
    } else if (spec.phone) {
      armLX = -Math.sin(ph) * 0.45; elbLX = -0.35;
      armRX = -0.75; elbRX = -0.92;
    } else {
      armLX = -Math.sin(ph) * 0.48; elbLX = -0.3;
      armRX = Math.sin(ph) * 0.48; elbRX = -0.3;
    }
  } else if (act === 'gestureTense') {
    pelvY = 0.84;
    spineX = 0.14 + Math.sin(t * 2.4) * 0.04;
    spineY = Math.sin(t * 1.4) * 0.12;
    headX = -0.06 + Math.sin(t * 3.1) * 0.05;
    armRX = -0.95 + Math.sin(t * 4.2) * 0.25;
    armRZ = 0.22;
    elbRX = -0.45 + Math.sin(t * 4.2) * 0.22;
    armLX = 0.12; armLZ = -0.18; elbLX = -0.55;
  } else if (act === 'phoneCall') {
    pelvY = spec.seated ? 0.54 : 0.84;
    if (spec.seated) { hipLX = -1.42; kneeLX = 1.44; hipRX = -1.42; kneeRX = 1.44; }
    headY = Math.sin(t * 1.1) * 0.08;
    headX = 0.04 + Math.sin(t * 2.8) * 0.04;
    armRX = -1.65; armRZ = 0.25; elbRX = -1.62;
    armLX = spec.seated ? -0.35 : 0.12; elbLX = -0.50;
  } else if (act === 'wave') {
    pelvY = spec.seated ? 0.54 : 0.84;
    if (spec.seated) { hipLX = -1.42; kneeLX = 1.44; hipRX = -1.42; kneeRX = 1.44; }
    armRX = -2.15 + Math.sin(t * 5.2) * 0.24; armRZ = 0.35; elbRX = -0.55 + Math.sin(t * 5.2) * 0.3;
  } else if (act === 'offerMug') {
    pelvY = spec.seated ? 0.54 : 0.84;
    if (spec.seated) { hipLX = -1.42; kneeLX = 1.44; hipRX = -1.42; kneeRX = 1.44; }
    armLX = -0.95; armLZ = 0.12; elbLX = -0.52;
  } else if (act === 'leanWall') {
    pelvY = 0.82;
    spineX = 0.08;
    headX = 0.22;
    hipLX = -0.12; kneeLX = 0.24;
    armLX = -0.55; armLZ = 0.22; elbLX = -1.15;
    armRX = -0.52; armRZ = -0.22; elbRX = -1.10;
  } else if (act === 'stretch') {
    pelvY = 0.84;
    const up = 0.5 + 0.5 * Math.sin(t * 1.3);
    armLX = -0.3 - up * 1.9; armLZ = -0.25; elbLX = -0.35;
    armRX = -0.3 - up * 1.9; armRZ = 0.25; elbRX = -0.35;
    spineX = -0.06 * up;
  }

  // Natural blinking
  s.blinkTimer -= dt;
  if (s.blinkTimer <= 0) {
    s.blinkVal = 1.0;
    s.blinkTimer = 2.8 + Math.random() * 3.2;
  }
  s.blinkVal = Math.max(0, s.blinkVal - dt * 7.5);
  const lidScaleY = 0.22 + Math.sin(Math.min(1, s.blinkVal) * Math.PI) * 1.45;

  const k = 7.5;
  rig.pelvis.position.y = damp(rig.pelvis.position.y, pelvY, k, dt);
  rig.spine.rotation.x = damp(rig.spine.rotation.x, spineX, k, dt);
  rig.spine.rotation.y = damp(rig.spine.rotation.y, spineY, k, dt);
  rig.head.rotation.x = damp(rig.head.rotation.x, headX, k, dt);
  rig.head.rotation.y = damp(rig.head.rotation.y, headY, k, dt);

  rig.legL.hip.rotation.x = damp(rig.legL.hip.rotation.x, hipLX, k, dt);
  rig.legL.knee.rotation.x = damp(rig.legL.knee.rotation.x, kneeLX, k, dt);
  rig.legR.hip.rotation.x = damp(rig.legR.hip.rotation.x, hipRX, k, dt);
  rig.legR.knee.rotation.x = damp(rig.legR.knee.rotation.x, kneeRX, k, dt);

  rig.armL.shoulder.rotation.x = damp(rig.armL.shoulder.rotation.x, armLX, k, dt);
  rig.armL.shoulder.rotation.z = damp(rig.armL.shoulder.rotation.z, armLZ, k, dt);
  rig.armL.elbow.rotation.x = damp(rig.armL.elbow.rotation.x, elbLX, k, dt);
  rig.armR.shoulder.rotation.x = damp(rig.armR.shoulder.rotation.x, armRX, k, dt);
  rig.armR.shoulder.rotation.z = damp(rig.armR.shoulder.rotation.z, armRZ, k, dt);
  rig.armR.elbow.rotation.x = damp(rig.armR.elbow.rotation.x, elbRX, k, dt);

  // Expressive face damping
  rig.eyeL.lid.scale.y = lidScaleY;
  rig.eyeR.lid.scale.y = lidScaleY;
  rig.eyeL.brow.position.y = damp(rig.eyeL.brow.position.y, mood.browY, k, dt);
  rig.eyeR.brow.position.y = damp(rig.eyeR.brow.position.y, mood.browY, k, dt);
  rig.eyeL.brow.rotation.z = damp(rig.eyeL.brow.rotation.z, Math.PI / 2 + mood.browZ, k, dt);
  rig.eyeR.brow.rotation.z = damp(rig.eyeR.brow.rotation.z, Math.PI / 2 - mood.browZ, k, dt);
  rig.mouth.scale.y = damp(rig.mouth.scale.y, mood.mouthS, k, dt);
  rig.mouth.position.y = damp(rig.mouth.position.y, mood.mouthY, k, dt);
}

/**
 * 3D Olive Protective Shield Barrier using the genuine /brand/olive.svg medallion texture.
 */
export function createOliveShield() {
  const group = new THREE.Group();

  // Translucent curved shield veil between left Noor zone and center/right
  const arcGeo = new THREE.CylinderGeometry(2.55, 2.75, 2.95, 36, 1, true, -0.78, 1.56);
  const arcMat = new THREE.MeshBasicMaterial({
    color: 0x87cc74,
    transparent: true,
    opacity: 0.0,
    side: THREE.DoubleSide,
    depthWrite: false,
    blending: THREE.AdditiveBlending,
  });
  const arc = new THREE.Mesh(arcGeo, arcMat);
  arc.position.set(0, 1.48, 0);
  group.add(arc);

  // Glowing vertical protective rib lines along the curve
  const ribMat = new THREE.MeshBasicMaterial({
    color: 0xc9e8a8,
    transparent: true,
    opacity: 0.0,
    blending: THREE.AdditiveBlending,
    depthWrite: false,
  });
  const ribs = [];
  for (let i = 0; i < 3; i++) {
    const ring = new THREE.Mesh(new THREE.TorusGeometry(2.62, 0.016, 8, 40, 1.56), ribMat);
    ring.rotation.x = Math.PI / 2;
    ring.rotation.z = -0.78 + Math.PI / 2;
    ring.position.y = 0.55 + i * 0.92;
    group.add(ring);
    ribs.push(ring);
  }

  // Genuine Olive SVG Medallion Crest (rasterized cleanly onto 2D Canvas for reliable WebGL texture upload)
  const logoCanvas = document.createElement('canvas');
  logoCanvas.width = 256; logoCanvas.height = 256;
  const lctx = logoCanvas.getContext('2d');
  const tex = new THREE.CanvasTexture(logoCanvas);
  tex.colorSpace = THREE.SRGBColorSpace;
  const img = new Image();
  img.onload = () => {
    lctx.clearRect(0, 0, 256, 256);
    lctx.fillStyle = '#eef4e7';
    lctx.beginPath();
    lctx.arc(128, 128, 122, 0, Math.PI * 2);
    lctx.fill();
    lctx.drawImage(img, 24, 24, 208, 208);
    tex.needsUpdate = true;
  };
  img.src = '/brand/olive.svg';

  const badgeGroup = new THREE.Group();
  badgeGroup.position.set(0.0, 2.32, 0.35);
  const discBg = new THREE.Mesh(
    new THREE.CircleGeometry(0.28, 32),
    new THREE.MeshBasicMaterial({ color: 0x1b2d18, transparent: true, opacity: 0.0, side: THREE.DoubleSide })
  );
  const discRing = new THREE.Mesh(
    new THREE.RingGeometry(0.27, 0.31, 32),
    new THREE.MeshBasicMaterial({ color: 0xc9e29a, transparent: true, opacity: 0.0, side: THREE.DoubleSide })
  );
  discRing.position.z = 0.004;
  const oliveLogo = new THREE.Mesh(
    new THREE.CircleGeometry(0.24, 32),
    new THREE.MeshBasicMaterial({ map: tex, transparent: true, opacity: 0.0, side: THREE.DoubleSide })
  );
  oliveLogo.position.z = 0.008;
  badgeGroup.add(discBg, discRing, oliveLogo);
  group.add(badgeGroup);

  // Beacon upward energy beam for emergency_hold cue
  const beamMat = new THREE.MeshBasicMaterial({
    color: 0xa4ef8e,
    transparent: true,
    opacity: 0.0,
    blending: THREE.AdditiveBlending,
    depthWrite: false,
  });
  const beam = new THREE.Mesh(new THREE.CylinderGeometry(0.18, 1.15, 7.0, 20, 1, true), beamMat);
  beam.position.set(-0.6, 3.5, 0);
  group.add(beam);

  // Rising luminous emerald dust motes inside the barrier
  const moteCount = 26;
  const motePos = new Float32Array(moteCount * 3);
  const moteSeeds = [];
  for (let i = 0; i < moteCount; i++) {
    const a = (Math.random() - 0.5) * 1.4;
    const r = 2.4 + Math.random() * 0.4;
    motePos[i * 3] = Math.cos(a) * r;
    motePos[i * 3 + 1] = Math.random() * 2.8;
    motePos[i * 3 + 2] = Math.sin(a) * r;
    moteSeeds.push({ a, r, spd: 0.25 + Math.random() * 0.45, ph: Math.random() * 6.28 });
  }
  const moteGeo = new THREE.BufferGeometry();
  moteGeo.setAttribute('position', new THREE.BufferAttribute(motePos, 3));
  const moteMat = new THREE.PointsMaterial({
    color: 0xd4f2b6,
    size: 0.08,
    transparent: true,
    opacity: 0.0,
    blending: THREE.AdditiveBlending,
    depthWrite: false,
  });
  const motes = new THREE.Points(moteGeo, moteMat);
  group.add(motes);

  const shieldLight = new THREE.PointLight(0x88dc74, 0.0, 7.0);
  shieldLight.position.set(0.3, 1.6, 0.3);
  group.add(shieldLight);

  let mode = 'calm';
  let curOp = 0.0;
  let beaconPulse = 0.0;

  return {
    group,
    setState(nextMode, x = -2.35, z = 0.2, rotY = 0.0) {
      mode = nextMode;
      group.position.set(x, 0, z);
      group.rotation.y = rotY;
    },
    triggerBeacon() {
      beaconPulse = 1.0;
      mode = 'beacon';
    },
    update(t, dt) {
      const targetOp = mode === 'off' ? 0.0 : mode === 'calm' ? 0.14 : mode === 'strong' ? 0.26 : 0.42;
      curOp = damp(curOp, targetOp, 3.8, dt);
      beaconPulse = Math.max(0, beaconPulse - dt * 0.35);

      const breathe = 0.85 + 0.15 * Math.sin(t * 2.4);
      arcMat.opacity = curOp * breathe;
      ribMat.opacity = curOp * 1.85 * breathe;

      const badgeAlpha = mode === 'off' ? 0.0 : Math.min(0.95, curOp * 3.8);
      discBg.material.opacity = badgeAlpha * 0.82;
      discRing.material.opacity = badgeAlpha;
      oliveLogo.material.opacity = badgeAlpha;
      badgeGroup.position.y = 2.32 + Math.sin(t * 1.9) * 0.06;

      moteMat.opacity = curOp * 2.6;
      shieldLight.intensity = curOp * 6.5 + beaconPulse * 2.5;
      beamMat.opacity = (mode === 'beacon' ? 0.22 : 0.0) + beaconPulse * 0.36;

      for (let i = 0; i < ribs.length; i++) {
        ribs[i].scale.setScalar(1.0 + Math.sin(t * 2.0 + i * 1.2) * 0.018);
      }
      const attr = moteGeo.attributes.position;
      for (let i = 0; i < moteCount; i++) {
        const ms = moteSeeds[i];
        let y = (attr.getY(i) + dt * ms.spd) % 2.95;
        attr.setY(i, y);
        attr.setX(i, Math.cos(ms.a + Math.sin(t + ms.ph) * 0.08) * ms.r);
      }
      attr.needsUpdate = true;
    },
  };
}
