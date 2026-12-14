// Olive presentation bridge: scrcpy-server (v3.3.3) -> WebSocket (H.264) + control input.
import http from 'node:http';
import net from 'node:net';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { spawn, execFile } from 'node:child_process';
import { randomBytes } from 'node:crypto';
import { WebSocketServer } from 'ws';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '..');
const JAR = path.join(__dirname, 'vendor', 'scrcpy-server.jar');
const SCRCPY_VERSION = '3.3.3';
const PORT = Number(process.env.PORT || 8787);
const HOST = '127.0.0.1';
const MAX_SIZE = Number(process.env.MAX_SIZE || 1440);
const BIT_RATE = Number(process.env.BIT_RATE || 8_000_000);
const MAX_FPS = Number(process.env.MAX_FPS || 60);
const log = (...a) => console.log(new Date().toISOString().slice(11, 23), ...a);

// ---------- adb helpers ----------
const adb = (args, opts = {}) => new Promise((res, rej) =>
  execFile('adb', args, { maxBuffer: 1 << 24, ...opts }, (e, so, se) => e ? rej(new Error(se || e.message)) : res(so)));

async function listDevices() {
  const out = await adb(['devices', '-l']);
  return out.split(/\r?\n/).slice(1).filter((l) => l.trim() && !l.startsWith('*')).map((l) => {
    const [serial, state, ...rest] = l.trim().split(/\s+/);
    const info = rest.join(' ');
    const model = (info.match(/model:(\S+)/) || [])[1] || null;
    return { serial, state, model, info };
  });
}
const pickDevice = (devs) => {
  const ok = devs.filter((d) => d.state === 'device');
  return (process.env.DEVICE && ok.find((d) => d.serial === process.env.DEVICE)) || ok[0] || null;
};
// Remove adb forwards created by a previous bridge run (ours always target localabstract:scrcpy_*).
async function cleanStaleForwards() {
  try {
    const out = await adb(['forward', '--list']);
    for (const l of out.split(/\r?\n/).filter(Boolean)) {
      const [serial, local, remote] = l.trim().split(/\s+/);
      if (remote && remote.startsWith('localabstract:scrcpy_')) { await adb(['-s', serial, 'forward', '--remove', local]).catch(() => {}); log('removed stale forward', serial, local); }
    }
  } catch {}
}

// ---------- H.264 SPS parsing ----------
function parseSps(buf) {
  // buf: Annex B config containing SPS (nal type 7). Returns {profile, compat, level, width, height}
  let i = 0, start = -1;
  for (; i + 4 < buf.length; i++) {
    if (buf[i] === 0 && buf[i + 1] === 0 && (buf[i + 2] === 1 || (buf[i + 2] === 0 && buf[i + 3] === 1))) {
      const s = i + (buf[i + 2] === 1 ? 3 : 4);
      if ((buf[s] & 0x1f) === 7) { start = s; break; }
    }
  }
  if (start < 0) return null;
  let end = buf.length;
  for (let j = start; j + 3 < buf.length; j++) if (buf[j] === 0 && buf[j + 1] === 0 && (buf[j + 2] === 1 || buf[j + 2] === 0)) { end = j; break; }
  const rbsp = [];
  for (let j = start + 1; j < end; j++) {
    if (j >= start + 3 && buf[j] === 3 && buf[j - 1] === 0 && buf[j - 2] === 0) continue;
    rbsp.push(buf[j]);
  }
  let pos = 0;
  const bit = () => { const b = (rbsp[pos >> 3] >> (7 - (pos & 7))) & 1; pos++; return b; };
  const bits = (n) => { let v = 0; for (let k = 0; k < n; k++) v = (v << 1) | bit(); return v >>> 0; };
  const ue = () => { let z = 0; while (bit() === 0 && z < 32) z++; return z ? (2 ** z - 1) + bits(z) : 0; };
  const se = () => { const k = ue(); return k & 1 ? (k + 1) / 2 : -k / 2; };
  const profile = rbsp[0], compat = rbsp[1], level = rbsp[2];
  pos = 24; ue();
  let chroma = 1;
  if ([100, 110, 122, 244, 44, 83, 86, 118, 128, 138, 139, 134, 135].includes(profile)) {
    chroma = ue(); if (chroma === 3) bit(); ue(); ue(); bit();
    if (bit()) for (let k = 0; k < (chroma !== 3 ? 8 : 12); k++) if (bit()) { let last = 8, next = 8; for (let m = 0; m < (k < 6 ? 16 : 64); m++) { if (next) next = (last + se() + 256) % 256; last = next || last; } }
  }
  ue(); const poc = ue();
  if (poc === 0) ue(); else if (poc === 1) { bit(); se(); se(); const n = ue(); for (let k = 0; k < n; k++) se(); }
  ue(); bit();
  const wMbs = ue() + 1, hMap = ue() + 1, frameMbsOnly = bit();
  if (!frameMbsOnly) bit();
  bit();
  let cl = 0, cr = 0, ct = 0, cb = 0;
  if (bit()) { cl = ue(); cr = ue(); ct = ue(); cb = ue(); }
  const cux = chroma === 0 ? 1 : (chroma === 3 ? 1 : 2), cuy = (chroma === 1 ? 2 : 1) * (2 - frameMbsOnly);
  const width = wMbs * 16 - (cl + cr) * cux;
  const height = (2 - frameMbsOnly) * hMap * 16 - (ct + cb) * cuy;
  return { profile, compat, level, width, height };
}
const hex2 = (n) => n.toString(16).padStart(2, '0');

