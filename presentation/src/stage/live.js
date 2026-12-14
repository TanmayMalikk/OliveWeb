// The ONLY integration seam with src/stream and src/input. Defensive: if either fails to load, status becomes 'unavailable'.
// Statuses: connecting | connected | streaming | disconnected | unavailable
export function initLive(canvas, { url, serial = null } = {}) {
  const target = new EventTarget();
  const live = { status: 'connecting', device: null, input: null, want: false, serial };
  const set = (s) => { if (live.status === s) return; live.status = s; target.dispatchEvent(new CustomEvent('status', { detail: s })); };
  const bridge = url || (location.port === '8787' ? `ws://${location.host}` : `ws://${location.host}/bridge`);

  (async () => {
    try {
      const [{ LiveDevice }, { DeviceInput }] = await Promise.all([import('../stream/LiveDevice.js'), import('../input/DeviceInput.js')]);
      const dev = new LiveDevice(canvas, { bridge, serial: live.serial });
      const input = new DeviceInput(canvas, { bridge, serial: live.serial, escapeIsBack: false });
      input.setEnabled?.(live.want); // honour an enable request that arrived before the async import finished
      dev.onNeedKeyframe = () => input.send?.({ t: 'keyframe' });
      live.device = dev; live.input = input;
      dev.addEventListener('status', (e) => { const st = e.detail?.state ?? e.detail; if (st !== 'connected' || live.status !== 'streaming') set(st); });
      dev.addEventListener('frame', () => set('streaming'));
      // The bridge keeps the websocket open when the scrcpy session drops/recovers, so surface its state too.
      dev.addEventListener('bridge-status', (e) => {
        const st = e.detail?.state;
        if (st === 'failed' || st === 'waiting-for-device') set('disconnected');
        else if (st === 'starting' || st === 'idle') set('connecting');
      });
      dev.connect();
    } catch (err) {
      console.warn('[live] stream modules unavailable', err);
      set('unavailable');
    }
  })();

  return {
    get status() { return live.status; },
    reconnect() { try { live.device?.disconnect(); live.device?.connect(); set('connecting'); } catch { set('unavailable'); } },
    setInputEnabled(v) { live.want = !!v; try { live.input?.setEnabled?.(!!v); } catch { /* ignore */ } },
    get serial() { return live.serial; },
    // Switch this instance to another device (reconnects video + control).
    setSerial(s) {
      live.serial = s || null; const { device: d, input: i } = live;
      if (d) { d.serial = live.serial; d.disconnect(); d.meta = null; d.connect(); set('connecting'); }
      if (i) { i.serial = live.serial; i.ws?.close(); }
    },
    focus() { canvas.focus({ preventScroll: true }); },
    on(evt, cb) { const f = (e) => cb(e.detail); target.addEventListener(evt, f); return () => target.removeEventListener(evt, f); },
  };
}
