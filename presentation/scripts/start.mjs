// Cross-platform presentation launcher: checks, optional build, bridge, open browser.
import { execFileSync, spawn } from 'node:child_process';
import { existsSync, readdirSync } from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const args = new Set(process.argv.slice(2));
const PORT = process.env.PORT || 8787;
const win = process.platform === 'win32';
const run = (cmd, a, o = {}) => execFileSync(cmd, a, { encoding: 'utf8', stdio: ['ignore', 'pipe', 'pipe'], timeout: 15000, ...o });

const major = Number(process.versions.node.split('.')[0]);
if (major < 18) { console.error(`Node 18+ required (found ${process.versions.node}).`); process.exit(1); }
console.log(`node ${process.versions.node}`);

let hasAdb = false;
try { console.log(run('adb', ['version']).split(/\r?\n/)[0]); hasAdb = true; }
catch { console.warn('WARNING: adb not found on PATH. Install Android platform-tools; running in fallback (no live device) mode.'); }

if (hasAdb) {
  let devs = [];
  try { devs = run('adb', ['devices', '-l']).split(/\r?\n/).slice(1).filter((l) => /\sdevice\b/.test(l)); } catch {}
  if (devs.length) devs.forEach((d) => console.log('device:', d.trim().replace(/\s+/g, ' ')));
  else {
    console.warn('No Android device/emulator online. Continuing in fallback mode; the bridge will connect when one appears.');
    const exe = win ? 'emulator.exe' : 'emulator';
    const sdk = process.env.ANDROID_HOME || process.env.ANDROID_SDK_ROOT || (process.env.LOCALAPPDATA && path.join(process.env.LOCALAPPDATA, 'Android', 'Sdk'));
    const cands = ['emulator', sdk && path.join(sdk, 'emulator', exe)].filter(Boolean);
    let avds = null, used = null;
    for (const c of cands) { try { avds = run(c, ['-list-avds']).split(/\r?\n/).filter((l) => l.trim() && !l.startsWith('INFO')); used = c; break; } catch {} }
    if (avds?.length) console.warn(`Start one with:  "${used}" -avd ${avds[0]}   (available: ${avds.join(', ')})`);
    else console.warn('Start an emulator from Android Studio Device Manager, or plug in a USB device with debugging enabled.');
  }
}

const dist = path.join(ROOT, 'dist', 'index.html');
if (args.has('--build') || !existsSync(dist)) {
  console.log('building (vite build)...');
  const r = spawn(win ? 'npx.cmd' : 'npx', ['vite', 'build'], { cwd: ROOT, stdio: 'inherit', shell: win });
  const code = await new Promise((res) => r.on('exit', res));
  if (code !== 0) console.warn('vite build failed; the bridge will serve the source folder instead.');
}

const bridge = spawn(process.execPath, [path.join(ROOT, 'bridge', 'server.js')], { cwd: ROOT, stdio: 'inherit' });
const stop = () => { bridge.kill('SIGINT'); setTimeout(() => process.exit(0), 6000).unref(); };
process.on('SIGINT', stop); process.on('SIGTERM', stop);
bridge.on('exit', (c) => process.exit(c ?? 0));

const base = `http://127.0.0.1:${PORT}`;
// wait for the bridge to answer
for (let i = 0; i < 40; i++) { try { await fetch(base + '/api/status'); break; } catch { await new Promise((r) => setTimeout(r, 250)); } }
console.log(`\nAudience:  ${base}/\nPresenter: ${base}/presenter.html\nCtrl+C to stop.\n`);
if (!args.has('--no-open')) {
  try {
    if (win) spawn('cmd', ['/c', 'start', '', base + '/'], { stdio: 'ignore', detached: true }).unref();
    else spawn(process.platform === 'darwin' ? 'open' : 'xdg-open', [base + '/'], { stdio: 'ignore', detached: true }).unref();
  } catch {}
}