// ---------- scrcpy session ----------
class Session {
  constructor(serial) {
    this.serial = serial; this.state = 'idle'; this.stopped = false;
    this.video = null; this.control = null; this.proc = null; this.port = 0;
    this.meta = null; this.config = null; this.lastKey = null;
    this.clients = new Set(); this.error = null; this.startedAt = 0; this.frames = 0;
    this.retry = null; this.scidHex = ''; this.model = null;
  }
  status(extra = {}) { return { type: 'status', state: this.state, serial: this.serial, model: this.model, ...extra }; }
  async start() {
    if (this.stopped) return;
    this.state = 'starting'; this.error = null; this.broadcastText(this.status());
    try {
      this.model = (await listDevices().catch(() => [])).find((d) => d.serial === this.serial)?.model ?? this.model;
      const scid = randomBytes(4).readUInt32BE() & 0x7fffffff;
      const scidHex = this.scidHex = scid.toString(16).padStart(8, '0');
      await adb(['-s', this.serial, 'push', JAR, '/data/local/tmp/scrcpy-server.jar']);
      const out = await adb(['-s', this.serial, 'forward', 'tcp:0', `localabstract:scrcpy_${scidHex}`]);
      this.port = Number(out.trim());
      const args = ['-s', this.serial, 'shell',
        'CLASSPATH=/data/local/tmp/scrcpy-server.jar', 'app_process', '/', 'com.genymobile.scrcpy.Server', SCRCPY_VERSION,
        `scid=${scidHex}`, 'log_level=info', 'audio=false', 'control=true', 'tunnel_forward=true', 'video_codec=h264',
        `max_size=${MAX_SIZE}`, `video_bit_rate=${BIT_RATE}`, `max_fps=${MAX_FPS}`, 'clipboard_autosync=false',
        'video_codec_options=i-frame-interval:int=2', 'cleanup=true'];
      this.proc = spawn('adb', args, { stdio: ['ignore', 'pipe', 'pipe'] });
      const proc = this.proc;
      const onOut = (d) => d.toString().split(/\r?\n/).filter(Boolean).forEach((l) => log('[scrcpy]', l));
      proc.stdout.on('data', onOut); proc.stderr.on('data', onOut);
      proc.on('exit', (c) => { log('scrcpy server exited', c); if (this.proc === proc) this.fail('server exited'); });
      this.video = await this.connect(true);
      this.control = await this.connect(false);
      this.readVideo();
      this.control.on('data', () => {}); // drain device messages
      this.control.on('close', () => this.fail('control closed'));
      this.control.on('error', () => {});
      this.state = 'running'; this.startedAt = Date.now();
      this.broadcastText(this.status());
      log('session running', this.serial, 'port', this.port);
    } catch (e) { this.fail(e.message); }
  }
  connect(first) {
    return new Promise((resolve, reject) => {
      const deadline = Date.now() + 15000;
      const attempt = () => {
        if (this.stopped) return reject(new Error('stopped'));
        const s = net.connect(this.port, '127.0.0.1');
        s.setNoDelay(true);
        let done = false;
        const retry = () => { if (done) return; done = true; s.destroy(); if (Date.now() > deadline) reject(new Error('connect timeout')); else setTimeout(attempt, 150); };
        if (first) {
          s.once('data', (d) => { if (done) return; done = true; s.removeAllListeners('error'); s.removeAllListeners('close'); s.pause(); if (d.length > 1) s.unshift(d.subarray(1)); resolve(s); });
          s.on('error', retry); s.on('close', retry);
        } else {
          s.once('connect', () => {
            // wait briefly to see if the server closes it (not ready yet)
            const t = setTimeout(() => { if (done) return; done = true; s.removeAllListeners('close'); resolve(s); }, 300);
            s.once('close', () => { clearTimeout(t); retry(); });
          });
          s.on('error', retry);
        }
      };
      attempt();
    });
  }
  readVideo() {
    let buf = Buffer.alloc(0), stage = 'dev'; let need = 64; let hdr = null;
    const s = this.video;
    const step = () => {
      for (;;) {
        if (buf.length < need) return;
        const chunk = buf.subarray(0, need); buf = buf.subarray(need);
        if (stage === 'dev') { this.deviceName = chunk.toString('utf8').replace(/\0+$/, ''); stage = 'codec'; need = 12; }
        else if (stage === 'codec') { this.codecId = chunk.readUInt32BE(0); this.hdrW = chunk.readUInt32BE(4); this.hdrH = chunk.readUInt32BE(8); stage = 'fhdr'; need = 12; }
        else if (stage === 'fhdr') { const v = chunk.readBigUInt64BE(0); hdr = { config: !!(v >> 63n), key: !!((v >> 62n) & 1n), pts: Number(v & ((1n << 62n) - 1n)), size: chunk.readUInt32BE(8) }; stage = 'frame'; need = hdr.size; if (need === 0) { stage = 'fhdr'; need = 12; } }
        else { this.onPacket(hdr, Buffer.from(chunk)); stage = 'fhdr'; need = 12; }
      }
    };
    s.on('data', (d) => { buf = buf.length ? Buffer.concat([buf, d]) : d; step(); });
    s.on('close', () => this.fail('video closed')); s.on('error', () => {});
    s.resume();
  }
  onPacket(h, data) {
    if (h.config) {
      this.config = data;
      const sps = parseSps(data);
      if (sps) {
        const meta = { type: 'meta', codec: 'h264', codecString: `avc1.${hex2(sps.profile)}${hex2(sps.compat)}${hex2(sps.level)}`, width: sps.width, height: sps.height, device: this.deviceName, serial: this.serial, model: this.model };
        this.meta = meta; log('meta', meta.codecString, meta.width + 'x' + meta.height);
        this.broadcastText(meta);
      }
      return;
    }
    if (!this.config) return;
    let payload = data;
    if (h.key) payload = Buffer.concat([this.config, data]);
    const out = Buffer.allocUnsafe(9 + payload.length);
    out[0] = h.key ? 2 : 3; out.writeDoubleBE(h.pts, 1); payload.copy(out, 9);
    this.frames++;
    // GOP cache: last keyframe + following deltas, replayed to late joiners so a static screen shows instantly.
    if (h.key) { this.gop = [out]; this.gopBytes = out.length; }
    else if (this.gop) { this.gop.push(out); this.gopBytes += out.length; if (this.gopBytes > 24_000_000) { this.gop = null; this.requestKeyframe(); } }
    for (const c of this.clients) {
      if (c.ws.readyState !== 1) continue;
      if (!c.synced) { if (!h.key) continue; c.synced = true; }
      if (c.ws.bufferedAmount > 4_000_000 && !h.key) { c.synced = false; this.requestKeyframe(); continue; } // slow client: drop until next key
      c.ws.send(out, { binary: true });
    }
  }
  broadcastText(obj) { const s = JSON.stringify(obj); for (const c of this.clients) if (c.ws.readyState === 1) c.ws.send(s); }
  addClient(ws) {
    const c = { ws, synced: false }; this.clients.add(c);
    if (this.meta) ws.send(JSON.stringify(this.meta));
    ws.send(JSON.stringify(this.status()));
    if (this.meta && this.gop?.length) { for (const f of this.gop) ws.send(f, { binary: true }); c.synced = true; }
    else this.requestKeyframe();
    ws.on('close', () => this.clients.delete(c));
  }
  send(buf) { if (this.control && !this.control.destroyed) this.control.write(buf); }
  requestKeyframe() { this.send(Buffer.from([17])); }
  fail(msg) {
    if (this.state === 'failed' || this.stopped) return;
    this.state = 'failed'; this.error = msg; log('session failed:', msg);
    this.cleanup();
    this.broadcastText(this.status({ error: msg }));
    this.retry = setTimeout(() => this.recover(), 2000);
  }
  // Poll adb every 2 s; restart once our device is back in 'device' state.
  async recover() {
    if (this.stopped) return;
    let present = false;
    try { present = (await listDevices()).some((d) => d.serial === this.serial && d.state === 'device'); } catch {}
    if (this.stopped) return;
    if (present) { this.state = 'idle'; return this.start(); }
    if (this.state !== 'waiting-for-device') log('waiting for device', this.serial);
    this.state = 'waiting-for-device'; this.broadcastText(this.status());
    this.retry = setTimeout(() => this.recover(), 2000);
  }
  // Kill the device-side process of this session only (pattern bracket trick avoids matching pkill's own shell).
  killRemote() {
    if (!this.scidHex) return Promise.resolve();
    const h = this.scidHex, pat = `scid=${h.slice(0, -1)}[${h.slice(-1)}]`;
    return adb(['-s', this.serial, 'shell', `pkill -f '${pat}'`], { timeout: 4000 }).catch(() => {});
  }
  cleanup() {
    for (const s of [this.video, this.control]) try { s?.destroy(); } catch {}
    this.video = this.control = null; this.config = null; this.gop = null;
    const p = this.proc; this.proc = null; try { p?.kill(); } catch {}
    const port = this.port; this.port = 0;
    this.cleanupP = port ? adb(['-s', this.serial, 'forward', '--remove', `tcp:${port}`]).catch(() => {}) : Promise.resolve();
  }
  async stop() {
    this.stopped = true; clearTimeout(this.retry); this.cleanup();
    for (const c of this.clients) c.ws.close(); this.clients.clear();
    await Promise.all([this.cleanupP, this.killRemote()]);
  }

  // ---- input -> scrcpy control messages ----
  touch(action, id, x, y) {
    if (!this.meta) return;
    const { width: w, height: h } = this.meta;
    const b = Buffer.alloc(32);
    b[0] = 2; b[1] = action; b.writeBigInt64BE(BigInt(id), 2);
    b.writeInt32BE(Math.round(Math.min(Math.max(x, 0), 1) * (w - 1)), 10);
    b.writeInt32BE(Math.round(Math.min(Math.max(y, 0), 1) * (h - 1)), 14);
    b.writeUInt16BE(w, 18); b.writeUInt16BE(h, 20);
    b.writeUInt16BE(action === 1 ? 0 : 0xffff, 22);
    b.writeInt32BE(0, 24); b.writeInt32BE(action === 1 ? 0 : 1, 28);
    this.send(b);
  }
  scroll(x, y, dx, dy) {
    if (!this.meta) return;
    const { width: w, height: h } = this.meta;
    const b = Buffer.alloc(21); b[0] = 3;
    b.writeInt32BE(Math.round(x * (w - 1)), 1); b.writeInt32BE(Math.round(y * (h - 1)), 5);
    b.writeUInt16BE(w, 9); b.writeUInt16BE(h, 11);
    const fp = (v) => Math.round(Math.max(-1, Math.min(1, v / 16)) * 32767);
    b.writeInt16BE(fp(dx), 13); b.writeInt16BE(fp(dy), 15); b.writeInt32BE(0, 17);
    this.send(b);
  }
  key(keycode, action, meta = 0) { const b = Buffer.alloc(14); b[0] = 0; b[1] = action; b.writeInt32BE(keycode, 2); b.writeInt32BE(0, 6); b.writeInt32BE(meta, 10); this.send(b); }
  keyPress(code) { this.key(code, 0); this.key(code, 1); }
  text(s) { const t = Buffer.from(String(s).slice(0, 300), 'utf8'); const b = Buffer.alloc(5 + t.length); b[0] = 1; b.writeUInt32BE(t.length, 1); t.copy(b, 5); this.send(b); }
  handle(m) {
    switch (m.t) {
      case 'touch': this.touch({ down: 0, up: 1, move: 2 }[m.action] ?? 2, m.pointerId ?? 0, m.x, m.y); break;
      case 'scroll': this.scroll(m.x ?? 0.5, m.y ?? 0.5, m.dx || 0, m.dy || 0); break;
      case 'key': this.key(m.keycode | 0, m.action === 'up' ? 1 : 0, m.meta | 0); break;
      case 'text': this.text(m.text); break;
      case 'back': this.send(Buffer.from([4, 0])); this.send(Buffer.from([4, 1])); break;
      case 'home': this.keyPress(3); break;
      case 'recents': this.keyPress(187); break;
      case 'rotate': this.send(Buffer.from([11])); break;
      case 'keyframe': this.requestKeyframe(); break;
    }
  }
}

// ---------- server ----------
// Multi-device: one Session per adb serial, started lazily on the first client for that serial.
const sessions = new Map();
let preferred = null; // serial set by /api/connect; used when a client gives no serial
const SERIAL_RE = /^[\w.:\-]{1,64}$/;
async function defaultSerial() {
  const devs = await listDevices();
  if (preferred && devs.some((d) => d.serial === preferred && d.state === 'device')) return preferred;
  return pickDevice(devs)?.serial ?? null;
}
async function getSession(serial) {
  const cur = sessions.get(serial);
  if (cur && !cur.stopped) return cur;
  const s = new Session(serial); sessions.set(serial, s); s.start(); return s;
}
// Resolve a client's serial param (or default) to a session; null if no such attached device.
async function sessionFor(serial) {
  if (!serial) serial = await defaultSerial();
  if (!serial || !SERIAL_RE.test(serial)) return null;
  if (!sessions.has(serial) && !(await listDevices()).some((d) => d.serial === serial && d.state === 'device')) return null;
  return getSession(serial);
}
// Poll every 2 s so a late-started emulator becomes the default session.
async function autoPick() {
  try { const d = await defaultSerial(); if (d && !sessions.has(d)) await getSession(d); } catch {}
}
const firstSession = () => (preferred && sessions.get(preferred)) || [...sessions.values()][0] || null;

const DIST = path.join(ROOT, 'dist');
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.mjs': 'text/javascript', '.css': 'text/css', '.json': 'application/json', '.svg': 'image/svg+xml', '.png': 'image/png', '.jpg': 'image/jpeg', '.webp': 'image/webp', '.ico': 'image/x-icon', '.woff2': 'font/woff2', '.woff': 'font/woff', '.mp4': 'video/mp4', '.webm': 'video/webm', '.map': 'application/json' };
const originOk = (o) => !o || /^https?:\/\/(localhost|127\.0\.0\.1)(:\d+)?$/.test(o);
const json = (res, obj, code = 200) => { res.writeHead(code, { 'content-type': 'application/json', 'cache-control': 'no-store' }); res.end(JSON.stringify(obj)); };
const stripPrefix = (p) => p.replace(/^\/bridge(?=\/|$)/, '') || '/';

async function preflight() {
  let ver = null, devices = [];
  try { ver = (await adb(['version'])).split(/\r?\n/)[0].replace(/^Android Debug Bridge version\s*/, '') || null; devices = await listDevices(); } catch {}
  let webPortal = false;
  try { await fetch('http://127.0.0.1:5173', { method: 'HEAD', signal: AbortSignal.timeout(800) }); webPortal = true; } catch {}
  return {
    adb: ver, devices: devices.map(({ serial, state, model }) => ({ serial, state, model })),
    selected: firstSession()?.serial ?? null, jarPresent: fs.existsSync(JAR), session: firstSession()?.state ?? 'none', sessions: [...sessions.values()].map((x) => ({ serial: x.serial, state: x.state, clients: x.clients.size })), webPortal,
  };
}

const server = http.createServer(async (req, res) => {
  if (!originOk(req.headers.origin)) { res.writeHead(403); return res.end(); }
  const u = new URL(req.url, `http://${HOST}`);
  const pn = stripPrefix(u.pathname);
  try {
    if (pn === '/api/devices') return json(res, (await listDevices()).map(({ serial, model, state }) => ({ serial, model, state, session: sessions.get(serial)?.state ?? 'none' })));
    if (pn === '/api/preflight') return json(res, await preflight());
    if (pn === '/api/status') {
      const q = u.searchParams.get('serial'); const session = q ? sessions.get(q) : firstSession();
      return json(res, { state: session?.state ?? 'none', serial: session?.serial, model: session?.model, error: session?.error, meta: session?.meta, clients: session?.clients.size ?? 0, frames: session?.frames ?? 0, sessions: [...sessions.keys()] });
    }
    if (pn === '/api/connect') {
      let serial = u.searchParams.get('serial');
      if (!serial) serial = await defaultSerial();
      if (!serial || !SERIAL_RE.test(serial)) return json(res, { error: 'no device' }, 404);
      preferred = serial; // becomes the default for clients without ?serial=
      const s = await getSession(serial); return json(res, { ok: true, serial, model: s.model });
    }
    if (pn.startsWith('/api/')) return json(res, { error: 'unknown endpoint' }, 404);
    // static: dist/ when built, else presentation/ root
    const root = fs.existsSync(path.join(DIST, 'index.html')) ? DIST : ROOT;
    let rel = decodeURIComponent(pn); if (rel === '/') rel = '/index.html';
    const p = path.normalize(path.join(root, rel));
    if (!p.startsWith(root + path.sep) || p.includes('node_modules') || p.startsWith(__dirname)) { res.writeHead(403); return res.end(); }
    fs.readFile(p, (e, d) => { if (e) { res.writeHead(404); return res.end('not found'); } res.writeHead(200, { 'content-type': MIME[path.extname(p).toLowerCase()] || 'application/octet-stream', 'cache-control': 'no-store' }); res.end(d); });
  } catch (e) { json(res, { error: e.message }, 500); }
});

const wss = new WebSocketServer({ noServer: true, perMessageDeflate: false });
server.on('upgrade', (req, sock, head) => {
  if (!originOk(req.headers.origin)) { sock.destroy(); return; }
  const url = new URL(req.url, `http://${HOST}`);
  const p = stripPrefix(url.pathname);
  if (p !== '/video' && p !== '/control') { sock.destroy(); return; }
  const want = url.searchParams.get('serial');
  wss.handleUpgrade(req, sock, head, async (ws) => {
    ws.on('error', () => {});
    let session = null, ready = false; const early = [];
    const onMsg = (d) => { try { session?.handle(JSON.parse(d.toString())); } catch {} };
    ws.on('message', (d) => { if (p !== '/control') return; if (ready) onMsg(d); else early.push(d); });
    try { session = await sessionFor(want); } catch {}
    ready = true;
    if (!session) { ws.send(JSON.stringify({ type: 'status', state: 'no-device', serial: want })); return; }
    if (p === '/video') session.addClient(ws);
    for (const d of early) onMsg(d);
  });
});

let shuttingDown = false;
async function shutdown() {
  if (shuttingDown) return; shuttingDown = true; log('shutting down');
  clearInterval(pollTimer);
  const all = [...sessions.values()]; sessions.clear();
  await Promise.race([Promise.all(all.map((x) => x.stop())), new Promise((r) => setTimeout(r, 5000))]);
  await cleanStaleForwards();
  process.exit(0);
}
process.on('SIGINT', shutdown); process.on('SIGTERM', shutdown);

let pollTimer;
(async () => {
  await cleanStaleForwards();
  server.listen(PORT, HOST, () => log(`bridge on http://${HOST}:${PORT} (static: ${fs.existsSync(path.join(DIST, 'index.html')) ? 'dist/' : 'presentation/'})`));
  pollTimer = setInterval(autoPick, 2000);
  autoPick();
})();
